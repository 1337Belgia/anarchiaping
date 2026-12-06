package pl.antke.anarchiaping.compat;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class TextScale {
   private TextScale() {
   }

   public static void push(GuiGraphicsExtractor ctx, float x, float y, float s) {
      ctx.pose().pushMatrix();
      ctx.pose().translate(x, y);
      ctx.pose().scale(s, s);
   }

   public static void pop(GuiGraphicsExtractor ctx) {
      ctx.pose().popMatrix();
   }
}
