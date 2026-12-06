package pl.antke.anarchiaping.core;

import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult.Type;

public final class Targeting {
   public static final double MAX_DISTANCE = 256.0;

   private Targeting() {
   }

   public static Targeting.Target find(MinecraftClient mc) {
      Entity camera = mc.getCameraEntity();
      if (camera == null) {
         return null;
      } else {
         HitResult block = camera.raycast(256.0, 1.0F, false);
         Vec3d start = camera.getCameraPosVec(1.0F);
         Vec3d end = block.getType() == Type.field_1333 ? start.add(camera.getRotationVec(1.0F).multiply(256.0)) : block.getPos();
         Box area = camera.getBoundingBox().stretch(end.subtract(start)).expand(1.0);
         EntityHitResult hit = ProjectileUtil.raycast(camera, start, end, area, e -> !e.isSpectator() && e.canHit(), start.squaredDistanceTo(end));
         if (hit != null) {
            Entity e = hit.getEntity();
            return new Targeting.Target(e.getX(), e.getY() + e.getHeight(), e.getZ(), e.getId());
         } else if (block.getType() == Type.field_1333) {
            return null;
         } else {
            Vec3d p = block.getPos();
            return new Targeting.Target(p.x, p.y, p.z, -1);
         }
      }
   }

   public record Target(double x, double y, double z, int entity) {
   }
}
