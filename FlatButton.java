package pl.antke.anarchiaping.gui;

import pl.antke.anarchiaping.compat.Gfx;
import net.minecraft.network.chat.Component;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import pl.antke.anarchiaping.compat.FlatWidget;

public final class FlatButton extends FlatWidget {
   private final Runnable action;
   private final FlatButton.Style style;

   public FlatButton(int x, int y, int width, int height, Component message, FlatButton.Style style, Runnable action) {
      super(x, y, width, height, message);
      this.action = action;
      this.style = style;
   }

   public FlatButton(int x, int y, int width, int height, Component message, boolean primary, Runnable action) {
      this(x, y, width, height, message, primary ? FlatButton.Style.PRIMARY : FlatButton.Style.GHOST, action);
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
      boolean hot = this.active && this.isHovered();
      int stroke = 0;
      int bg;
      int fg;
      if (!this.active) {
         bg = 385875967;
         stroke = 822083583;
         fg = -7436112;
      } else {
         switch (this.style) {
            case PRIMARY:
               bg = hot ? Flat.mix(-7643914, -1, 0.15F) : -7643914;
               fg = -1;
               break;
            case SECONDARY:
               bg = hot ? 780885238 : 385875967;
               stroke = hot ? -1869914890 : 956301311;
               fg = -460036;
               break;
            case DANGER:
               bg = hot ? Flat.alpha(-770210, 64) : Flat.alpha(-770210, 31);
               fg = hot ? -460036 : -770210;
               break;
            case GHOST:
            default:
               bg = hot ? 780885238 : 0;
               fg = hot ? -460036 : -3883290;
               break;
            case ROW:
               bg = hot ? 780885238 : 0;
               fg = -460036;
         }
      }

      if (stroke != 0) {
         Flat.outlined(context, x, y, this.width, this.height, 4, bg, stroke);
      } else if (bg != 0) {
         Flat.round(context, x, y, this.width, this.height, 4, bg);
      }

      if (this.isFocused()) {
         Flat.border(context, x, y, this.width, this.height, -7643914);
      }

      Component m = this.getMessage();
      if (this.style == FlatButton.Style.ROW) {
         Gfx.text(context, tr, m, x + 12, y + (this.height - 8) / 2, fg, false);
      } else {
         Gfx.text(context, tr, m, x + (this.width - tr.width(m)) / 2, y + (this.height - 8) / 2 + 1, fg, false);
      }
   }

   public static enum Style {
      PRIMARY,
      SECONDARY,
      DANGER,
      GHOST,
      ROW;
   }
}
