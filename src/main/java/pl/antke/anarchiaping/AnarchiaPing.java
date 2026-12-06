package pl.antke.anarchiaping;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStopping;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.antke.anarchiaping.compat.CameraCapture;
import pl.antke.anarchiaping.compat.HudLayer;
import pl.antke.anarchiaping.compat.Keys;
import pl.antke.anarchiaping.compat.Sounds;
import pl.antke.anarchiaping.core.GameServer;
import pl.antke.anarchiaping.core.PingList;
import pl.antke.anarchiaping.core.ScoreboardLobby;
import pl.antke.anarchiaping.core.SendLimiter;
import pl.antke.anarchiaping.core.Settings;
import pl.antke.anarchiaping.core.Targeting;
import pl.antke.anarchiaping.gui.SettingsScreen;
import pl.antke.anarchiaping.hud.PingFeed;
import pl.antke.anarchiaping.hud.PingHud;
import pl.antke.anarchiaping.net.ConnectionState;
import pl.antke.anarchiaping.net.RelayClient;
import pl.antke.anarchiaping.net.UpdateCheck;
import pl.antke.anarchiaping.proto.ErrorCode;
import pl.antke.anarchiaping.proto.Message;
import pl.antke.anarchiaping.proto.PingMode;
import pl.antke.anarchiaping.proto.PingType;
import pl.antke.anarchiaping.proto.Role;

public final class AnarchiaPing implements ClientModInitializer {
   public static final String MOD_ID = "anarchiaping";
   public static final Logger LOG = LoggerFactory.getLogger("anarchiaping");
   public static final URI RELAY_URI = URI.create(System.getProperty("anarchiaping.relay", "ws://77.216.208.16:8080"));
   public static final PingList PINGS = new PingList();
   public static final RelayClient RELAY = new RelayClient(RELAY_URI);
   public static final Path CONFIG = FabricLoader.getInstance().getConfigDir().resolve("anarchiaping.json");
   public static final Settings SETTINGS = Settings.load(CONFIG);
   public static List<String> members = List.of();
   public static final Map<String, List<String>> TEAM_MEMBERS = new HashMap<>();
   public static final Map<String, Role> TEAM_ROLE = new HashMap<>();
   public static final Map<String, List<String>> TEAM_ADMINS = new HashMap<>();
   public static final Map<String, List<String>> TEAM_OWNERS = new HashMap<>();
   public static final Map<String, List<String>> TEAM_ANARCHIA = new HashMap<>();
   private static Boolean presenceSent;
   public static final Map<String, Integer> TEAM_LIMIT = new HashMap<>();
   public static final Map<String, List<Message.LogEntry>> TEAM_LOG = new HashMap<>();
   public static String lobby;
   public static final Map<String, String> MEMBER_LOBBY = new HashMap<>();
   public static final Map<String, Integer> MEMBER_COLOR = new HashMap<>();
   public static String version = "0.0.0";
   public static boolean onAnarchia;
   private static KeyBinding pingKey;
   private static KeyBinding undoKey;
   private static KeyBinding settingsKey;
   private static KeyBinding clearKey;
   private static KeyBinding hideKey;
   public static final String[] KEY_NAMES = new String[]{
      "key.anarchiaping.ping", "key.anarchiaping.undo", "key.anarchiaping.settings", "key.anarchiaping.clear_own", "key.anarchiaping.hide"
   };
   private static final ArrayDeque<Message> PENDING = new ArrayDeque<>();
   private static boolean autoConnected;
   private static int lobbyTicks;
   private static int worldGoneTicks;
   private static final int WORLD_GONE_LIMIT = 200;
   private static final long SOUND_GAP_MS = 300L;
   private static long lastSound;
   private static final SendLimiter LIMITER = new SendLimiter();
   private static final Text PING_LIMIT = Text.translatable("anarchiaping.ping_limit");
   private static final long MOVE_MS = 500L;
   private static long lastMove;
   private static final Text NOT_SENT = Text.translatable("anarchiaping.hud.not_sent");
   private static final Text TOO_FAST = Text.translatable("anarchiaping.hud.too_fast");
   private static final Text HIDDEN = Text.translatable("anarchiaping.hud.hidden");
   private static final Text SHOWN = Text.translatable("anarchiaping.hud.shown");
   private static final ExecutorService SAVER = Executors.newSingleThreadExecutor(r -> {
      Thread t = new Thread(r, "anarchiaping-save");
      t.setDaemon(true);
      return t;
   });
   private static final double FOLLOW_UP = 2.3;

   public static KeyBinding[] keyBindings() {
      return new KeyBinding[]{pingKey, undoKey, settingsKey, clearKey, hideKey};
   }

   public void onInitializeClient() {
      pingKey = KeyBindingHelper.registerKeyBinding(Keys.create("key.anarchiaping.ping", 90));
      undoKey = KeyBindingHelper.registerKeyBinding(Keys.create("key.anarchiaping.undo", 86));
      settingsKey = KeyBindingHelper.registerKeyBinding(Keys.create("key.anarchiaping.settings", 79));
      clearKey = KeyBindingHelper.registerKeyBinding(Keys.create("key.anarchiaping.clear_own", -1));
      hideKey = KeyBindingHelper.registerKeyBinding(Keys.create("key.anarchiaping.hide", -1));
      PINGS.setColor(SETTINGS.playerColor);
      ClientTickEvents.END_CLIENT_TICK.register(AnarchiaPing::tick);
      CameraCapture.register();
      HudLayer.register(Identifier.of("anarchiaping", "hud"), ctx -> {
         PingHud.render(ctx);
         PingFeed.render(ctx);
      });
      ClientLifecycleEvents.CLIENT_STOPPING.register((ClientStopping)mc -> RELAY.shutdown());
      version = FabricLoader.getInstance().getModContainer("anarchiaping").map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse(version);
      UpdateCheck.start(version);
      LOG.info("Anarchia Ping dla Minecrafta {}, protokol v{}", "1.21.4", 3);
   }

   public static void saveSettings() {
      String json = SETTINGS.toJson();
      SAVER.execute(() -> {
         try {
            Settings.write(CONFIG, json);
         } catch (IOException var2) {
            LOG.warn("Nie udalo sie zapisac ustawien: {}", var2.toString());
         }
      });
   }

   private static void tick(MinecraftClient mc) {
      long now = System.currentTimeMillis();

      for (Message m = RELAY.poll(); m != null; m = RELAY.poll()) {
         if (!(m instanceof Message.Ping p && p.sender() != null && SETTINGS.mutedPlayers.contains(p.sender()))) {
            Objects.requireNonNull(m);
            switch (m) {
               case Message.Joined j:
                  TEAM_ROLE.put(j.channel(), j.role());
                  teamMembers(j.channel(), j.members());
                  presenceSent = null;
                  break;
               case Message.Roster r:
                  TEAM_ADMINS.put(r.channel(), r.admins());
                  TEAM_OWNERS.put(r.channel(), r.owners());
                  TEAM_ANARCHIA.put(r.channel(), r.anarchia());
                  teamMembers(r.channel(), r.members());
                  break;
               case Message.RoleGranted g:
                  roleGranted(g);
                  break;
               case Message.ChannelOptions o:
                  TEAM_LIMIT.put(o.channel(), o.maxMembers());
                  break;
               case Message.Log l:
                  TEAM_LOG.put(l.channel(), l.entries());
                  break;
               case Message.ServerError e when e.channel() != null && RELAY.teamError(e.channel()) != null:
                  if (e.code() == ErrorCode.KICKED) {
                     Settings.Team t = SETTINGS.team(e.channel());
                     if (t != null && !t.adminToken.isEmpty()) {
                        t.adminToken = "";
                        saveSettings();
                     }
                  }

                  if (e.code() == ErrorCode.CHANNEL_DELETED) {
                     Settings.Team t = SETTINGS.team(e.channel());
                     if (t != null) {
                        SETTINGS.teams.remove(t);
                        SETTINGS.fixActiveTeam();
                        refreshActive();
                        saveSettings();
                     }
                  }

                  teamMembers(e.channel(), null);
                  PINGS.removeChannel(e.channel());
                  break;
               case Message.ServerError ex when ex.code() == ErrorCode.PING_LIMIT:
                  mc.inGameHud.setOverlayMessage(PING_LIMIT, false);
                  break;
               case Message.Ping px when px.sender() != null && px.lobby() != null:
                  MEMBER_LOBBY.put(px.sender(), px.lobby());
                  PINGS.receive(m, now);
                  break;
               default:
                  PINGS.receive(m, now);
            }

            if (m instanceof Message.Ping px && px.sender() != null) {
               teamSound(mc, px.sender(), now);
               feed(mc, px, now);
               if (px.color() != -1) {
                  MEMBER_COLOR.put(px.sender(), px.color());
               } else {
                  MEMBER_COLOR.remove(px.sender());
               }
            }
         } else if (p.lobby() != null) {
            MEMBER_LOBBY.put(p.sender(), p.lobby());
         }
      }

      if (RELAY.state() == ConnectionState.DISCONNECTED && !MEMBER_LOBBY.isEmpty()) {
         MEMBER_LOBBY.clear();
         MEMBER_COLOR.clear();
      }

      if (mc.world != null && mc.player != null) {
         worldGoneTicks = 0;
         String nick = mc.getSession().getUsername();
         if (++lobbyTicks >= 20) {
            lobbyTicks = 0;
            lobby = ScoreboardLobby.read(mc);
            PINGS.setLobby(lobby);
            ServerInfo server = mc.getCurrentServerEntry();
            onAnarchia = server != null && GameServer.isAnarchia(server.address);
         }

         if (RELAY.state() != ConnectionState.CONNECTED) {
            presenceSent = null;
         } else if (presenceSent == null || presenceSent != onAnarchia) {
            presenceSent = onAnarchia;
            RELAY.send(new Message.Presence(onAnarchia));
         }

         if (!autoConnected) {
            autoConnected = true;
            joinTeams(nick);
         }

         while (settingsKey.wasPressed()) {
            if (mc.currentScreen == null) {
               mc.setScreen(new SettingsScreen());
            }
         }

         boolean pingPressed = false;

         while (pingKey.wasPressed()) {
            pingPressed = true;
         }

         if (mc.currentScreen == null && pingPressed) {
            PingMode mode = defaultMode();
            boolean follow = mode == PingMode.FOLLOW;
            Targeting.Target t = follow ? null : Targeting.find(mc);
            if ((follow || t != null) && sendAllowed(mc, now)) {
               String dimension = mc.world.getRegistryKey().getValue().toString();
               Message sent = follow
                  ? PINGS.place(
                     nick,
                     PingType.HERE,
                     mode,
                     mode.maxMs(),
                     dimension,
                     mc.player.getX(),
                     mc.player.getY() + 2.3,
                     mc.player.getZ(),
                     -1,
                     now
                  )
                  : PINGS.place(nick, PingType.HERE, mode, lifetimeFor(mode), dimension, t.x(), t.y(), t.z(), -1, now);
               if (sent == null) {
                  mc.inGameHud.setOverlayMessage(PING_LIMIT, false);
               } else {
                  RELAY.send(sent);
                  if (SETTINGS.teamSound && SETTINGS.soundVolume > 0.0F) {
                     Sounds.ping(mc, SETTINGS.soundVolume);
                  }

                  if (RELAY.state() != ConnectionState.CONNECTED || !RELAY.isJoined(SETTINGS.activeTeam)) {
                     mc.inGameHud.setOverlayMessage(NOT_SENT, false);
                  }
               }
            }
         }

         while (undoKey.wasPressed()) {
            if (sendAllowed(mc, now)) {
               Message undo = PINGS.undoLast(nick);
               if (undo != null) {
                  RELAY.send(undo);
               }
            }
         }

         while (clearKey.wasPressed()) {
            PENDING.addAll(PINGS.removeOwn(nick));
         }

         while (!PENDING.isEmpty() && LIMITER.tryAcquire(now)) {
            RELAY.send(PENDING.poll());
         }

         while (hideKey.wasPressed()) {
            PingHud.hidden = !PingHud.hidden;
            mc.inGameHud.setOverlayMessage(PingHud.hidden ? HIDDEN : SHOWN, false);
         }

         if (now - lastMove >= 500L && PINGS.ownFollow(nick) != null && LIMITER.tryAcquire(now)) {
            lastMove = now;
            Message.Move mv = PINGS.moveFollow(
               nick,
               mc.world.getRegistryKey().getValue().toString(),
               mc.player.getX(),
               mc.player.getY() + 2.3,
               mc.player.getZ()
            );
            if (mv != null) {
               RELAY.send(mv);
            }
         }

         PINGS.expire(now);
      } else if (worldGoneTicks < 200) {
         worldGoneTicks++;
      } else {
         PINGS.clear();
         PingFeed.clear();
         PENDING.clear();
         lobby = null;
         onAnarchia = false;
         if (autoConnected) {
            autoConnected = false;
            RELAY.disconnect();
            members = List.of();
            TEAM_MEMBERS.clear();
            TEAM_ROLE.clear();
            TEAM_ADMINS.clear();
            TEAM_LIMIT.clear();
            TEAM_LOG.clear();
         }
      }
   }

   public static PingMode defaultMode() {
      PingMode m = PingMode.fromWire(SETTINGS.defaultMode);
      return m == null ? PingMode.TIMED : m;
   }

   private static int lifetimeFor(PingMode mode) {
      return mode == PingMode.TIMED ? SETTINGS.timedSeconds * 1000 : mode.maxMs();
   }

   public static void joinTeams(String nick) {
      refreshActive();

      for (Settings.Team t : SETTINGS.teams) {
         if (!t.muted) {
            RELAY.join(t.channel, t.password, nick, t.token());
         }
      }
   }

   public static void setMuted(Settings.Team t, boolean muted, String nick) {
      t.muted = muted;
      if (muted) {
         RELAY.leave(t.channel);
         teamMembers(t.channel, null);
         PINGS.removeChannel(t.channel);
      } else {
         RELAY.join(t.channel, t.password, nick, t.token());
      }

      SETTINGS.fixActiveTeam();
      refreshActive();
      saveSettings();
   }

   public static void removeTeam(Settings.Team t) {
      if (!t.muted) {
         RELAY.leave(t.channel);
         teamMembers(t.channel, null);
         PINGS.removeChannel(t.channel);
      }

      SETTINGS.teams.remove(t);
      SETTINGS.fixActiveTeam();
      refreshActive();
      saveSettings();
   }

   public static void setActiveTeam(String channel) {
      SETTINGS.activeTeam = channel;
      SETTINGS.fixActiveTeam();
      refreshActive();
      saveSettings();
   }

   private static void refreshActive() {
      PINGS.setChannel(SETTINGS.activeTeam.isEmpty() ? null : SETTINGS.activeTeam);
      members = TEAM_MEMBERS.getOrDefault(SETTINGS.activeTeam, List.of());
   }

   private static void teamMembers(String channel, List<String> list) {
      if (list == null) {
         TEAM_MEMBERS.remove(channel);
         TEAM_ROLE.remove(channel);
         TEAM_ADMINS.remove(channel);
         TEAM_OWNERS.remove(channel);
         TEAM_ANARCHIA.remove(channel);
         TEAM_LIMIT.remove(channel);
         TEAM_LOG.remove(channel);
      } else {
         TEAM_MEMBERS.put(channel, list);
         Settings.Team t = SETTINGS.team(channel);
         if (t != null) {
            if (t.known == null) {
               t.known = new ArrayList<>();
            }

            boolean added = false;

            for (String n : list) {
               if (!t.known.contains(n)) {
                  t.known.add(n);
                  added = true;
               }
            }

            if (added) {
               saveSettings();
            }
         }
      }

      refreshActive();
      Set<String> all = new HashSet<>();

      for (List<String> l : TEAM_MEMBERS.values()) {
         all.addAll(l);
      }

      MEMBER_LOBBY.keySet().retainAll(all);
      MEMBER_COLOR.keySet().retainAll(all);
   }

   private static void roleGranted(Message.RoleGranted g) {
      TEAM_ROLE.put(g.channel(), g.role());
      Settings.Team t = SETTINGS.team(g.channel());
      if (t != null) {
         t.adminToken = g.role() == Role.ADMIN && g.token() != null ? g.token() : "";
         saveSettings();
      }
   }

   private static void teamSound(MinecraftClient mc, String sender, long now) {
      if (SETTINGS.teamSound
         && !(SETTINGS.soundVolume <= 0.0F)
         && mc.player != null
         && now - lastSound >= 300L
         && !sender.equals(mc.getSession().getUsername())) {
         lastSound = now;
         Sounds.ping(mc, SETTINGS.soundVolume);
      }
   }

   private static void feed(MinecraftClient mc, Message.Ping p, long now) {
      if (SETTINGS.pingMessages && mc.player != null && mc.world != null && !p.sender().equals(mc.getSession().getUsername())) {
         String mine = mc.world.getRegistryKey().getValue().toString();
         boolean same = p.dimension().equals(mine);
         boolean fromOverworld = PingHud.overworldInNether(p.dimension(), mine);
         String dist;
         if (!same && !fromOverworld) {
            if (!"minecraft:the_end".equals(p.dimension())) {
               return;
            }

            dist = I18n.translate("anarchiaping.feed.in_end", new Object[0]);
         } else {
            double scale = fromOverworld ? 0.125 : 1.0;
            double dx = p.x() * scale - mc.player.getX();
            double dy = p.y() - mc.player.getY();
            double dz = p.z() * scale - mc.player.getZ();
            dist = PingHud.distance((int)Math.sqrt(dx * dx + dy * dy + dz * dz)) + (fromOverworld ? " (OW)" : "");
         }

         PingFeed.add(p.sender(), PingHud.colorOf(p), p.type(), dist, now);
      }
   }

   private static boolean sendAllowed(MinecraftClient mc, long now) {
      if (LIMITER.tryAcquire(now)) {
         return true;
      } else {
         mc.inGameHud.setOverlayMessage(TOO_FAST, false);
         return false;
      }
   }
}
