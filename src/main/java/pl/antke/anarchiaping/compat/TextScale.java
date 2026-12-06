package pl.antke.anarchiaping.compat;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;

public final class TextScale {
   private TextScale() {
   }

   public static void push(DrawContext ctx, float x, float y, float s) {
      MatrixStack m = ctx.getMatrices();
      m.push();
      m.translate(x, y, 0.0F);
      m.scale(s, s, 1.0F);
   }

   public static void pop(DrawContext ctx) {
      ctx.getMatrices().pop();
   }
}
