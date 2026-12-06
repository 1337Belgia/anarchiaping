package pl.antke.anarchiaping.compat;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class ColorWheelTexture {
   private static final Identifier ID = Identifier.fromNamespaceAndPath("anarchiaping", "color_wheel");
   private static DynamicTexture tex;
   private static int texSize = -1;

   private ColorWheelTexture() {
   }

   public static boolean draw(GuiGraphicsExtractor ctx, int[] argb, int size, boolean dirty, int px, int py, float invScale) {
      try {
         boolean fresh = tex == null || size != texSize;
         if (fresh) {
            Minecraft mc = Minecraft.getInstance();
            if (tex != null) {
               mc.getTextureManager().release(ID);
               tex = null;
            }

            DynamicTexture t = new DynamicTexture(() -> "anarchiaping_color_wheel", new NativeImage(size, size, true));
            mc.getTextureManager().register(ID, t);
            tex = t;
            texSize = size;
         }

         if (fresh || dirty) {
            NativeImage img = tex.getPixels();
            if (img == null) {
               return false;
            }

            for (int y = 0; y < size; y++) {
               for (int x = 0; x < size; x++) {
                  img.setPixel(x, y, argb[y * size + x]);
               }
            }

            tex.upload();
         }

         TextScale.push(ctx, 0.0F, 0.0F, invScale);

         try {
            ctx.blit(RenderPipelines.GUI_TEXTURED, ID, px, py, 0.0F, 0.0F, size, size, size, size);
         } finally {
            TextScale.pop(ctx);
         }

         return true;
      } catch (Throwable var15) {
         texSize = -1;
         return false;
      }
   }

   public abstract static class Base extends AbstractWidget {
      protected Base(int x, int y, int width, int height, Component message) {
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

      @Override
      public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
         int button = event.button();
         return this.active && this.visible && (button == 0 || button == 1) && this.isMouseOver(event.x(), event.y())
            ? this.pressed(event.x(), event.y(), button)
            : false;
      }

      @Override
      protected void onDrag(MouseButtonEvent event, double deltaX, double deltaY) {
         this.dragged(event.x(), event.y());
      }

      @Override
      public void onRelease(MouseButtonEvent event) {
         this.released();
      }

      @Override
      public boolean keyPressed(KeyEvent event) {
         return this.active && this.visible && this.keyed(event.key());
      }

      @Override
      public boolean charTyped(CharacterEvent event) {
         return this.active && this.visible && this.typed(event.codepoint());
      }

      @Override
      protected void updateWidgetNarration(NarrationElementOutput builder) {
         this.defaultButtonNarrationText(builder);
      }
   }
}
