package pl.antke.anarchiaping.proto;

import java.util.List;

public sealed interface Message
   permits Message.Join,
   Message.Leave,
   Message.Joined,
   Message.Roster,
   Message.Ping,
   Message.Unping,
   Message.Move,
   Message.SetRole,
   Message.RoleGranted,
   Message.Kick,
   Message.ChannelOptions,
   Message.DeleteChannel,
   Message.LogRequest,
   Message.Log,
   Message.ServerError,
   Message.Presence,
   Message.Keepalive {
   Message.Keepalive KEEPALIVE = new Message.Keepalive();

   public record ChannelOptions(String channel, int maxMembers) implements Message {
   }

   public record DeleteChannel(String channel) implements Message {
   }

   public record Join(String channel, String password, String nick, int version, String token) implements Message {
      public Join(String channel, String password, String nick, int version) {
         this(channel, password, nick, version, null);
      }

      public Message.Join withToken(String t) {
         return new Message.Join(this.channel, this.password, this.nick, this.version, t);
      }

      @Override
      public String toString() {
         return "Join[channel=" + this.channel + ", nick=" + this.nick + ", version=" + this.version + "]";
      }
   }

   public record Joined(String session, String channel, List<String> members, Role role) implements Message {
      public Joined(String session, String channel, List<String> members, Role role) {
         members = List.copyOf(members);
         this.session = session;
         this.channel = channel;
         this.members = members;
         this.role = role;
      }

      public Joined(String session, String channel, List<String> members) {
         this(session, channel, members, Role.MEMBER);
      }
   }

   public record Keepalive() implements Message {
   }

   public record Kick(String channel, String nick) implements Message {
   }

   public record Leave(String channel) implements Message {
   }

   public record Log(String channel, List<Message.LogEntry> entries) implements Message {
      public Log(String channel, List<Message.LogEntry> entries) {
         entries = List.copyOf(entries);
         this.channel = channel;
         this.entries = entries;
      }
   }

   public record LogEntry(long at, String nick, boolean placed) {
   }

   public record LogRequest(String channel) implements Message {
   }

   public record Move(int id, String sender, String channel, String dimension, double x, double y, double z) implements Message {
      public Message.Move withSender(String nick) {
         return new Message.Move(this.id, nick, this.channel, this.dimension, this.x, this.y, this.z);
      }
   }

   public record Ping(
      int id,
      PingType type,
      String dimension,
      double x,
      double y,
      double z,
      int entity,
      String sender,
      String lobby,
      int color,
      String channel,
      PingMode mode,
      int lifetimeMs
   ) implements Message {
      public static final int NO_ENTITY = -1;
      public static final int NO_COLOR = -1;

      public Ping(int id, PingType type, String dimension, double x, double y, double z, int entity, String sender, String lobby, int color, String channel) {
         this(id, type, dimension, x, y, z, entity, sender, lobby, color, channel, PingMode.TIMED, 30000);
      }

      public Ping(int id, PingType type, String dimension, double x, double y, double z, int entity, String sender, String lobby, int color) {
         this(id, type, dimension, x, y, z, entity, sender, lobby, color, null);
      }

      public Ping(int id, PingType type, String dimension, double x, double y, double z, int entity, String sender, String lobby) {
         this(id, type, dimension, x, y, z, entity, sender, lobby, -1, null);
      }

      public Ping(int id, PingType type, String dimension, double x, double y, double z, int entity, String sender) {
         this(id, type, dimension, x, y, z, entity, sender, null, -1, null);
      }

      public Message.Ping withSender(String nick) {
         return new Message.Ping(
            this.id, this.type, this.dimension, this.x, this.y, this.z, this.entity, nick, this.lobby, this.color, this.channel, this.mode, this.lifetimeMs
         );
      }

      public Message.Ping withChannel(String name) {
         return new Message.Ping(
            this.id, this.type, this.dimension, this.x, this.y, this.z, this.entity, this.sender, this.lobby, this.color, name, this.mode, this.lifetimeMs
         );
      }

      public Message.Ping withMode(PingMode m, int ms) {
         return new Message.Ping(
            this.id, this.type, this.dimension, this.x, this.y, this.z, this.entity, this.sender, this.lobby, this.color, this.channel, m, ms
         );
      }

      public Message.Ping withPosition(String dim, double nx, double ny, double nz) {
         return new Message.Ping(
            this.id, this.type, dim, nx, ny, nz, this.entity, this.sender, this.lobby, this.color, this.channel, this.mode, this.lifetimeMs
         );
      }
   }

   public record Presence(boolean anarchia) implements Message {
   }

   public record RoleGranted(String channel, Role role, String token) implements Message {
      @Override
      public String toString() {
         return "RoleGranted[channel=" + this.channel + ", role=" + this.role + "]";
      }
   }

   public record Roster(String channel, List<String> members, List<String> admins, List<String> owners, List<String> anarchia) implements Message {
      public Roster(String channel, List<String> members, List<String> admins, List<String> owners, List<String> anarchia) {
         members = List.copyOf(members);
         admins = List.copyOf(admins);
         owners = List.copyOf(owners);
         anarchia = List.copyOf(anarchia);
         this.channel = channel;
         this.members = members;
         this.admins = admins;
         this.owners = owners;
         this.anarchia = anarchia;
      }

      public Roster(String channel, List<String> members, List<String> admins) {
         this(channel, members, admins, List.of(), List.of());
      }

      public Roster(String channel, List<String> members) {
         this(channel, members, List.of());
      }
   }

   public record ServerError(ErrorCode code, String text, String channel) implements Message {
      public ServerError(ErrorCode code, String text) {
         this(code, text, null);
      }
   }

   public record SetRole(String channel, String nick, Role role) implements Message {
   }

   public record Unping(int id, String sender, String channel) implements Message {
      public Unping(int id, String sender) {
         this(id, sender, null);
      }

      public Message.Unping withSender(String nick) {
         return new Message.Unping(this.id, nick, this.channel);
      }

      public Message.Unping withChannel(String name) {
         return new Message.Unping(this.id, this.sender, name);
      }
   }
}
