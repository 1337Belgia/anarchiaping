package pl.antke.anarchiaping.compat;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.End;
import net.minecraft.util.math.Vec3d;
import pl.antke.anarchiaping.hud.Projection;

public final class CameraCapture {
   private CameraCapture() {
   }

   public static void register() {
      WorldRenderEvents.END.register((End)ctx -> {
         Vec3d pos = ctx.camera().getPos();
         Projection.update(ctx.projectionMatrix(), ctx.positionMatrix(), pos.x, pos.y, pos.z, ctx.tickCounter().getTickDelta(true));
      });
   }
}
