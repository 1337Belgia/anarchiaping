package pl.antke.anarchiaping.proto;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public final class MessageCodec {
   private static final Pattern CHANNEL = Pattern.compile("[a-z0-9_-]+");
   private static final Pattern NICK = Pattern.compile("[A-Za-z0-9_]+");
   private static final Pattern SESSION = Pattern.compile("[A-Za-z0-9_-]+");
   private static final Pattern DIMENSION = Pattern.compile("[a-z0-9_.-]+:[a-z0-9_./-]+");
   private static final Pattern LOBBY = Pattern.compile("[A-Z0-9_-]+");
   private static final Pattern TOKEN = Pattern.compile("[A-Za-z0-9_-]+");
   private static final int MAX_SESSION_LENGTH = 64;
   private static final int MAX_NAME_LENGTH = 16;

   private MessageCodec() {
   }

   public static String encode(Message message) {
      JsonObject o = new JsonObject();
      switch (message) {
         case Message.Join m:
            head(o, "join", m.version());
            o.addProperty("channel", m.channel());
            o.addProperty("password", m.password());
            o.addProperty("nick", m.nick());
            if (m.token() != null) {
               o.addProperty("token", m.token());
            }
            break;
         case Message.Leave mx:
            head(o, "leave", 3);
            o.addProperty("channel", mx.channel());
            break;
         case Message.Joined mxx:
            head(o, "joined", 3);
            o.addProperty("session", mxx.session());
            o.addProperty("role", mxx.role().wire());
            o.addProperty("channel", mxx.channel());
            o.add("members", names(mxx.members()));
            break;
         case Message.Roster mxxx:
            head(o, "roster", 3);
            o.addProperty("channel", mxxx.channel());
            o.add("members", names(mxxx.members()));
            if (!mxxx.admins().isEmpty()) {
               o.add("admins", names(mxxx.admins()));
            }

            if (!mxxx.owners().isEmpty()) {
               o.add("owners", names(mxxx.owners()));
            }

            if (!mxxx.anarchia().isEmpty()) {
               o.add("anarchia", names(mxxx.anarchia()));
            }
            break;
         case Message.Ping mxxxx:
            head(o, "ping", 3);
            o.addProperty("id", mxxxx.id());
            o.addProperty("mode", mxxxx.mode().wire());
            o.addProperty("life", mxxxx.lifetimeMs());
            o.addProperty("type", mxxxx.type().wire());
            o.addProperty("dim", mxxxx.dimension());
            o.addProperty("x", tenth(mxxxx.x()));
            o.addProperty("y", tenth(mxxxx.y()));
            o.addProperty("z", tenth(mxxxx.z()));
            if (mxxxx.channel() != null) {
               o.addProperty("channel", mxxxx.channel());
            }

            if (mxxxx.entity() != -1) {
               o.addProperty("entity", mxxxx.entity());
            }

            if (mxxxx.lobby() != null) {
               o.addProperty("lobby", mxxxx.lobby());
            }

            if (mxxxx.color() != -1) {
               o.addProperty("color", mxxxx.color());
            }

            if (mxxxx.sender() != null) {
               o.addProperty("from", mxxxx.sender());
            }
            break;
         case Message.Unping mxxxxx:
            head(o, "unping", 3);
            o.addProperty("id", mxxxxx.id());
            if (mxxxxx.channel() != null) {
               o.addProperty("channel", mxxxxx.channel());
            }

            if (mxxxxx.sender() != null) {
               o.addProperty("from", mxxxxx.sender());
            }
            break;
         case Message.Move mxxxxxx:
            head(o, "move", 3);
            o.addProperty("id", mxxxxxx.id());
            o.addProperty("dim", mxxxxxx.dimension());
            o.addProperty("x", tenth(mxxxxxx.x()));
            o.addProperty("y", tenth(mxxxxxx.y()));
            o.addProperty("z", tenth(mxxxxxx.z()));
            if (mxxxxxx.channel() != null) {
               o.addProperty("channel", mxxxxxx.channel());
            }

            if (mxxxxxx.sender() != null) {
               o.addProperty("from", mxxxxxx.sender());
            }
            break;
         case Message.SetRole mxxxxxxx:
            head(o, "setrole", 3);
            o.addProperty("channel", mxxxxxxx.channel());
            o.addProperty("nick", mxxxxxxx.nick());
            o.addProperty("role", mxxxxxxx.role().wire());
            break;
         case Message.RoleGranted mxxxxxxxx:
            head(o, "role", 3);
            o.addProperty("channel", mxxxxxxxx.channel());
            o.addProperty("role", mxxxxxxxx.role().wire());
            if (mxxxxxxxx.token() != null) {
               o.addProperty("token", mxxxxxxxx.token());
            }
            break;
         case Message.Kick mxxxxxxxxx:
            head(o, "kick", 3);
            o.addProperty("channel", mxxxxxxxxx.channel());
            o.addProperty("nick", mxxxxxxxxx.nick());
            break;
         case Message.ChannelOptions mxxxxxxxxxx:
            head(o, "options", 3);
            o.addProperty("channel", mxxxxxxxxxx.channel());
            o.addProperty("max", mxxxxxxxxxx.maxMembers());
            break;
         case Message.DeleteChannel mxxxxxxxxxxx:
            head(o, "delete", 3);
            o.addProperty("channel", mxxxxxxxxxxx.channel());
            break;
         case Message.LogRequest mxxxxxxxxxxxx:
            head(o, "logrequest", 3);
            o.addProperty("channel", mxxxxxxxxxxxx.channel());
            break;
         case Message.Log mxxxxxxxxxxxxx:
            head(o, "log", 3);
            o.addProperty("channel", mxxxxxxxxxxxxx.channel());
            JsonArray a = new JsonArray(mxxxxxxxxxxxxx.entries().size());

            for (Message.LogEntry e : mxxxxxxxxxxxxx.entries()) {
               JsonObject x = new JsonObject();
               x.addProperty("at", e.at());
               x.addProperty("nick", e.nick());
               x.addProperty("act", e.placed() ? "ping" : "unping");
               a.add(x);
            }

            o.add("entries", a);
            break;
         case Message.ServerError mxxxxxxxxxxxxxx:
            head(o, "error", 3);
            o.addProperty("code", mxxxxxxxxxxxxxx.code().wire());
            o.addProperty("text", mxxxxxxxxxxxxxx.text());
            if (mxxxxxxxxxxxxxx.channel() != null) {
               o.addProperty("channel", mxxxxxxxxxxxxxx.channel());
            }
            break;
         case Message.Presence mxxxxxxxxxxxxxxx:
            head(o, "presence", 3);
            o.addProperty("anarchia", mxxxxxxxxxxxxxxx.anarchia());
            break;
         case Message.Keepalive mxxxxxxxxxxxxxxxx:
            head(o, "keepalive", 3);
            break;
         default:
            throw new MatchException(null, null);
      }

      return o.toString();
   }

   public static Message decode(String json) throws ProtocolException {
      if (json != null && json.length() <= 4096) {
         JsonObject o = parseObject(json);
         String type = text(o, "t", 16);
         int version = integer(o, "v");
         if (!type.equals("join") && !type.equals("error") && version != 3) {
            throw new ProtocolException("inna wersja protokolu: " + version);
         } else {
            return (Message)(switch (type) {
               case "join" -> new Message.Join(
                  matching(o, "channel", 32, CHANNEL),
                  text(o, "password", 64),
                  matching(o, "nick", 16, NICK),
                  version,
                  o.has("token") ? matching(o, "token", 64, TOKEN) : null
               );
               case "leave" -> new Message.Leave(matching(o, "channel", 32, CHANNEL));
               case "joined" -> new Message.Joined(matching(o, "session", 64, SESSION), matching(o, "channel", 32, CHANNEL), members(o), role(o));
               case "roster" -> new Message.Roster(
                  matching(o, "channel", 32, CHANNEL),
                  members(o),
                  o.has("admins") ? nickList(o, "admins") : List.of(),
                  o.has("owners") ? nickList(o, "owners") : List.of(),
                  o.has("anarchia") ? nickList(o, "anarchia") : List.of()
               );
               case "ping" -> new Message.Ping(
                  nonNegative(o, "id"),
                  pingType(o),
                  matching(o, "dim", 64, DIMENSION),
                  coordinate(o, "x", 3.0E7),
                  coordinate(o, "y", 4096.0),
                  coordinate(o, "z", 3.0E7),
                  o.has("entity") ? nonNegative(o, "entity") : -1,
                  optionalNick(o, "from"),
                  o.has("lobby") ? matching(o, "lobby", 16, LOBBY) : null,
                  o.has("color") ? color(o) : -1,
                  matching(o, "channel", 32, CHANNEL),
                  pingMode(o),
                  lifetime(o)
               );
               case "move" -> new Message.Move(
                  nonNegative(o, "id"),
                  optionalNick(o, "from"),
                  matching(o, "channel", 32, CHANNEL),
                  matching(o, "dim", 64, DIMENSION),
                  coordinate(o, "x", 3.0E7),
                  coordinate(o, "y", 4096.0),
                  coordinate(o, "z", 3.0E7)
               );
               case "unping" -> new Message.Unping(nonNegative(o, "id"), optionalNick(o, "from"), matching(o, "channel", 32, CHANNEL));
               case "setrole" -> new Message.SetRole(matching(o, "channel", 32, CHANNEL), matching(o, "nick", 16, NICK), role(o));
               case "role" -> new Message.RoleGranted(matching(o, "channel", 32, CHANNEL), role(o), o.has("token") ? matching(o, "token", 64, TOKEN) : null);
               case "kick" -> new Message.Kick(matching(o, "channel", 32, CHANNEL), matching(o, "nick", 16, NICK));
               case "options" -> new Message.ChannelOptions(matching(o, "channel", 32, CHANNEL), maxMembers(o));
               case "delete" -> new Message.DeleteChannel(matching(o, "channel", 32, CHANNEL));
               case "logrequest" -> new Message.LogRequest(matching(o, "channel", 32, CHANNEL));
               case "log" -> new Message.Log(matching(o, "channel", 32, CHANNEL), logEntries(o));
               case "error" -> new Message.ServerError(errorCode(o), text(o, "text", 200), o.has("channel") ? matching(o, "channel", 32, CHANNEL) : null);
               case "presence" -> new Message.Presence(bool(o, "anarchia"));
               case "keepalive" -> Message.KEEPALIVE;
               default -> throw new ProtocolException("nieznany typ wiadomosci: " + type);
            });
         }
      } else {
         throw new ProtocolException("wiadomosc pusta albo za dluga");
      }
   }

   private static double tenth(double v) {
      return Math.round(v * 10.0) / 10.0;
   }

   private static void head(JsonObject o, String type, int version) {
      o.addProperty("t", type);
      o.addProperty("v", version);
   }

   private static JsonArray names(List<String> members) {
      JsonArray a = new JsonArray(members.size());

      for (String m : members) {
         a.add(m);
      }

      return a;
   }

   private static JsonObject parseObject(String json) throws ProtocolException {
      JsonElement root;
      try {
         root = JsonParser.parseString(json);
      } catch (JsonParseException var3) {
         throw new ProtocolException("niepoprawny JSON");
      }

      if (!root.isJsonObject()) {
         throw new ProtocolException("wiadomosc nie jest obiektem JSON");
      } else {
         return root.getAsJsonObject();
      }
   }

   private static String text(JsonObject o, String key, int maxLength) throws ProtocolException {
      JsonElement e = o.get(key);
      if (e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isString()) {
         String s = e.getAsString();
         if (!s.isEmpty() && s.length() <= maxLength) {
            return s;
         } else {
            throw new ProtocolException("zla dlugosc pola " + key);
         }
      } else {
         throw new ProtocolException("brak tekstu w polu " + key);
      }
   }

   private static String matching(JsonObject o, String key, int maxLength, Pattern pattern) throws ProtocolException {
      String s = text(o, key, maxLength);
      if (!pattern.matcher(s).matches()) {
         throw new ProtocolException("niedozwolone znaki w polu " + key);
      } else {
         return s;
      }
   }

   private static String optionalNick(JsonObject o, String key) throws ProtocolException {
      return o.has(key) ? matching(o, key, 16, NICK) : null;
   }

   private static double number(JsonObject o, String key) throws ProtocolException {
      JsonElement e = o.get(key);
      if (e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber()) {
         double d = e.getAsDouble();
         if (!Double.isFinite(d)) {
            throw new ProtocolException("pole " + key + " nie jest skonczona liczba");
         } else {
            return d;
         }
      } else {
         throw new ProtocolException("brak liczby w polu " + key);
      }
   }

   private static int integer(JsonObject o, String key) throws ProtocolException {
      double d = number(o, key);
      if (d == Math.rint(d) && !(d < -2.1474836E9F) && !(d > 2.147483647E9)) {
         return (int)d;
      } else {
         throw new ProtocolException("pole " + key + " nie jest liczba calkowita");
      }
   }

   private static int nonNegative(JsonObject o, String key) throws ProtocolException {
      int i = integer(o, key);
      if (i < 0) {
         throw new ProtocolException("pole " + key + " jest ujemne");
      } else {
         return i;
      }
   }

   private static double coordinate(JsonObject o, String key, double limit) throws ProtocolException {
      double d = number(o, key);
      if (Math.abs(d) > limit) {
         throw new ProtocolException("pole " + key + " poza granica swiata");
      } else {
         return d;
      }
   }

   private static int color(JsonObject o) throws ProtocolException {
      int c = nonNegative(o, "color");
      if (c > 16777215) {
         throw new ProtocolException("pole color poza zakresem");
      } else {
         return c;
      }
   }

   private static PingType pingType(JsonObject o) throws ProtocolException {
      PingType t = PingType.fromWire(text(o, "type", 16));
      if (t == null) {
         throw new ProtocolException("nieznany typ pinga");
      } else {
         return t;
      }
   }

   private static PingMode pingMode(JsonObject o) throws ProtocolException {
      PingMode m = PingMode.fromWire(text(o, "mode", 16));
      if (m == null) {
         throw new ProtocolException("nieznany tryb pinga");
      } else {
         return m;
      }
   }

   private static int lifetime(JsonObject o) throws ProtocolException {
      int ms = integer(o, "life");
      if (!pingMode(o).allows(ms)) {
         throw new ProtocolException("czas zycia poza zakresem trybu: " + ms);
      } else {
         return ms;
      }
   }

   private static ErrorCode errorCode(JsonObject o) throws ProtocolException {
      ErrorCode c = ErrorCode.fromWire(text(o, "code", 32));
      if (c == null) {
         throw new ProtocolException("nieznany kod bledu");
      } else {
         return c;
      }
   }

   private static Role role(JsonObject o) throws ProtocolException {
      Role r = Role.fromWire(text(o, "role", 16));
      if (r == null) {
         throw new ProtocolException("nieznana rola");
      } else {
         return r;
      }
   }

   private static int maxMembers(JsonObject o) throws ProtocolException {
      int m = integer(o, "max");
      if (m >= 2 && m <= 32) {
         return m;
      } else {
         throw new ProtocolException("pole max poza zakresem");
      }
   }

   private static List<Message.LogEntry> logEntries(JsonObject o) throws ProtocolException {
      JsonElement e = o.get("entries");
      if (e != null && e.isJsonArray()) {
         JsonArray a = e.getAsJsonArray();
         if (a.size() > 32) {
            throw new ProtocolException("za dlugi dziennik");
         } else {
            List<Message.LogEntry> out = new ArrayList<>(a.size());

            for (JsonElement item : a) {
               if (!item.isJsonObject()) {
                  throw new ProtocolException("zly wpis dziennika");
               }

               JsonObject x = item.getAsJsonObject();
               double at = number(x, "at");
               if (at != Math.rint(at) || at < 0.0 || at > 1.0E13) {
                  throw new ProtocolException("zly czas wpisu dziennika");
               }

               String act = text(x, "act", 16);
               if (!act.equals("ping") && !act.equals("unping")) {
                  throw new ProtocolException("nieznana akcja w dzienniku");
               }

               out.add(new Message.LogEntry((long)at, matching(x, "nick", 16, NICK), act.equals("ping")));
            }

            return out;
         }
      } else {
         throw new ProtocolException("brak wpisow dziennika");
      }
   }

   private static boolean bool(JsonObject o, String key) throws ProtocolException {
      JsonElement e = o.get(key);
      if (e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isBoolean()) {
         return e.getAsBoolean();
      } else {
         throw new ProtocolException("brak pola " + key);
      }
   }

   private static List<String> members(JsonObject o) throws ProtocolException {
      return nickList(o, "members");
   }

   private static List<String> nickList(JsonObject o, String key) throws ProtocolException {
      JsonElement e = o.get(key);
      if (e != null && e.isJsonArray()) {
         JsonArray a = e.getAsJsonArray();
         if (a.size() > 32) {
            throw new ProtocolException("za dluga lista osob");
         } else {
            List<String> out = new ArrayList<>(a.size());

            for (JsonElement item : a) {
               if (item.isJsonPrimitive() && item.getAsJsonPrimitive().isString()) {
                  String nick = item.getAsString();
                  if (nick.length() <= 16 && NICK.matcher(nick).matches()) {
                     out.add(nick);
                     continue;
                  }

                  throw new ProtocolException("zly nick na liscie osob");
               }

               throw new ProtocolException("zly wpis na liscie osob");
            }

            return out;
         }
      } else {
         throw new ProtocolException("brak listy osob");
      }
   }
}
