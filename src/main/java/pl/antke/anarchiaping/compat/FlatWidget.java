package pl.antke.anarchiaping.compat;

import net.minecraft.text.Text;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;

public abstract class FlatWidget extends ClickableWidget {
   protected FlatWidget(int x, int y, int width, int height, Text message) {
      super(x, y, width, height, message);
   }

   protected abstract void clicked(double var1, double var3);

   protected void dragged(double mouseX) {
   }

   protected boolean keyed(int key) {
      return false;
   }

   public void onClick(double mouseX, double mouseY) {
      this.clicked(mouseX, mouseY);
   }

   protected void onDrag(double mouseX, double mouseY, double deltaX, double deltaY) {
      this.dragged(mouseX);
   }

   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      return this.active && this.visible && this.keyed(keyCode);
   }

   protected void appendClickableNarrations(NarrationMessageBuilder builder) {
      this.appendDefaultNarrations(builder);
   }
}
