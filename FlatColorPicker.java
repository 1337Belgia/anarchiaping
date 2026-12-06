package pl.antke.anarchiaping.gui;

import pl.antke.anarchiaping.compat.Gfx;
import java.util.Locale;
import java.util.function.IntConsumer;
import net.minecraft.network.chat.Component;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import pl.antke.anarchiaping.compat.ColorWheelTexture;
import pl.antke.anarchiaping.compat.TextScale;

public final class FlatColorPicker extends ColorWheelTexture.Base {
   static final int[] PRESETS = new int[]{3900150, 2450411, 1920728, 6333946, 3718648, 440020, 2278750, 16498468, 16347926, 15680580, 11032055, 16777215};
   private static final int PAD = 12;
   private static final int WHEEL = 104;
   private static final int RING = 9;
   private static final int IPAD = 6;
   private static final int SW = 12;
   private static final int SW_GAP = 3;
   private static final int COLS = 6;
   private static final int PREVIEW_W = 34;
   private static final int PREVIEW_H = 16;
   private static final float TAU = (float) (Math.PI * 2);
   private static int[] pixels = new int[0];
   private static int pixSize = -1;
   private static float pixHue = -1.0F;
   private static float pixScale = -1.0F;
   private static float pixCx = -1.0F;
   private static float pixCy = -1.0F;
   private static FlatColorPicker pixOwner;
   private final int baseH;
   private final int autoColor;
   private final IntConsumer onChange;
   private final Component txtNew = Component.translatable("anarchiaping.color.new");
   private final Component txtAuto = Component.translatable("anarchiaping.color.auto");
   private final Component txtHex = Component.translatable("anarchiaping.color.hex");
   private boolean auto;
   private int rgb;
   private String hex;
   private int swatchBorder;
   private final float[] hsv = new float[3];
   private boolean expanded;
   private boolean up;
   private int bottomLimit = Integer.MAX_VALUE;
   private int dragMode;
   private boolean hexEditing;
   private String hexBuffer = "";
   private float hx;
   private float hy;
   private float wx;
   private float wy;
   private float bx;
   private float by;

   public FlatColorPicker(int x, int y, int w, int h, Component label, int color, int autoColor, IntConsumer onChange) {
      super(x, y, w, h, label);
      this.baseH = h;
      this.autoColor = autoColor & 16777215;
      this.onChange = onChange;
      if (color < 0) {
         this.auto = true;
         this.setFromRgb(this.autoColor);
      } else {
         this.setFromRgb(color);
      }
   }

   public int getColor() {
      return this.auto ? -1 : this.rgb;
   }

   public boolean isExpanded() {
      return this.expanded;
   }

   public boolean collapse() {
      if (!this.expanded) {
         return false;
      } else {
         this.hexEditing = false;
         this.setExpanded(false);
         return true;
      }
   }

   public void setBottomLimit(int limit) {
      this.bottomLimit = limit;
   }

   private void setExpanded(boolean e) {
      this.expanded = e;
      this.up = e && this.getY() + this.baseH + 4 + panelH() > this.bottomLimit;
      this.height = e && !this.up ? this.baseH + 4 + panelH() : this.baseH;
   }

   public boolean isMouseOver(double mouseX, double mouseY) {
      return super.isMouseOver(mouseX, mouseY)
         || this.expanded && this.visible && inside(mouseX, mouseY, this.getX(), this.panelY(), this.width, panelH());
   }

   private void setFromRgb(int c) {
      this.rgb = c & 16777215;
      this.hex = formatHex(this.rgb);
      this.swatchBorder = borderFor(this.rgb);
      rgbToHsv(this.rgb, this.hsv);
   }

   private void setAuto() {
      this.auto = true;
      this.hexEditing = false;
      this.setFromRgb(this.autoColor);
      this.emit();
   }

   private void emit() {
      this.onChange.accept(this.getColor());
   }

   private static int borderFor(int c) {
      float lum = (0.299F * (c >> 16 & 0xFF) + 0.587F * (c >> 8 & 0xFF) + 0.114F * (c & 0xFF)) / 255.0F;
      return Flat.mix(0xFF000000 | c, lum > 0.5F ? -16777216 : -1, 0.4F);
   }

   private int panelY() {
      return this.up ? this.getY() - 4 - panelH() : this.getY() + this.baseH + 4;
   }

   private static int panelH() {
      return 116;
   }

   private int cx() {
      return this.getX() + 6 + 4 + 52;
   }

   private int cy() {
      return this.panelY() + 6 + 52;
   }

   private int rightX() {
      return this.getX() + 6 + 4 + 104 + 14;
   }

   private void computeVertices() {
      float rt = 40.0F;
      float a = this.hsv[0] * (float) (Math.PI * 2);
      float c = this.cx() + 0.5F;
      float d = this.cy() + 0.5F;
      this.hx = c + rt * (float)Math.cos(a);
      this.hy = d + rt * (float)Math.sin(a);
      this.wx = c + rt * (float)Math.cos(a + (float) (Math.PI * 2.0 / 3.0));
      this.wy = d + rt * (float)Math.sin(a + (float) (Math.PI * 2.0 / 3.0));
      this.bx = c + rt * (float)Math.cos(a + (float) (Math.PI * 4.0 / 3.0));
      this.by = d + rt * (float)Math.sin(a + (float) (Math.PI * 4.0 / 3.0));
   }

   private static boolean inside(double mx, double my, int x, int y, int w, int h) {
      return mx >= x && mx < x + w && my >= y && my < y + h;
   }

   @Override
   protected boolean pressed(double mx, double my, int button) {
      if (button == 1) {
         this.setAuto();
         this.playDownSound(Minecraft.getInstance().getSoundManager());
         return true;
      } else if (my >= this.getY() && my < this.getY() + this.baseH) {
         this.playDownSound(Minecraft.getInstance().getSoundManager());
         this.hexEditing = false;
         this.setExpanded(!this.expanded);
         return true;
      } else if (!this.expanded) {
         return true;
      } else {
         double dx = mx - this.cx();
         double dy = my - this.cy();
         double dist = Math.sqrt(dx * dx + dy * dy);
         int ro = 52;
         if (dist >= ro - 9 - 1 && dist <= ro + 2) {
            this.dragMode = 2;
            this.updateDrag(mx, my);
            return true;
         } else if (dist < ro - 9) {
            this.dragMode = 1;
            this.updateDrag(mx, my);
            return true;
         } else {
            int rx = this.rightX();
            int py = this.panelY() + 6;
            if (inside(mx, my, rx, py + 29, 90, 12)) {
               this.hexEditing = true;
               this.hexBuffer = this.hex.substring(1);
               return true;
            } else {
               this.hexEditing = false;
               if (inside(mx, my, rx + 34 + 6, py + 10, 34, 16)) {
                  this.setAuto();
                  return true;
               } else {
                  int gy = py + 44;

                  for (int i = 0; i < PRESETS.length; i++) {
                     int sx = rx + i % 6 * 15;
                     int sy = gy + i / 6 * 15;
                     if (inside(mx, my, sx, sy, 12, 12)) {
                        this.auto = false;
                        this.setFromRgb(PRESETS[i]);
                        this.emit();
                        return true;
                     }
                  }

                  return true;
               }
            }
         }
      }
   }

   @Override
   protected void dragged(double mx, double my) {
      if (this.dragMode != 0) {
         this.updateDrag(mx, my);
      }
   }

   @Override
   protected void released() {
      this.dragMode = 0;
   }

   private void updateDrag(double mx, double my) {
      if (this.dragMode == 2) {
         float h = (float)Math.atan2(my - this.cy(), mx - this.cx()) / (float) (Math.PI * 2);
         if (h < 0.0F) {
            h++;
         }

         this.hsv[0] = Math.min(0.9999F, h);
      } else if (this.dragMode == 1) {
         this.computeVertices();
         float px = (float)mx;
         float py = (float)my;
         float den = (this.wy - this.by) * (this.hx - this.bx) + (this.bx - this.wx) * (this.hy - this.by);
         if (Math.abs(den) < 1.0E-4F) {
            return;
         }

         float l1 = Math.max(0.0F, ((this.wy - this.by) * (px - this.bx) + (this.bx - this.wx) * (py - this.by)) / den);
         float l2 = Math.max(0.0F, ((this.by - this.hy) * (px - this.bx) + (this.hx - this.bx) * (py - this.by)) / den);
         float l3 = Math.max(0.0F, 1.0F - l1 - l2);
         float s = l1 + l2 + l3;
         if (s <= 0.0F) {
            return;
         }

         l1 /= s;
         l2 /= s;
         float v = l1 + l2;
         this.hsv[2] = clamp01(v);
         this.hsv[1] = v > 0.001F ? clamp01(l1 / v) : 0.0F;
      }

      int c = hsvToRgb(this.hsv[0], this.hsv[1], this.hsv[2]);
      if (this.auto || c != this.rgb) {
         this.auto = false;
         this.rgb = c;
         this.hex = formatHex(c);
         this.swatchBorder = borderFor(c);
         this.emit();
      }
   }

   @Override
   protected boolean keyed(int key) {
      if (!this.hexEditing) {
         if (key != 257 && key != 335 && key != 32) {
            return false;
         } else {
            this.setExpanded(!this.expanded);
            return true;
         }
      } else {
         if (key == 257 || key == 335) {
            int c = parseHex(this.hexBuffer);
            if (c >= 0) {
               this.auto = false;
               this.setFromRgb(c);
               this.emit();
            }

            this.hexEditing = false;
         } else if (key == 256) {
            this.hexEditing = false;
         } else if (key == 259 && !this.hexBuffer.isEmpty()) {
            this.hexBuffer = this.hexBuffer.substring(0, this.hexBuffer.length() - 1);
         }

         return true;
      }
   }

   @Override
   protected boolean typed(int codepoint) {
      if (!this.hexEditing) {
         return false;
      } else {
         int c = Character.toUpperCase(codepoint);
         if (this.hexBuffer.length() < 6 && (c >= 48 && c <= 57 || c >= 65 && c <= 70)) {
            this.hexBuffer = this.hexBuffer + (char)c;
         }

         return true;
      }
   }

   public void setFocused(boolean focused) {
      super.setFocused(focused);
      if (!focused) {
         this.hexEditing = false;
      }
   }

   @Override
   protected void extractWidgetRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
      Font tr = Minecraft.getInstance().font;
      int x = this.getX();
      int y = this.getY();
      int w = this.width;
      boolean hov = this.active && inside(mouseX, mouseY, x, y, w, this.baseH);
      Flat.box(context, x, y, w, this.baseH, hov || this.expanded, this.isFocused());
      int swX = x + w - 12 - 24;
      int swY = y + (this.baseH - 12) / 2;
      Flat.outlined(context, swX, swY, 24, 12, 3, 0xFF000000 | this.rgb, this.swatchBorder);
      int ty = y + (this.baseH - 8) / 2;
      int valueW = this.auto ? tr.width(this.txtAuto) : tr.width(this.hex);
      int valueX = swX - 6 - valueW;
      if (this.auto) {
         Gfx.text(context, tr, this.txtAuto, valueX, ty, -3883290, false);
      } else {
         Gfx.text(context, tr, this.hex, valueX, ty, -3883290, false);
      }

      int textX = x + 12;
      int textMax = Math.max(20, valueX - 8 - textX);
      int labelColor = this.active ? -460036 : -7436112;
      if (tr.width(this.getMessage()) <= textMax) {
         Gfx.text(context, tr, this.getMessage(), textX, ty, labelColor, false);
      } else {
         Gfx.text(context, tr, tr.plainSubstrByWidth(this.getMessage().getString(), textMax), textX, ty, labelColor, false);
      }

      if (this.expanded) {
         this.renderPanel(context, tr, mouseX, mouseY);
      }
   }

   private void renderPanel(GuiGraphicsExtractor ctx, Font tr, int mouseX, int mouseY) {
      int x = this.getX();
      int py = this.panelY();
      Flat.outlined(ctx, x, py, this.width, panelH(), 4, 385875967, 822083583);
      int cx = this.cx();
      int cy = this.cy();
      int ro = 52;
      int ri = ro - 9;
      float s = Math.max(1.0F, (float)Minecraft.getInstance().getWindow().getGuiScale());
      float fcx = (cx + 0.5F) * s;
      float fcy = (cy + 0.5F) * s;
      float rO = ro * s;
      int x0 = (int)Math.floor(fcx - rO - 1.0F);
      int y0 = (int)Math.floor(fcy - rO - 1.0F);
      int size = (int)Math.ceil(2.0F * rO + 3.0F);
      float lcx = fcx - x0;
      float lcy = fcy - y0;
      float hue = this.hsv[0];
      boolean dirty = pixOwner != this || size != pixSize || hue != pixHue || s != pixScale || lcx != pixCx || lcy != pixCy;
      if (dirty) {
         if (pixels.length != size * size) {
            pixels = new int[size * size];
         }

         wheelPixels(pixels, size, lcx, lcy, s, hue);
         pixOwner = this;
         pixSize = size;
         pixHue = hue;
         pixScale = s;
         pixCx = lcx;
         pixCy = lcy;
      }

      ColorWheelTexture.draw(ctx, pixels, size, dirty, x0, y0, 1.0F / s);
      this.computeVertices();
      TextScale.push(ctx, 0.0F, 0.0F, 1.0F / s);
      float mr = (ro + ri) / 2.0F * s;
      float ha = hue * (float) (Math.PI * 2);
      drawMarker(ctx, fcx + mr * (float)Math.cos(ha), fcy + mr * (float)Math.sin(ha), s);
      float ma = this.hsv[1] * this.hsv[2];
      float mb = this.hsv[2] - ma;
      float mc = 1.0F - this.hsv[2];
      drawMarker(ctx, (ma * this.hx + mb * this.wx + mc * this.bx) * s, (ma * this.hy + mb * this.wy + mc * this.by) * s, s);
      TextScale.pop(ctx);
      int rx = this.rightX();
      int ry = py + 6;
      int ax = rx + 34 + 6;
      Gfx.text(ctx, tr, this.txtNew, rx, ry, -3883290, false);
      Flat.outlined(ctx, rx, ry + 10, 34, 16, 3, 0xFF000000 | this.rgb, this.swatchBorder);
      Gfx.text(ctx, tr, this.txtAuto, ax, ry, -3883290, false);
      boolean autoHov = inside(mouseX, mouseY, ax, ry + 10, 34, 16);
      Flat.outlined(ctx, ax, ry + 10, 34, 16, 3, 0xFF000000 | this.autoColor, autoHov ? -460036 : (this.auto ? -7643914 : 822083583));
      int fieldW = 87;
      int labelW = tr.width(this.txtHex);
      Gfx.text(ctx, tr, this.txtHex, rx, ry + 31, -3883290, false);
      int vx = rx + labelW + 4;
      if (this.hexEditing) {
         Flat.outlined(ctx, vx - 2, ry + 29, fieldW - labelW - 2, 12, 3, -2147023854, -7643914);
         Gfx.text(ctx, tr, "#", vx, ry + 31, -3883290, false);
         int bw = tr.width(this.hexBuffer);
         Gfx.text(ctx, tr, this.hexBuffer, vx + 6, ry + 31, -460036, false);
         if (System.currentTimeMillis() / 500L % 2L == 0L) {
            Gfx.fill(ctx, vx + 7 + bw, ry + 30, vx + 8 + bw, ry + 40, -460036);
         }
      } else {
         boolean hexHov = inside(mouseX, mouseY, rx, ry + 29, fieldW, 12);
         Gfx.text(ctx, tr, this.hex, vx, ry + 31, hexHov ? -7643914 : -460036, false);
      }

      int gy = ry + 44;

      for (int i = 0; i < PRESETS.length; i++) {
         int sx = rx + i % 6 * 15;
         int sy = gy + i / 6 * 15;
         int pc = PRESETS[i];
         boolean cur = !this.auto && pc == this.rgb;
         boolean sh = inside(mouseX, mouseY, sx, sy, 12, 12);
         Flat.outlined(ctx, sx, sy, 12, 12, 3, 0xFF000000 | pc, cur ? -1 : (sh ? -1862270977 : 822083583));
      }
   }

   private static void drawMarker(GuiGraphicsExtractor ctx, float fx, float fy, float s) {
      ring(ctx, fx, fy, 2.2F * s, 4.3F * s, -939524096);
      ring(ctx, fx, fy, 2.8F * s, 3.7F * s, -1);
   }

   private static void ring(GuiGraphicsExtractor ctx, float fx, float fy, float rIn, float rOut, int color) {
      int x0 = (int)Math.floor(fx - rOut - 1.0F);
      int x1 = (int)Math.ceil(fx + rOut + 1.0F);
      int y0 = (int)Math.floor(fy - rOut - 1.0F);
      int y1 = (int)Math.ceil(fy + rOut + 1.0F);

      for (int qy = y0; qy < y1; qy++) {
         float dy = qy + 0.5F - fy;

         for (int qx = x0; qx < x1; qx++) {
            float dx = qx + 0.5F - fx;
            float d = (float)Math.sqrt(dx * dx + dy * dy);
            float cov = Math.min(rOut - d + 0.5F, d - rIn + 0.5F);
            if (cov > 0.0F) {
               Gfx.fill(ctx, qx, qy, qx + 1, qy + 1, withCoverage(color, cov));
            }
         }
      }
   }

   static void wheelPixels(int[] out, int size, float lcx, float lcy, float s, float hue) {
      float rO = 52.0F * s;
      float rI = 43.0F * s;
      float rt = 40.0F * s;
      float a = hue * (float) (Math.PI * 2);
      float pHx = lcx + rt * (float)Math.cos(a);
      float pHy = lcy + rt * (float)Math.sin(a);
      float pWx = lcx + rt * (float)Math.cos(a + (float) (Math.PI * 2.0 / 3.0));
      float pWy = lcy + rt * (float)Math.sin(a + (float) (Math.PI * 2.0 / 3.0));
      float pBx = lcx + rt * (float)Math.cos(a + (float) (Math.PI * 4.0 / 3.0));
      float pBy = lcy + rt * (float)Math.sin(a + (float) (Math.PI * 4.0 / 3.0));
      float den = (pWy - pBy) * (pHx - pBx) + (pBx - pWx) * (pHy - pBy);
      float alt = 1.5F * rt;
      int hc = hsvToRgb(hue, 1.0F, 1.0F);
      int hr = hc >> 16 & 0xFF;
      int hg = hc >> 8 & 0xFF;
      int hb = hc & 0xFF;

      for (int qy = 0; qy < size; qy++) {
         float fy = qy + 0.5F;
         float dy = fy - lcy;

         for (int qx = 0; qx < size; qx++) {
            float fx = qx + 0.5F;
            float dx = fx - lcx;
            float d = (float)Math.sqrt(dx * dx + dy * dy);
            int argb = 0;
            float ringCov = Math.min(rO - d + 0.5F, d - rI + 0.5F);
            if (ringCov > 0.0F) {
               float h = (float)Math.atan2(dy, dx) / (float) (Math.PI * 2);
               if (h < 0.0F) {
                  h++;
               }

               argb = withCoverage(0xFF000000 | hsvToRgb(h, 1.0F, 1.0F), ringCov);
            } else if (Math.abs(den) > 0.001F && d < rI) {
               float l1 = ((pWy - pBy) * (fx - pBx) + (pBx - pWx) * (fy - pBy)) / den;
               float l2 = ((pBy - pHy) * (fx - pBx) + (pHx - pBx) * (fy - pBy)) / den;
               float l3 = 1.0F - l1 - l2;
               float cov = Math.min(l1, Math.min(l2, l3)) * alt + 0.5F;
               if (cov > 0.0F) {
                  l1 = Math.max(0.0F, l1);
                  l2 = Math.max(0.0F, l2);
                  int r = Math.min(255, (int)(l1 * hr + l2 * 255.0F));
                  int g = Math.min(255, (int)(l1 * hg + l2 * 255.0F));
                  int b = Math.min(255, (int)(l1 * hb + l2 * 255.0F));
                  argb = withCoverage(0xFF000000 | r << 16 | g << 8 | b, cov);
               }
            }

            out[qy * size + qx] = argb;
         }
      }
   }

   static int withCoverage(int argb, float cov) {
      if (cov >= 1.0F) {
         return argb;
      } else {
         int a = (int)((argb >>> 24) * cov);
         return a << 24 | argb & 16777215;
      }
   }

   static float clamp01(float v) {
      return v < 0.0F ? 0.0F : (v > 1.0F ? 1.0F : v);
   }

   static int hsvToRgb(float h, float s, float v) {
      float hh = (h % 1.0F + 1.0F) % 1.0F * 6.0F;
      int i = (int)hh;
      float f = hh - i;
      float p = v * (1.0F - s);
      float q = v * (1.0F - s * f);
      float u = v * (1.0F - s * (1.0F - f));
      float r;
      float g;
      float b;
      switch (i) {
         case 0:
            r = v;
            g = u;
            b = p;
            break;
         case 1:
            r = q;
            g = v;
            b = p;
            break;
         case 2:
            r = p;
            g = v;
            b = u;
            break;
         case 3:
            r = p;
            g = q;
            b = v;
            break;
         case 4:
            r = u;
            g = p;
            b = v;
            break;
         default:
            r = v;
            g = p;
            b = q;
      }

      return Math.round(r * 255.0F) << 16 | Math.round(g * 255.0F) << 8 | Math.round(b * 255.0F);
   }

   static void rgbToHsv(int c, float[] out) {
      float r = (c >> 16 & 0xFF) / 255.0F;
      float g = (c >> 8 & 0xFF) / 255.0F;
      float b = (c & 0xFF) / 255.0F;
      float max = Math.max(r, Math.max(g, b));
      float min = Math.min(r, Math.min(g, b));
      float d = max - min;
      if (d > 0.0F) {
         float h;
         if (max == r) {
            h = (g - b) / d % 6.0F;
         } else if (max == g) {
            h = (b - r) / d + 2.0F;
         } else {
            h = (r - g) / d + 4.0F;
         }

         h /= 6.0F;
         out[0] = h < 0.0F ? h + 1.0F : h;
      }

      out[1] = max == 0.0F ? 0.0F : d / max;
      out[2] = max;
   }

   static int parseHex(String s) {
      if (s == null) {
         return -1;
      } else {
         String t = s.trim();
         if (t.startsWith("#")) {
            t = t.substring(1);
         }

         if (t.length() != 6) {
            return -1;
         } else {
            int v = 0;

            for (int i = 0; i < 6; i++) {
               int d = Character.digit(t.charAt(i), 16);
               if (d < 0) {
                  return -1;
               }

               v = v << 4 | d;
            }

            return v;
         }
      }
   }

   static String formatHex(int rgb) {
      return String.format(Locale.ROOT, "#%06X", rgb & 16777215);
   }
}
