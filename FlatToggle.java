package pl.antke.anarchiaping.gui;

import pl.antke.anarchiaping.compat.Gfx;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import pl.antke.anarchiaping.compat.FlatWidget;

public final class FlatToggle extends FlatWidget {
   private static final int PAD = 12;
   private boolean on;
   private long changedAt;
   private final Consumer<Boolean> onChange;

   public FlatToggle(int x, int y, int width, int height, Component label, boolean on, Consumer<Boolean> onChange) {
      super(x, y, width, height, label);
      this.on = on;
      this.onChange = onChange;
   }

   @Override
   protected void clicked(double mouseX, double mouseY) {
      this.on = !this.on;
      this.changedAt = System.currentTimeMillis();
      this.onChange.accept(this.on);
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

   private float progress() {
      float t = this.changedAt == 0L ? 1.0F : Math.min(1.0F, (float)(System.currentTimeMillis() - this.changedAt) / 150.0F);
      float eased = 1.0F - (1.0F - t) * (1.0F - t);
      return this.on ? eased : 1.0F - eased;
   }

   @Override
   protected void extractWidgetRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
      Font tr = Minecraft.getInstance().font;
      int x = this.getX();
      int y = this.getY();
      Flat.box(context, x, y, this.width, this.height, this.active && this.isHovered(), this.isFocused());
      Gfx.text(context, tr, this.getMessage(), x + 12, y + (this.height - 8) / 2, this.active ? -460036 : -7436112, false);
      float p = this.progress();
      int tw = 32;
      int th = 16;
      int tx = x + this.width - 12 - tw;
      int ty = y + (this.height - th) / 2;
      int onColor = this.active ? -7643914 : -7436112;
      Flat.pill(context, tx, ty, tw, th, Flat.mix(956301311, onColor, p));
      int knob = th - 4;
      int kx = tx + 2 + Math.round((tw - 4 - knob) * p);
      Flat.round(context, kx, ty + 2, knob, knob, knob / 2, this.active ? -460036 : -3883290);
   }
}
