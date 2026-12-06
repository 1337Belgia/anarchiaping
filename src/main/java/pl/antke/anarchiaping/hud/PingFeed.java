package pl.antke.anarchiaping.hud;

import java.util.Arrays;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import pl.antke.anarchiaping.AnarchiaPing;
import pl.antke.anarchiaping.gui.Flat;
import pl.antke.anarchiaping.proto.PingType;

public final class PingFeed {
   private static final int MAX = 3;
   private static final long SHOW_MS = 6000L;
   private static final long FADE_MS = 1000L;
   private static final long SLIDE_MS = 150L;
   private static final int H = 16;
   private static final int GAP = 3;
   private static final int LEFT = 6;
   private static final int BOTTOM = 6;
   private static final int HEAD = 8;
   private static final int HEAD_MIN_ALPHA = 160;
   private static final String[] NICK = new String[3];
   private static final String[] TYPE = new String[3];
   private static final String[] DIST = new String[3];
   private static final int[] NICK_W = new int[3];
   private static final int[] TYPE_W = new int[3];
   private static final int[] DIST_W = new int[3];
   private static final int[] COLOR = new int[3];
   private static final long[] AT = new long[3];
   private static int next;

   private PingFeed() {
   }

   public static void add(String sender, int color, PingType type, String dist, long now) {
      TextRenderer tr = MinecraftClient.getInstance().textRenderer;
      NICK[next] = sender;
      TYPE[next] = I18n.translate("anarchiaping.type." + type.wire(), new Object[0]);
      DIST[next] = dist;
      NICK_W[next] = tr.getWidth(sender);
      TYPE_W[next] = tr.getWidth(TYPE[next]);
      DIST_W[next] = tr.getWidth(DIST[next]);
      COLOR[next] = color & 16777215;
      AT[next] = now;
      next = (next + 1) % 3;
   }

   public static void clear() {
      Arrays.fill(NICK, null);
   }

   public static void render(DrawContext ctx) {
      MinecraftClient mc = MinecraftClient.getInstance();
      if (!mc.options.hudHidden && mc.player != null && mc.currentScreen == null) {
         TextRenderer tr = mc.textRenderer;
         ClientPlayNetworkHandler net = mc.getNetworkHandler();
         long now = System.currentTimeMillis();
         int corner = Math.floorMod(AnarchiaPing.SETTINGS.feedCorner, 4);
         boolean right = corner >= 2;
         boolean top = corner == 1 || corner == 2;
         int y = top ? 6 : ctx.getScaledWindowHeight() - 6 - 16;
         int step = top ? 19 : -19;

         for (int i = 1; i <= 3; i++) {
            int k = (next - i + 3) % 3;
            String nick = NICK[k];
            long age = now - AT[k];
            if (nick != null && age < 6000L) {
               int alpha = age < 5000L ? 255 : (int)(255L * (6000L - age) / 1000L);
               if (alpha >= 8) {
                  PlayerListEntry entry = alpha >= 160 && net != null ? net.getPlayerListEntry(nick) : null;
                  int headW = entry != null ? 12 : 0;
                  int tagW = TYPE_W[k] + 6;
                  int w = 8 + headW + NICK_W[k] + 4 + tagW + 4 + DIST_W[k] + 6;
                  int x = right ? ctx.getScaledWindowWidth() - 6 - w : 6;
                  if (age < 150L) {
                     float t = (float)age / 150.0F;
                     int slide = Math.round((w + 6) * (1.0F - t) * (1.0F - t));
                     x += right ? slide : -slide;
                  }

                  int color = alpha << 24 | COLOR[k];
                  Flat.round(ctx, x - 2, y - 2, w + 4, 20, 5, alpha * 24 / 255 << 24 | 11032055);
                  Flat.round(ctx, x - 1, y - 1, w + 2, 18, 4, alpha * 110 / 255 << 24 | 10980346);
                  Flat.round(ctx, x, y, w, 16, 3, alpha * 215 / 255 << 24 | 1182246);
                  ctx.fill(x, y + 2, x + 3, y + 16 - 2, color);
                  int tx = x + 8;
                  int ty = y + 4;
                  if (entry != null) {
                     PingHud.head(ctx, entry, tx, y + 4, color);
                     tx += headW;
                  }

                  ctx.drawText(tr, nick, tx, ty, Flat.alpha(-460036, alpha), false);
                  tx += NICK_W[k] + 4;
                  Flat.pill(ctx, tx, y + 3, tagW, 10, alpha * 51 / 255 << 24 | COLOR[k]);
                  ctx.drawText(tr, TYPE[k], tx + 3, ty, color, false);
                  tx += tagW + 4;
                  ctx.drawText(tr, DIST[k], tx, ty, Flat.alpha(-3883290, alpha), false);
                  y += step;
               }
            }
         }
      }
   }
}
