package pl.antke.anarchiaping.compat;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Jedyne miejsce, ktore dotyka nazw metod rysowania. Reszta moda wola tylko te metody. */
public final class Gfx {
   private Gfx() {
   }

   public static void fill(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2, int color) {
      g.fill(x1, y1, x2, y2, color);
   }

   public static void gradient(GuiGraphicsExtractor g, int x1, int y1, int x2, int y2, int c1, int c2) {
      g.fillGradient(x1, y1, x2, y2, c1, c2);
   }

   public static void text(GuiGraphicsExtractor g, Font f, String s, int x, int y, int color, boolean shadow) {
      g.text(f, s, x, y, color, shadow);
   }

   public static void text(GuiGraphicsExtractor g, Font f, Component s, int x, int y, int color, boolean shadow) {
      g.text(f, s, x, y, color, shadow);
   }

   public static void text(GuiGraphicsExtractor g, Font f, FormattedCharSequence s, int x, int y, int color, boolean shadow) {
      g.text(f, s, x, y, color, shadow);
   }

   public static void shadowText(GuiGraphicsExtractor g, Font f, String s, int x, int y, int color) {
      g.text(f, s, x, y, color, true);
   }

   public static void shadowText(GuiGraphicsExtractor g, Font f, Component s, int x, int y, int color) {
      g.text(f, s, x, y, color, true);
   }
}
