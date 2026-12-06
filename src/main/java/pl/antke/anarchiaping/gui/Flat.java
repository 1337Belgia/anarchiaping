package pl.antke.anarchiaping.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import pl.antke.anarchiaping.compat.TextScale;

public final class Flat {
   public static final int BACKDROP = -1710882289;
   public static final int BG = -804124122;
   public static final int OUTLINE = 1353157626;
   public static final int SIDEBAR = -1341454824;
   public static final int SURFACE = 385875967;
   public static final int SURFACE_HOVER = 780885238;
   public static final int STROKE = 822083583;
   public static final int WELL = -2147023854;
   public static final int TEXT = -460036;
   public static final int MUTED = -3883290;
   public static final int DIM = -7436112;
   public static final int ACCENT = -7643914;
   public static final int OK = -15681151;
   public static final int WARN = -680437;
   public static final int ALARM = -7643914;
   public static final int HAIRLINE = 1353157626;
   public static final int ROW_H = 24;
   public static final int ROW_GAP = 4;

   private Flat() {
   }

   public static void border(DrawContext ctx, int x, int y, int w, int h, int color) {
      ctx.fill(x, y, x + w, y + 1, color);
      ctx.fill(x, y + h - 1, x + w, y + h, color);
      ctx.fill(x, y + 1, x + 1, y + h - 1, color);
      ctx.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
   }

   public static void box(DrawContext ctx, int x, int y, int w, int h, boolean hovered, boolean focused) {
      if (hovered) {
         round(ctx, x, y, w, h, 2, 780885238);
      }

      if (focused) {
         ctx.fill(x, y + 4, x + 2, y + h - 4, -7643914);
      }
   }

   private static float guiScale() {
      return (float)MinecraftClient.getInstance().getWindow().getScaleFactor();
   }

   private static float edge(float rad, int dist) {
      float d = rad - (dist + 0.5F);
      return d <= 0.0F ? 0.0F : rad - (float)Math.sqrt(Math.max(0.0F, rad * rad - d * d));
   }

   private static void span(DrawContext ctx, int row, int dist, int w, float rad, int color, boolean left, boolean right) {
      float e = edge(rad, dist);
      int full = (int)Math.ceil(e);
      int lx = left ? full : 0;
      int rx = right ? w - full : w;
      if (rx > lx) {
         ctx.fill(lx, row, rx, row + 1, color);
      }

      float cov = full - e;
      if (cov > 0.02F && full > 0) {
         int c = alpha(color, Math.round((color >>> 24) * cov));
         if (left) {
            ctx.fill(full - 1, row, full, row + 1, c);
         }

         if (right) {
            ctx.fill(w - full, row, w - full + 1, row + 1, c);
         }
      }
   }

   public static void fastRound(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
      if (w > 0 && h > 0) {
         r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
         int k = 0;

         while (k < r && inset(r, k) > 0) {
            k++;
         }

         int i = 0;

         while (i < k) {
            int in = inset(r, i);
            int j = i + 1;

            while (j < k && inset(r, j) == in) {
               j++;
            }

            ctx.fill(x + in, y + i, x + w - in, y + j, color);
            ctx.fill(x + in, y + h - j, x + w - in, y + h - i, color);
            i = j;
         }

         if (h - k > k) {
            ctx.fill(x, y + k, x + w, y + h - k, color);
         }
      }
   }

   private static int inset(int r, int i) {
      float d = r - (i + 0.5F);
      return Math.round(r - (float)Math.sqrt(Math.max(0.0F, r * r - d * d)));
   }

   public static void round(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
      shape(ctx, x, y, w, h, r, color, true);
   }

   public static void roundLeft(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
      shape(ctx, x, y, w, h, r, color, false);
   }

   private static void shape(DrawContext ctx, int x, int y, int w, int h, int r, int color, boolean right) {
      if (w > 0 && h > 0) {
         r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
         float g = guiScale();
         int pw = Math.round(w * g);
         int ph = Math.round(h * g);
         float rad = r * g;
         TextScale.push(ctx, x, y, 1.0F / g);
         int k = Math.min((int)Math.ceil(rad), ph / 2);

         for (int i = 0; i < k; i++) {
            span(ctx, i, i, pw, rad, color, true, right);
            span(ctx, ph - 1 - i, i, pw, rad, color, true, right);
         }

         if (ph - k > k) {
            ctx.fill(0, k, pw, ph - k, color);
         }

         TextScale.pop(ctx);
      }
   }

   public static void ring(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
      if (w > 0 && h > 0) {
         r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
         float g = guiScale();
         int pw = Math.round(w * g);
         int ph = Math.round(h * g);
         float rad = r * g;
         int t = Math.max(1, Math.round(g));
         TextScale.push(ctx, x, y, 1.0F / g);
         int k = Math.min(Math.max((int)Math.ceil(rad), t), ph / 2);

         for (int i = 0; i < k; i++) {
            ringRow(ctx, i, i, pw, rad, t, color);
            ringRow(ctx, ph - 1 - i, i, pw, rad, t, color);
         }

         if (ph - k > k) {
            ctx.fill(0, k, t, ph - k, color);
            ctx.fill(pw - t, k, pw, ph - k, color);
         }

         TextScale.pop(ctx);
      }
   }

   private static void ringRow(DrawContext ctx, int row, int dist, int w, float rad, int t, int color) {
      if (dist < t) {
         span(ctx, row, dist, w, rad, color, true, true);
      } else {
         float eo = edge(rad, dist);
         int full = (int)Math.ceil(eo);
         float ri = rad - t;
         int in = Math.max(full + 1, (int)Math.ceil(ri <= 0.0F ? t : t + edge(ri, dist - t)));
         ctx.fill(full, row, in, row + 1, color);
         ctx.fill(w - in, row, w - full, row + 1, color);
         float cov = full - eo;
         if (cov > 0.02F && full > 0) {
            int c = alpha(color, Math.round((color >>> 24) * cov));
            ctx.fill(full - 1, row, full, row + 1, c);
            ctx.fill(w - full, row, w - full + 1, row + 1, c);
         }
      }
   }

   public static void microLabel(DrawContext ctx, TextRenderer tr, String[] chars, int x, int y, int color) {
      TextScale.push(ctx, x, y, 0.85F);
      int cx = 0;

      for (String c : chars) {
         ctx.drawText(tr, c, cx, 0, color, false);
         cx += tr.getWidth(c);
      }

      TextScale.pop(ctx);
   }

   public static String[] chars(String s) {
      String u = s;
      String[] out = new String[s.length()];

      for (int i = 0; i < out.length; i++) {
         out[i] = u.substring(i, i + 1);
      }

      return out;
   }

   public static void outlined(DrawContext ctx, int x, int y, int w, int h, int r, int fill, int stroke) {
      round(ctx, x, y, w, h, r, stroke);
      round(ctx, x + 1, y + 1, w - 2, h - 2, Math.max(0, r - 1), fill);
   }

   public static void card(DrawContext ctx, int x, int y, int w, int h, boolean hovered) {
      outlined(ctx, x, y, w, h, 4, hovered ? 780885238 : 385875967, hovered ? -1869914890 : 822083583);
   }

   public static void dashed(DrawContext ctx, int x, int y, int w, int h, int color) {
      for (int i = 2; i < w - 2; i += 7) {
         int e = Math.min(i + 4, w - 2);
         ctx.fill(x + i, y, x + e, y + 1, color);
         ctx.fill(x + i, y + h - 1, x + e, y + h, color);
      }

      for (int i = 2; i < h - 2; i += 7) {
         int e = Math.min(i + 4, h - 2);
         ctx.fill(x, y + i, x + 1, y + e, color);
         ctx.fill(x + w - 1, y + i, x + w, y + e, color);
      }
   }

   public static void shadow(DrawContext ctx, int x, int y, int w, int h, int r) {
      glow(ctx, x, y, w, h, r, 11032055);
   }

   public static void glow(DrawContext ctx, int x, int y, int w, int h, int r, int rgb) {
      for (int i = 9; i >= 1; i--) {
         int a = 3 + Math.round((10 - i) * 1.5F);
         round(ctx, x - i, y - i, w + 2 * i, h + 2 * i, r + i, a << 24 | rgb & 16777215);
      }
   }

   public static void gloss(DrawContext ctx, int x, int y, int w, int h, int r) {
      ctx.fill(x + r + 2, y + 1, x + w - r - 2, y + 2, 1442840575);
      ctx.fillGradient(x + r, y + 2, x + w - r, y + Math.max(4, h / 3), 486539263, 16777215);
   }

   public static void pill(DrawContext ctx, int x, int y, int w, int h, int color) {
      round(ctx, x, y, w, h, h / 2, color);
   }

   public static void dot(DrawContext ctx, int x, int y, int color) {
      int rgb = color & 16777215;
      round(ctx, x - 4, y - 4, 8, 8, 4, 570425344 | rgb);
      round(ctx, x - 3, y - 3, 6, 6, 3, 1140850688 | rgb);
      round(ctx, x - 2, y - 2, 4, 4, 2, 0xFF000000 | rgb);
   }

   public static int alpha(int color, int a) {
      return a << 24 | color & 16777215;
   }

   public static int mix(int from, int to, float t) {
      int a = mixByte(from >>> 24, to >>> 24, t);
      int r = mixByte(from >> 16 & 0xFF, to >> 16 & 0xFF, t);
      int g = mixByte(from >> 8 & 0xFF, to >> 8 & 0xFF, t);
      int b = mixByte(from & 0xFF, to & 0xFF, t);
      return a << 24 | r << 16 | g << 8 | b;
   }

   private static int mixByte(int a, int b, float t) {
      return a + Math.round((b - a) * t);
   }
}
