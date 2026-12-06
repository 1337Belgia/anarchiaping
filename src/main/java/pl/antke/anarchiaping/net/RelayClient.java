package pl.antke.anarchiaping.net;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import pl.antke.anarchiaping.proto.ErrorCode;
import pl.antke.anarchiaping.proto.Message;
import pl.antke.anarchiaping.proto.MessageCodec;
import pl.antke.anarchiaping.proto.ProtocolException;

public final class RelayClient {
   private static final long KEEPALIVE_SECONDS = 30L;
   private static final int MAX_BACKOFF_SECONDS = 30;
   private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(10L);
   private static final long DEAD_MILLIS = 75000L;
   private final URI uri;
   private final HttpClient http = HttpClient.newBuilder().connectTimeout(CONNECT_TIMEOUT).build();
   private final ScheduledExecutorService exec = Executors.newSingleThreadScheduledExecutor(r -> {
      Thread t = new Thread(r, "anarchiaping-net");
      t.setDaemon(true);
      return t;
   });
   private static final int MAX_INBOX = 1024;
   private final Queue<Message> inbox = new LinkedBlockingQueue<>(1024);
   private final Set<String> joined = ConcurrentHashMap.newKeySet();
   private final Map<String, ErrorCode> teamErrors = new ConcurrentHashMap<>();
   private volatile ConnectionState state = ConnectionState.DISCONNECTED;
   private volatile ErrorCode lastError;
   private volatile long retryAtMillis;
   private final Map<String, Message.Join> joins = new LinkedHashMap<>();
   private WebSocket ws;
   private CompletableFuture<?> sending = CompletableFuture.completedFuture(null);
   private int generation;
   private int failures;
   private long lastHeardMillis;
   private ScheduledFuture<?> retry;
   private ScheduledFuture<?> keepalive;

   public RelayClient(URI uri) {
      this.uri = uri;
   }

   public void connect(String channel, String password, String nick) {
      Message.Join j = new Message.Join(channel, password, nick, 3);
      this.post(() -> {
         this.joins.clear();
         this.joins.put(channel, j);
         this.teamErrors.clear();
         this.failures = 0;
         this.lastError = null;
         this.open();
      });
   }

   public void join(String channel, String password, String nick) {
      this.join(channel, password, nick, null);
   }

   public void join(String channel, String password, String nick, String token) {
      Message.Join j = new Message.Join(channel, password, nick, 3, token);
      this.post(() -> {
         this.joins.put(channel, j);
         this.teamErrors.remove(channel);
         this.lastError = null;
         if (this.ws != null) {
            this.sendNow(MessageCodec.encode(j));
         } else if (this.state == ConnectionState.DISCONNECTED) {
            this.failures = 0;
            this.open();
         }
      });
   }

   public void leave(String channel) {
      this.post(() -> {
         if (this.joins.remove(channel) != null) {
            boolean wasJoined = this.joined.remove(channel);
            if (this.joins.isEmpty()) {
               this.closeSocket();
               this.state = ConnectionState.DISCONNECTED;
            } else if (wasJoined && this.ws != null) {
               this.sendNow(MessageCodec.encode(new Message.Leave(channel)));
            }
         }
      });
   }

   public void disconnect() {
      this.post(() -> {
         this.joins.clear();
         this.closeSocket();
         this.state = ConnectionState.DISCONNECTED;
      });
   }

   public void send(Message message) {
      String json = MessageCodec.encode(message);
      String channel = channelOf(message);
      this.post(() -> {
         if (this.state == ConnectionState.CONNECTED && this.ws != null && (channel == null || this.joined.contains(channel))) {
            this.sendNow(json);
         }
      });
   }

   private static String channelOf(Message m) {
      return switch (m) {
         case Message.Ping p -> p.channel();
         case Message.Unping u -> u.channel();
         case Message.SetRole r -> r.channel();
         case Message.Kick k -> k.channel();
         case Message.ChannelOptions o -> o.channel();
         case Message.DeleteChannel d -> d.channel();
         case Message.LogRequest l -> l.channel();
         default -> null;
      };
   }

   public Message poll() {
      return this.inbox.poll();
   }

   public ConnectionState state() {
      return this.state;
   }

   public boolean isJoined(String channel) {
      return this.joined.contains(channel);
   }

   public ErrorCode teamError(String channel) {
      return this.teamErrors.get(channel);
   }

   public ErrorCode lastError() {
      return this.lastError;
   }

   public long retryInSeconds() {
      long ms = this.retryAtMillis - System.currentTimeMillis();
      return ms > 0L ? (ms + 999L) / 1000L : 0L;
   }

   public void shutdown() {
      this.post(() -> {
         this.joins.clear();
         this.closeSocket();
         this.state = ConnectionState.DISCONNECTED;
         this.exec.shutdown();
      });
   }

   private void post(Runnable task) {
      try {
         this.exec.execute(task);
      } catch (RejectedExecutionException var3) {
      }
   }

   private void open() {
      this.closeSocket();
      int gen = ++this.generation;
      this.state = ConnectionState.CONNECTING;
      this.retryAtMillis = 0L;
      this.http
         .newWebSocketBuilder()
         .connectTimeout(CONNECT_TIMEOUT)
         .buildAsync(this.uri, new RelayClient.Listener(gen))
         .whenComplete((w, e) -> this.post(() -> this.opened(gen, w, e)));
   }

   private void opened(int gen, WebSocket w, Throwable error) {
      if (gen != this.generation) {
         if (w != null) {
            w.abort();
         }
      } else if (error != null) {
         this.lost(gen);
      } else {
         this.ws = w;
         this.sending = CompletableFuture.completedFuture(null);

         for (Message.Join j : this.joins.values()) {
            this.sendNow(MessageCodec.encode(j));
         }

         String ka = MessageCodec.encode(Message.KEEPALIVE);
         this.lastHeardMillis = System.currentTimeMillis();
         this.keepalive = this.exec.scheduleAtFixedRate(() -> {
            if (this.ws != null) {
               if (System.currentTimeMillis() - this.lastHeardMillis > 75000L) {
                  this.lost(gen);
               } else {
                  this.sendNow(ka);
               }
            }
         }, 30L, 30L, TimeUnit.SECONDS);
      }
   }

   private void lost(int gen) {
      if (gen == this.generation) {
         this.closeSocket();
         if (this.joins.isEmpty()) {
            this.state = ConnectionState.DISCONNECTED;
         } else {
            long delayMs = Math.min(30L, 1L << Math.min(this.failures, 5)) * 1000L + ThreadLocalRandom.current().nextInt(1000);
            this.failures++;
            this.state = ConnectionState.CONNECTING;
            this.retryAtMillis = System.currentTimeMillis() + delayMs;
            this.retry = this.exec.schedule(this::open, delayMs, TimeUnit.MILLISECONDS);
         }
      }
   }

   private void received(int gen, Message m) {
      if (gen == this.generation) {
         this.lastHeardMillis = System.currentTimeMillis();
         if (m instanceof Message.Keepalive) {
            return;
         }

         if (m instanceof Message.Joined j) {
            if (!this.joins.containsKey(j.channel())) {
               this.sendNow(MessageCodec.encode(new Message.Leave(j.channel())));
               return;
            }

            this.joined.add(j.channel());
            this.state = ConnectionState.CONNECTED;
            this.failures = 0;
         } else if (m instanceof Message.ServerError e
            && (e.code() == ErrorCode.VERSION || e.code() == ErrorCode.BAD_MESSAGE && e.channel() == null && this.state != ConnectionState.CONNECTED)) {
            this.lastError = e.code();
            this.joins.clear();
            this.closeSocket();
            this.state = ConnectionState.DISCONNECTED;
         } else if (m instanceof Message.ServerError e2 && e2.channel() != null && stopsTeam(e2.code())) {
            this.lastError = e2.code();
            this.teamErrors.put(e2.channel(), e2.code());
            this.joins.remove(e2.channel());
            this.joined.remove(e2.channel());
            if (this.joins.isEmpty()) {
               this.closeSocket();
               this.state = ConnectionState.DISCONNECTED;
            }
         }

         this.inbox.offer(m);
      }
   }

   private static boolean stopsTeam(ErrorCode code) {
      return code == ErrorCode.BAD_PASSWORD
         || code == ErrorCode.NICK_TAKEN
         || code == ErrorCode.CHANNEL_FULL
         || code == ErrorCode.TOO_MANY_CHANNELS
         || code == ErrorCode.KICKED
         || code == ErrorCode.CHANNEL_DELETED
         || code == ErrorCode.STORE_FULL;
   }

   private void sendNow(String json) {
      WebSocket w = this.ws;
      if (w != null) {
         this.sending = this.sending.<Object>handle((r, e) -> null).thenCompose(x -> w.sendText(json, true));
      }
   }

   private void closeSocket() {
      this.generation++;
      this.joined.clear();
      if (this.keepalive != null) {
         this.keepalive.cancel(false);
         this.keepalive = null;
      }

      if (this.retry != null) {
         this.retry.cancel(false);
         this.retry = null;
      }

      this.retryAtMillis = 0L;
      if (this.ws != null) {
         this.ws.abort();
         this.ws = null;
      }
   }

   private final class Listener implements WebSocket.Listener {
      private final int gen;
      private final StringBuilder part = new StringBuilder();

      Listener(int gen) {
         this.gen = gen;
      }

      @Override
      public CompletionStage<?> onText(WebSocket w, CharSequence data, boolean last) {
         this.part.append(data);
         if (this.part.length() > 4096) {
            w.abort();
            RelayClient.this.post(() -> RelayClient.this.lost(this.gen));
            return null;
         } else {
            if (last) {
               String json = this.part.toString();
               this.part.setLength(0);

               try {
                  Message m = MessageCodec.decode(json);
                  RelayClient.this.post(() -> RelayClient.this.received(this.gen, m));
               } catch (ProtocolException var6) {
               }
            }

            w.request(1L);
            return null;
         }
      }

      @Override
      public CompletionStage<?> onClose(WebSocket w, int code, String reason) {
         RelayClient.this.post(() -> RelayClient.this.lost(this.gen));
         return null;
      }

      @Override
      public void onError(WebSocket w, Throwable error) {
         RelayClient.this.post(() -> RelayClient.this.lost(this.gen));
      }
   }
}
