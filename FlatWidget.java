package pl.antke.anarchiaping.compat;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public abstract class FlatWidget extends AbstractWidget {
   protected FlatWidget(int x, int y, int width, int height, Component message) {
      super(x, y, width, height, message);
   }

   protected abstract void clicked(double var1, double var3);

   protected void dragged(double mouseX) {
   }

   protected boolean keyed(int key) {
      return false;
   }

   @Override
   public void onClick(MouseButtonEvent event, boolean doubleClick) {
      this.clicked(event.x(), event.y());
   }

   @Override
   protected void onDrag(MouseButtonEvent event, double deltaX, double deltaY) {
      this.dragged(event.x());
   }

   @Override
   public boolean keyPressed(KeyEvent event) {
      return this.active && this.visible && this.keyed(event.key());
   }

   @Override
   protected void updateWidgetNarration(NarrationElementOutput builder) {
      this.defaultButtonNarrationText(builder);
   }
}
