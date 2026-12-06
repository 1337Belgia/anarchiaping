package pl.antke.anarchiaping.gui;

import pl.antke.anarchiaping.compat.Gfx;
import net.minecraft.network.chat.Component;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import pl.antke.anarchiaping.compat.FlatWidget;

public final class FlatTab extends FlatWidget {
   private final Runnable action;
   private final boolean selected;
   private final Icons.Kind icon;
   private float hover;
   private long lastFrame;

   public FlatTab(int x, int y, int width, int height, Component message, Icons.Kind icon, boolean selected, Runnable action) {
      super(x, y, width, height, message);
      this.action = action;
      this.selected = selected;
      this.icon = icon;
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

   @Override
   protected void extractWidgetRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
      Font tr = Minecraft.getInstance().font;
      int x = this.getX();
      int y = this.getY();
      long now = System.currentTimeMillis();
      float step = this.lastFrame == 0L ? 1.0F : Math.min(1.0F, (float)(now - this.lastFrame) / 150.0F);
      this.lastFrame = now;
      boolean hot = this.isHovered() || this.isFocused();
      this.hover = hot ? Math.min(1.0F, this.hover + step) : Math.max(0.0F, this.hover - step);
      if (this.selected) {
         Flat.round(context, x, y, this.width, this.height, 6, 780885238);
      } else if (this.hover > 0.0F) {
         Flat.round(context, x, y, this.width, this.height, 6, Flat.alpha(385875967, Math.round(this.hover * 255.0F)));
      }

      int fg = this.selected ? -460036 : Flat.mix(-3883290, -460036, this.hover);
      int iy = y + (this.height - 8) / 2;
      Icons.draw(context, this.icon, x + 8, iy, fg);
      Gfx.text(context, tr, this.getMessage(), x + 24, iy, fg, false);
   }
}
