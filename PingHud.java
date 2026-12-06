package pl.antke.anarchiaping.hud;

import pl.antke.anarchiaping.compat.Gfx;
import java.util.List;
import net.minecraft.world.level.Level;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import pl.antke.anarchiaping.AnarchiaPing;
import pl.antke.anarchiaping.compat.Heads;
import pl.antke.anarchiaping.compat.TextScale;
import pl.antke.anarchiaping.core.Lobby;
import pl.antke.anarchiaping.core.PingList;
import pl.antke.anarchiaping.gui.Flat;
import pl.antke.anarchiaping.proto.Message;
import pl.antke.anarchiaping.proto.PingMode;
import pl.antke.anarchiaping.proto.PingType;

public final class PingHud {
   private static final int CHALK = 16317180;
   private static final int SUBTLE = 13751771;
   private static final int[] PLAYER_COLORS = new int[]{15113984, 5682409, 40563, 15787074, 29362, 13983232, 13400487, 10066329};
   private static final int SIZE = 6;
   private static final int EDGE_SIZE = 4;
   private static final int GROW_EXTRA = 4;
   private static final long GROW_MS = 150L;
   private static final long FADE_MS = 2000L;
   private static final int CROSSHAIR_R = 24;
   private static final int CROSSHAIR_ALPHA = 64;
   private static final int MARGIN = 14;
   private static final int OUTLINE_A = 136;
   private static final int PILL_A = 102;
   private static final float SMALL = 0.75F;
   private static final float TINY = 0.5F;
   private static final String SEP = " - ";
   private static final int HEAD = 9;
   private static final String[] AGO_S = new String[60];
   private static final String[] AGO_MIN = new String[60];
   private static final String[] METERS = new String[100001];
   private static final String FAR = ">100 000m";
   static final String OVERWORLD = "minecraft:overworld";
   static final String NETHER = "minecraft:the_nether";
   static final String END = "minecraft:the_end";
   private static final String OW_TAG = " (OW)";
   private static ResourceKey<Level> lastKey;
   private static String lastDimension;
   public static boolean hidden;
   public static long perfNanos;
   public static int perfFrames;

   private PingHud() {
   }

   public static void render(GuiGraphicsExtractor ctx) {
      Minecraft mc = Minecraft.getInstance();
      ClientLevel world = mc.level;
      if (!mc.options.hideGui && world != null && mc.player != null) {
         if (world.dimension() != lastKey) {
            lastKey = world.dimension();
            lastDimension = lastKey.identifier().toString();
         }

         int w = ctx.getGuiScaledWidth();
         int h = ctx.getGuiScaledHeight();
         long now = System.currentTimeMillis();
         List<PingList.Active> list = AnarchiaPing.PINGS.view();
         long t0 = System.nanoTime();

         for (int i = 0; !hidden && i < list.size(); i++) {
            marker(ctx, mc, world, list.get(i), now, w, h);
         }

         perfNanos = perfNanos + (System.nanoTime() - t0);
         perfFrames++;
         if (!mc.gui.getDebugOverlay().showDebugScreen()) {
         }
      }
   }

   private static void marker(GuiGraphicsExtractor ctx, Minecraft mc, ClientLevel world, PingList.Active a, long now, int w, int h) {
      Message.Ping p = a.ping();
      if (p.mode() != PingMode.FOLLOW || !mc.options.getCameraType().isFirstPerson() || !mc.getUser().getName().equals(p.sender())) {
         boolean fromOverworld = overworldInNether(p.dimension(), lastDimension);
         if (fromOverworld || p.dimension().equals(lastDimension)) {
            double x = fromOverworld ? p.x() / 8.0 : p.x();
            double y = p.y();
            double z = fromOverworld ? p.z() / 8.0 : p.z();
            long left = a.expiresAt() - now;
            int alpha = left >= 2000L ? 255 : (int)(255L * left / 2000L);
            if (alpha >= 4 && Projection.project(x, y, z)) {
               double dx = x - mc.player.getX();
               double dy = y - mc.player.getY();
               double dz = z - mc.player.getZ();
               double d2 = dx * dx + dy * dy + dz * dz;
               int range = AnarchiaPing.SETTINGS.maxDistance;
               if (range <= 0 || !(d2 > (double)range * range)) {
                  String distance = distance((int)Math.sqrt(d2));
                  if (fromOverworld) {
                     distance = distance + " (OW)";
                  }

                  Font tr = mc.font;
                  float cx = w / 2.0F;
                  float cy = h / 2.0F;
                  float sx = cx + Projection.ndcX * cx;
                  float sy = cy - Projection.ndcY * cy;
                  if (AnarchiaPing.SETTINGS.fadeNearCrosshair && Projection.inFront) {
                     float ox = sx - cx;
                     float oy = sy - cy;
                     if (ox * ox + oy * oy < 576.0F) {
                        alpha = Math.max(4, alpha * 64 / 255);
                     }
                  }

                  int color = alpha << 24 | colorOf(p);
                  int outline = alpha * 136 / 255 << 24;
                  int chalk = alpha << 24 | 16317180;
                  if (Projection.inFront && sx >= 14.0F && sx <= w - 14 && sy >= 14.0F && sy <= h - 14) {
                     long age = now - a.createdAt();
                     int base = markerSize();
                     int size = age >= 0L && age < 150L ? base + (int)(4L * (150L - age) / 150L) : base;
                     int ix = (int)sx;
                     int iy = (int)sy;
                     pin(ctx, ix, iy, size, colorOf(p), alpha, now);
                     label(ctx, tr, p, distance, ago(age), ix, iy + 5, alpha, chalk);
                  } else {
                     float vx = Projection.ndcX * cx;
                     float vy = -Projection.ndcY * cy;
                     if (Math.abs(vx) < 0.001F && Math.abs(vy) < 0.001F) {
                        vy = 1.0F;
                     }

                     float kx = Math.abs(vx) > 0.001F ? (cx - 14.0F) / Math.abs(vx) : Float.MAX_VALUE;
                     float ky = Math.abs(vy) > 0.001F ? (cy - 14.0F) / Math.abs(vy) : Float.MAX_VALUE;
                     boolean side = kx <= ky;
                     float k = Math.min(kx, ky);
                     int ex = (int)(cx + vx * k);
                     int ey = (int)(cy + vy * k);
                     badge(ctx, ex, ey, 4, colorOf(p), alpha);
                     if (p.lobby() != null && AnarchiaPing.SETTINGS.showLobby) {
                        String label = Lobby.label(p.lobby());
                        int bw = tr.width(label) + 6;
                        int by = side ? ey - 4 - 14 : (vy > 0.0F ? ey - 4 - 24 : ey + 4 + 14);
                        lobbyPill(ctx, tr, label, ex - bw / 2, Math.max(2, by), p.lobby().equals(AnarchiaPing.lobby), alpha);
                     }

                     int dw = tr.width(distance);
                     if (side) {
                        String arrow = vx > 0.0F ? ">" : "<";
                        int aw = tr.width(arrow);
                        int ax = vx > 0.0F ? ex + 4 + 3 : ex - 4 - 3 - aw;
                        int tx = vx > 0.0F ? ex - 4 - 4 - dw : ex + 4 + 4;
                        Gfx.shadowText(ctx, tr, arrow, ax, ey - 4, color);
                        Gfx.shadowText(ctx, tr, distance, tx, ey - 4, chalk);
                     } else {
                        String arrow = vy > 0.0F ? "v" : "^";
                        int ay = vy > 0.0F ? ey + 4 + 2 : ey - 4 - 10;
                        int ty = vy > 0.0F ? ey - 4 - 11 : ey + 4 + 3;
                        Gfx.shadowText(ctx, tr, arrow, ex - tr.width(arrow) / 2, ay, color);
                        Gfx.shadowText(ctx, tr, distance, ex - dw / 2, ty, chalk);
                     }
                  }
               }
            }
         }
      }
   }

   private static void label(GuiGraphicsExtractor ctx, Font tr, Message.Ping p, String distance, String ago, int cx, int top, int alpha, int chalk) {
      boolean nick = AnarchiaPing.SETTINGS.showNick && p.sender() != null;
      boolean lobby = AnarchiaPing.SETTINGS.showLobby && p.lobby() != null;
      boolean info = AnarchiaPing.SETTINGS.showDistance;
      boolean age = AnarchiaPing.SETTINGS.showAge;
      int nw = nick ? tr.width(p.sender()) : 0;
      int line1 = nick ? 13 + nw : 0;
      String lobbyLabel = lobby ? Lobby.label(p.lobby()) : null;
      int dw = info ? tr.width(distance) : 0;
      int sw = tr.width(" - ");
      int aw = age ? tr.width(ago) : 0;
      int lw = lobby ? tr.width(lobbyLabel) : 0;
      int raw = dw + (info && lobby ? sw : 0) + lw;
      int line2 = Math.round(raw * 0.75F);
      int h2 = line2 > 0 ? 6 : 0;
      int line3 = Math.round(aw * 0.5F);
      int h3 = line3 > 0 ? 5 : 0;
      if (line1 != 0 || line2 != 0 || line3 != 0) {
         boolean first = line1 > 0;
         int pw = Math.max(line1, Math.max(line2, line3)) + 8;
         int ph = 3 + (first ? 10 : 0) + (first && h2 > 0 ? 2 : 0) + h2 + (h3 > 0 ? 2 + h3 : 0) + 3;
         int px = cx - pw / 2;
         Flat.fastRound(ctx, px - 2, top - 2, pw + 4, ph + 4, 5, alpha * 26 / 255 << 24 | 11032055);
         Flat.fastRound(ctx, px - 1, top - 1, pw + 2, ph + 2, 4, alpha * 120 / 255 << 24 | 10980346);
         Flat.fastRound(ctx, px, top, pw, ph, 3, alpha * 190 / 255 << 24 | 1182246);
         int ty = top + 3;
         if (first) {
            int lx = cx - line1 / 2;
            int border = alpha << 24 | colorOf(p);
            PlayerInfo entry = entryFor(p.sender());
            if (entry != null && alpha >= 128) {
               head(ctx, entry, lx + 1, ty + 1, border);
            } else {
               Flat.fastRound(ctx, lx, ty, 11, 11, 2, Flat.alpha(colorOf(p), alpha * 136 / 255));
            }

            Gfx.text(ctx, tr, p.sender(), lx + 9 + 4, ty + 1, chalk, true);
            ty += 12;
         }

         if (h2 > 0) {
            int subtle = alpha << 24 | 13751771;
            TextScale.push(ctx, cx - line2 / 2.0F, ty, 0.75F);
            int x = 0;
            if (info) {
               Gfx.text(ctx, tr, distance, x, 0, subtle, false);
               x += dw;
               if (lobby) {
                  Gfx.text(ctx, tr, " - ", x, 0, subtle, false);
                  x += sw;
               }
            }

            if (lobby) {
               int lc = p.lobby().equals(AnarchiaPing.lobby) ? -15681151 : -7643914;
               Gfx.text(ctx, tr, lobbyLabel, x, 0, alpha << 24 | lc & 16777215, false);
            }

            TextScale.pop(ctx);
            ty += h2 + 2;
         }

         if (h3 > 0) {
            TextScale.push(ctx, cx - line3 / 2.0F, ty, 0.5F);
            Gfx.text(ctx, tr, ago, 0, 0, alpha << 24 | 13751771, false);
            TextScale.pop(ctx);
         }
      }
   }

   private static void lobbyPill(GuiGraphicsExtractor ctx, Font tr, String label, int x, int y, boolean same, int alpha) {
      int bw = tr.width(label) + 6;
      Flat.fastRound(ctx, x, y, bw, 10, 5, Flat.alpha(same ? -15681151 : -7643914, alpha));
      Gfx.text(ctx, tr, label, x + 3, y + 1, alpha << 24 | 16317180, false);
   }

   private static int argb(int alpha, int rgb) {
      return Math.max(0, Math.min(255, alpha)) << 24 | rgb & 16777215;
   }

   private static void disc(GuiGraphicsExtractor ctx, int cx, int cy, int r, int color) {
      Flat.round(ctx, cx - r, cy - r, r * 2, r * 2, r, color);
   }

   private static void cone(GuiGraphicsExtractor ctx, int x, int fromY, int tipY, int half0, int color) {
      int len = Math.max(1, tipY - fromY);

      for (int i = 0; i <= len; i++) {
         int half = Math.round(half0 * (1.0F - (float)i / len));
         Gfx.fill(ctx, x - half, fromY + i, x + half + 1, fromY + i + 1, color);
      }
   }

   private static void pin(GuiGraphicsExtractor ctx, int x, int tipY, int size, int rgb, int alpha, long now) {
      int r = size + 2;
      int cy = tipY - Math.round(r * 1.9F);
      float phase = (float)(now % 1600L) / 1600.0F;
      int pr = 3 + Math.round(phase * 10.0F);
      Flat.ring(ctx, x - pr, tipY - pr / 2, pr * 2, pr, Math.max(1, pr / 2), argb(Math.round((1.0F - phase) * 110.0F * alpha / 255.0F), 12891645));
      disc(ctx, x, cy, r + 4, argb(alpha * 22 / 255, 11032055));
      disc(ctx, x, cy, r + 2, argb(alpha * 48 / 255, 11032055));
      int dark = argb(alpha * 190 / 255, 656404);
      cone(ctx, x, cy, tipY + 1, r + 1, dark);
      disc(ctx, x, cy, r + 1, dark);
      int fill = argb(alpha, rgb);
      cone(ctx, x, cy, tipY, r, fill);
      disc(ctx, x, cy, r, fill);
      int ir = Math.max(2, r / 3);
      disc(ctx, x, cy, ir + 1, argb(alpha * 70 / 255, 656404));
      disc(ctx, x, cy, ir, argb(alpha, 16777215));
   }

   private static void badge(GuiGraphicsExtractor ctx, int x, int y, int r, int rgb, int alpha) {
      disc(ctx, x, y, r + 3, argb(alpha * 40 / 255, 11032055));
      disc(ctx, x, y, r + 1, argb(alpha * 190 / 255, 656404));
      disc(ctx, x, y, r, argb(alpha, rgb));
      disc(ctx, x, y, Math.max(1, r / 3), argb(alpha, 16777215));
   }

   public static int markerSize() {
      return Math.max(3, Math.round(6.0F * AnarchiaPing.SETTINGS.markerScale));
   }

   public static void sample(GuiGraphicsExtractor ctx, Font tr, Message.Ping p, String distance, String ago, int x, int y) {
      int size = markerSize();
      pin(ctx, x, y + size + 2, size, colorOf(p), 255, System.currentTimeMillis());
      label(ctx, tr, p, distance, ago, x, y + size + 7, 255, -460036);
   }

   public static PlayerInfo entryFor(String name) {
      Minecraft mc = Minecraft.getInstance();
      ClientPacketListener net = mc.getConnection();
      if (net != null && name != null) {
         if (mc.level != null) {
            for (AbstractClientPlayer pl : mc.level.players()) {
               if (name.equals(pl.getName().getString())) {
                  PlayerInfo e = net.getPlayerInfo(pl.getUUID());
                  if (e != null) {
                     return e;
                  }
               }
            }
         }

         return net.getPlayerInfo(name);
      } else {
         return null;
      }
   }

   public static boolean headByName(GuiGraphicsExtractor ctx, String nick, int x, int y, int border) {
      if (!Heads.draw(ctx, nick, x, y, 9)) {
         return false;
      } else {
         Gfx.fill(ctx, x - 1, y - 1, x + 9 + 1, y, border);
         Gfx.fill(ctx, x - 1, y + 9, x + 9 + 1, y + 9 + 1, border);
         Gfx.fill(ctx, x - 1, y, x, y + 9, border);
         Gfx.fill(ctx, x + 9, y, x + 9 + 1, y + 9, border);
         return true;
      }
   }

   public static void head(GuiGraphicsExtractor ctx, PlayerInfo entry, int x, int y, int border) {
      Gfx.fill(ctx, x - 1, y - 1, x + 9 + 1, y, border);
      Gfx.fill(ctx, x - 1, y + 9, x + 9 + 1, y + 9 + 1, border);
      Gfx.fill(ctx, x - 1, y, x, y + 9, border);
      Gfx.fill(ctx, x + 9, y, x + 9 + 1, y + 9, border);
      PlayerFaceRenderer.draw(ctx, entry.getSkin(), x, y, 9);
   }

   static String ago(long ms) {
      long s = Math.max(0L, ms / 1000L);
      if (s < 60L) {
         String r = AGO_S[(int)s];
         if (r == null) {
            r = s + "s";
            AGO_S[(int)s] = r;
         }

         return r;
      } else {
         int m = (int)Math.min(s / 60L, (long)(AGO_MIN.length - 1));
         String r = AGO_MIN[m];
         if (r == null) {
            r = m + "min";
            AGO_MIN[m] = r;
         }

         return r;
      }
   }

   public static void shape(GuiGraphicsExtractor ctx, PingType type, int x, int y, int s, int color) {
      int row = -s;

      while (row <= s) {
         int half = halfWidth(type, row, s);
         int end = row + 1;

         while (end <= s && halfWidth(type, end, s) == half) {
            end++;
         }

         if (half >= 0) {
            Gfx.fill(ctx, x - half, y + row, x + half + 1, y + end, color);
         }

         row = end;
      }
   }

   private static int halfWidth(PingType type, int row, int s) {
      int a = Math.abs(row);

      return switch (type) {
         case HERE -> s - a;
         case DANGER -> (row + s) * 2 / 3;
         case GOING -> row < 0 ? s / 3 : s - row;
         case LOOT -> row < -s / 2 ? -1 : s;
         case GATHER -> (int)Math.sqrt(s * s - row * row);
         case HELP -> a <= s / 3 ? s : s / 3;
      };
   }

   public static int colorOf(Message.Ping p) {
      return p.color() != -1 ? p.color() : playerColor(p.sender());
   }

   public static int ownColor(String nick) {
      int c = AnarchiaPing.SETTINGS.playerColor;
      return c >= 0 ? c : playerColor(nick);
   }

   public static int memberColor(String member, String own) {
      if (member.equals(own)) {
         return ownColor(member);
      } else {
         Integer c = AnarchiaPing.MEMBER_COLOR.get(member);
         return c != null ? c : playerColor(member);
      }
   }

   public static int paletteSize() {
      return PLAYER_COLORS.length;
   }

   public static int palette(int i) {
      return PLAYER_COLORS[i];
   }

   public static int paletteIndex(int color) {
      for (int i = 0; i < PLAYER_COLORS.length; i++) {
         if (PLAYER_COLORS[i] == color) {
            return i;
         }
      }

      return -1;
   }

   public static int playerColor(String nick) {
      return nick == null ? 16317180 : PLAYER_COLORS[Math.floorMod(nick.hashCode(), PLAYER_COLORS.length)];
   }

   public static boolean overworldInNether(String pingDimension, String myDimension) {
      return "minecraft:overworld".equals(pingDimension) && "minecraft:the_nether".equals(myDimension);
   }

   public static String distance(int meters) {
      if (meters >= METERS.length) {
         return ">100 000m";
      } else {
         String s = METERS[Math.max(0, meters)];
         if (s == null) {
            s = (meters >= 10000 ? meters / 1000 + " " + String.format("%03d", meters % 1000) : String.valueOf(meters)) + "m";
            METERS[Math.max(0, meters)] = s;
         }

         return s;
      }
   }
}
