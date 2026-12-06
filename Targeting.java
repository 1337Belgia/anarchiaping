package pl.antke.anarchiaping.core;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult.Type;

public final class Targeting {
   public static final double MAX_DISTANCE = 256.0;

   private Targeting() {
   }

   public static Targeting.Target find(Minecraft mc) {
      Entity camera = mc.getCameraEntity();
      if (camera == null) {
         return null;
      } else {
         HitResult block = camera.pick(256.0, 1.0F, false);
         Vec3 start = camera.getEyePosition(1.0F);
         Vec3 end = block.getType() == Type.MISS ? start.add(camera.getViewVector(1.0F).scale(256.0)) : block.getLocation();
         AABB area = camera.getBoundingBox().expandTowards(end.subtract(start)).inflate(1.0);
         EntityHitResult hit = ProjectileUtil.getEntityHitResult(camera, start, end, area, e -> !e.isSpectator() && e.isPickable(), start.distanceToSqr(end));
         if (hit != null) {
            Entity e = hit.getEntity();
            return new Targeting.Target(e.getX(), e.getY() + e.getBbHeight(), e.getZ(), e.getId());
         } else if (block.getType() == Type.MISS) {
            return null;
         } else {
            Vec3 p = block.getLocation();
            return new Targeting.Target(p.x, p.y, p.z, -1);
         }
      }
   }

   public record Target(double x, double y, double z, int entity) {
   }
}
