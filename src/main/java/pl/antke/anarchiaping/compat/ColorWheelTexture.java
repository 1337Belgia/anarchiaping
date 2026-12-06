package pl.antke.anarchiaping.compat;

import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;

public final class ColorWheelTexture {
   private static final Identifier ID = Identifier.of("anarchiaping", "color_wheel");
   private static NativeImageBackedTexture tex;
   private static int texSize = -1;

   private ColorWheelTexture() {
   }

   public static boolean draw(DrawContext ctx, int[] argb, int size, boolean dirty, int px, int py, float invScale) {
      try {
         boolean fresh = tex == null || size != texSize;
         if (fresh) {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (tex != null) {
               mc.getTextureManager().destroyTexture(ID);
               tex = null;
            }

            NativeImageBackedTexture t = new NativeImageBackedTexture(new NativeImage(size, size, true));
            mc.getTextureManager().registerTexture(ID, t);
            tex = t;
            texSize = size;
         }

         if (fresh || dirty) {
            NativeImage img = tex.getImage();
            if (img == null) {
               return false;
            }

            for (int y = 0; y < size; y++) {
               for (int x = 0; x < size; x++) {
                  img.setColorArgb(x, y, argb[y * size + x]);
               }
            }

            tex.upload();
         }

         TextScale.push(ctx, 0.0F, 0.0F, invScale);

         try {
            ctx.drawTexture(RenderLayer::getGuiTextured, ID, px, py, 0.0F, 0.0F, size, size, size, size);
         } finally {
            TextScale.pop(ctx);
         }

         return true;
      } catch (Throwable var15) {
         texSize = -1;
         return false;
      }
   }

   public abstract static class Base extends ClickableWidget {
      protected Base(int x, int y, int width, int height, Text message) {
         super(x, y, width, height, message);
      }

      protected abstract boolean pressed(double var1, double var3, int var5);

      protected void dragged(double mouseX, double mouseY) {
      }

      protected void released() {
      }

      protected boolean keyed(int key) {
         return false;
      }

      protected boolean typed(int codepoint) {
         return false;
      }

      public boolean mouseClicked(double mouseX, double mouseY, int button) {
         return this.active && this.visible && (button == 0 || button == 1) && this.isMouseOver(mouseX, mouseY)
            ? this.pressed(mouseX, mouseY, button)
            : false;
      }

      protected void onDrag(double mouseX, double mouseY, double deltaX, double deltaY) {
         this.dragged(mouseX, mouseY);
      }

      public void onRelease(double mouseX, double mouseY) {
         this.released();
      }

      public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
         return this.active && this.visible && this.keyed(keyCode);
      }

      public boolean charTyped(char chr, int modifiers) {
         return this.active && this.visible && this.typed(chr);
      }

      protected void appendClickableNarrations(NarrationMessageBuilder builder) {
         this.appendDefaultNarrations(builder);
      }
   }
}
