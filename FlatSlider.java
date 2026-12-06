package pl.antke.anarchiaping.gui;

import pl.antke.anarchiaping.compat.Gfx;
import java.util.function.DoubleConsumer;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import pl.antke.anarchiaping.compat.FlatWidget;

public final class FlatSlider extends FlatWidget {
   private static final double STEP = 0.05;
   private static final int PAD = 12;
   private static final int BADGE_W = 48;
   private static final int BADGE_H = 12;
   private double value;
   private final DoubleConsumer onChange;
   private final Supplier<Component> valueText;
   private Component shownValue;

   public FlatSlider(int x, int y, int width, int height, Component name, double value, DoubleConsumer onChange, Supplier<Component> valueText) {
      super(x, y, width, height, name);
      this.value = value;
      this.onChange = onChange;
      this.valueText = valueText;
      this.shownValue = valueText.get();
   }

   private int trackW() {
      return Math.min(110, (this.width - 24) / 2 - 48 - 8);
   }

   private int trackX() {
      return this.getX() + this.width - 12 - 48 - 8 - this.trackW();
   }

   @Override
   protected void clicked(double mouseX, double mouseY) {
      this.set(mouseX);
   }

   @Override
   protected void dragged(double mouseX) {
      this.set(mouseX);
   }

   @Override
   protected boolean keyed(int key) {
      if (key != 263 && key != 262) {
         return false;
      } else {
         this.apply(this.value + (key == 262 ? 0.05 : -0.05));
         return true;
      }
   }

   private void set(double mouseX) {
      this.apply((mouseX - this.trackX()) / this.trackW());
   }

   private void apply(double raw) {
      double v = Math.clamp(raw, 0.0, 1.0);
      if (v != this.value) {
         this.value = v;
         this.onChange.accept(v);
         this.shownValue = this.valueText.get();
      }
   }

   @Override
   protected void extractWidgetRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
      Font tr = Minecraft.getInstance().font;
      int x = this.getX();
      int y = this.getY();
      boolean hot = this.active && this.isHovered();
      Flat.box(context, x, y, this.width, this.height, hot, this.isFocused());
      Gfx.text(context, tr, this.getMessage(), x + 12, y + (this.height - 8) / 2, this.active ? -460036 : -7436112, false);
      int tw = this.trackW();
      int tx = this.trackX();
      int ty = y + (this.height - 4) / 2;
      int accent = this.active ? -7643914 : -7436112;
      Flat.pill(context, tx, ty, tw, 4, 956301311);
      int fill = (int)Math.round(this.value * tw);
      if (fill > 0) {
         Flat.pill(context, tx, ty, Math.max(4, fill), 4, accent);
      }

      int knob = 10;
      int kx = Math.clamp((long)(tx + fill - knob / 2), tx - knob / 2, tx + tw - knob / 2);
      int ky = y + (this.height - knob) / 2;
      Flat.round(context, kx, ky, knob, knob, knob / 2, accent);
      Flat.round(context, kx + 3, ky + 3, knob - 6, knob - 6, (knob - 6) / 2, hot ? -1 : -460036);
      int bx = x + this.width - 12 - 48;
      int by = y + (this.height - 12) / 2;
      Flat.outlined(context, bx, by, 48, 12, 3, -2147023854, 956301311);
      String v = tr.plainSubstrByWidth(this.shownValue.getString(), 44);
      Gfx.text(context, tr, v, bx + (48 - tr.width(v)) / 2, by + 2, this.active ? -460036 : -7436112, false);
   }
}
