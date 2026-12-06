package pl.antke.anarchiaping.compat;

import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.rendering.v1.HudLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.IdentifiedLayer;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;

public final class HudLayer {
   private HudLayer() {
   }

   public static void register(Identifier id, Consumer<DrawContext> draw) {
      HudLayerRegistrationCallback.EVENT
         .register((HudLayerRegistrationCallback)layers -> layers.addLayer(IdentifiedLayer.of(id, (ctx, tick) -> draw.accept(ctx))));
   }
}
