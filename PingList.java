package pl.antke.anarchiaping.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import pl.antke.anarchiaping.proto.Message;
import pl.antke.anarchiaping.proto.PingMode;
import pl.antke.anarchiaping.proto.PingType;

public final class PingList {
   public static final long DEFAULT_LIFETIME_MS = 30000L;
   public static final int MAX_ACTIVE = 64;
   public static final double SAME_SPOT = 1.5;
   private final List<PingList.Active> active = new ArrayList<>();
   private final List<PingList.Active> view = Collections.unmodifiableList(this.active);
   private int nextId;
   private String lobby;
   private int color = -1;
   private String channel;

   public List<PingList.Active> view() {
      return this.view;
   }

   public void setLobby(String lobby) {
      this.lobby = lobby;
   }

   public void setColor(int color) {
      this.color = color;
   }

   public void setChannel(String channel) {
      this.channel = channel;
   }

   public int ownCount(String nick, PingMode mode) {
      int n = 0;

      for (PingList.Active a : this.active) {
         Message.Ping p = a.ping();
         if (nick.equals(p.sender()) && (mode == null || p.mode() == mode)) {
            n++;
         }
      }

      return n;
   }

   public boolean canPlace(String nick, PingMode mode) {
      return this.ownCount(nick, null) < 5 && this.ownCount(nick, mode) < mode.maxActive();
   }

   public Message.Ping ownFollow(String nick) {
      for (PingList.Active a : this.active) {
         Message.Ping p = a.ping();
         if (p.mode() == PingMode.FOLLOW && nick.equals(p.sender())) {
            return p;
         }
      }

      return null;
   }

   public Message.Move moveFollow(String nick, String dimension, double x, double y, double z) {
      for (int i = 0; i < this.active.size(); i++) {
         PingList.Active a = this.active.get(i);
         Message.Ping p = a.ping();
         if (p.mode() == PingMode.FOLLOW && nick.equals(p.sender())) {
            this.active.set(i, new PingList.Active(p.withPosition(dimension, x, y, z), a.createdAt(), a.expiresAt()));
            return new Message.Move(p.id(), null, p.channel(), dimension, x, y, z);
         }
      }

      return null;
   }

   public Message place(String nick, PingType type, String dimension, double x, double y, double z, int entity, long now) {
      return this.place(nick, type, PingMode.TIMED, 30000, dimension, x, y, z, entity, now);
   }

   public Message place(String nick, PingType type, PingMode mode, int lifetimeMs, String dimension, double x, double y, double z, int entity, long now) {
      for (int i = this.active.size() - 1; i >= 0; i--) {
         Message.Ping p = this.active.get(i).ping();
         if (nick.equals(p.sender()) && sameSpot(p, dimension, x, y, z, entity)) {
            this.active.remove(i);
            return new Message.Unping(p.id(), null, p.channel());
         }
      }

      if (!this.canPlace(nick, mode)) {
         return null;
      } else {
         int life = mode.clamp(lifetimeMs);
         Message.Ping p = new Message.Ping(this.nextId, type, dimension, x, y, z, entity, nick, this.lobby, this.color, this.channel, mode, life);
         this.nextId = this.nextId + 1 & 2147483647;
         this.add(p, now, life);
         return p.withSender(null);
      }
   }

   public Message.Unping undoLast(String nick) {
      for (int i = this.active.size() - 1; i >= 0; i--) {
         Message.Ping p = this.active.get(i).ping();
         if (nick.equals(p.sender())) {
            this.active.remove(i);
            return new Message.Unping(p.id(), null, p.channel());
         }
      }

      return null;
   }

   public List<Message.Unping> removeOwn(String nick) {
      List<Message.Unping> out = new ArrayList<>();

      for (int i = this.active.size() - 1; i >= 0; i--) {
         Message.Ping p = this.active.get(i).ping();
         if (nick.equals(p.sender())) {
            this.active.remove(i);
            out.add(new Message.Unping(p.id(), null, p.channel()));
         }
      }

      return out;
   }

   public void receive(Message message, long now) {
      if (message instanceof Message.Ping p && p.sender() != null) {
         this.remove(p.channel(), p.sender(), p.id());
         this.add(p, now, p.lifetimeMs());
      } else if (message instanceof Message.Move mv && mv.sender() != null) {
         this.move(mv);
      } else if (message instanceof Message.Unping u && u.sender() != null) {
         this.remove(u.channel(), u.sender(), u.id());
      }
   }

   public void expire(long now) {
      for (int i = this.active.size() - 1; i >= 0; i--) {
         if (this.active.get(i).expiresAt() <= now) {
            this.active.remove(i);
         }
      }
   }

   public void removeChannel(String name) {
      for (int i = this.active.size() - 1; i >= 0; i--) {
         if (name.equals(this.active.get(i).ping().channel())) {
            this.active.remove(i);
         }
      }
   }

   public void clear() {
      this.active.clear();
   }

   private void add(Message.Ping p, long now, long lifetime) {
      if (this.active.size() >= 64) {
         this.active.remove(0);
      }

      this.active.add(new PingList.Active(p, now, now + lifetime));
   }

   private void move(Message.Move mv) {
      for (int i = 0; i < this.active.size(); i++) {
         PingList.Active a = this.active.get(i);
         Message.Ping p = a.ping();
         if (p.id() == mv.id() && mv.sender().equals(p.sender()) && Objects.equals(mv.channel(), p.channel())) {
            this.active.set(i, new PingList.Active(p.withPosition(mv.dimension(), mv.x(), mv.y(), mv.z()), a.createdAt(), a.expiresAt()));
         }
      }
   }

   private void remove(String channel, String sender, int id) {
      for (int i = this.active.size() - 1; i >= 0; i--) {
         Message.Ping p = this.active.get(i).ping();
         if (p.id() == id && sender.equals(p.sender()) && Objects.equals(channel, p.channel())) {
            this.active.remove(i);
         }
      }
   }

   private static boolean sameSpot(Message.Ping p, String dimension, double x, double y, double z, int entity) {
      if (entity == -1 && p.entity() == -1) {
         double dx = p.x() - x;
         double dy = p.y() - y;
         double dz = p.z() - z;
         return p.dimension().equals(dimension) && dx * dx + dy * dy + dz * dz < 2.25;
      } else {
         return entity == p.entity() && p.dimension().equals(dimension);
      }
   }

   public record Active(Message.Ping ping, long createdAt, long expiresAt) {
   }
}
