package pl.antke.anarchiaping.gui;

import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import pl.antke.anarchiaping.compat.FlatWidget;

public final class FlatHit extends FlatWidget {
   private final Runnable action;

   public FlatHit(int x, int y, int width, int height, Component narration, Runnable action) {
      super(x, y, width, height, narration);
      this.action = action;
   }

   @Override
   protected void clicked(double mouseX, double mouseY) {
      this.action.run();
   }

   @Override
   protected boolean keyed(int key) {
      if (key != 257 && key != 335 && key != 32) {
         return false;
      } else {
         this.clicked(0.0, 0.0);
         return true;
      }
   }

   public boolean hot() {
      return this.active && (this.isHovered() || this.isFocused());
   }

   @Override
   protected void extractWidgetRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
      if (this.isFocused()) {
         Flat.border(context, this.getX(), this.getY(), this.width, this.height, -7643914);
      }
   }
}
