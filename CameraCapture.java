package pl.antke.anarchiaping.compat;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import pl.antke.anarchiaping.hud.Projection;

public final class CameraCapture {
   private CameraCapture() {
   }

   public static void register() {
      LevelRenderEvents.END_MAIN.register(ctx -> {
         Minecraft mc = Minecraft.getInstance();
         Camera cam = mc.gameRenderer.getMainCamera();
         Vec3 pos = cam.position();
         float fov = (float)Math.toRadians(mc.options.fov().get().doubleValue());
         float aspect = (float)mc.getWindow().getWidth() / (float)Math.max(1, mc.getWindow().getHeight());
         Matrix4f projection = new Matrix4f().perspective(fov, aspect, 0.05F, 1024.0F);
         Matrix4f view = new Matrix4f().rotation(cam.rotation().conjugate(new Quaternionf()));
         Projection.update(projection, view, pos.x, pos.y, pos.z, mc.getDeltaTracker().getGameTimeDeltaPartialTick(true));
      });
   }
}
