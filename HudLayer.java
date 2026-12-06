package pl.antke.anarchiaping.compat;

import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class HudLayer {
   private HudLayer() {
   }

   public static void register(Identifier id, Consumer<GuiGraphicsExtractor> draw) {
      HudElementRegistry.attachElementAfter(VanillaHudElements.SUBTITLES, id, (ctx, tick) -> draw.accept(ctx));
   }
}
