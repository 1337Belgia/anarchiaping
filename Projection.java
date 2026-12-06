package pl.antke.anarchiaping.hud;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;

public final class Projection {
   private static final float MIN_W = 1.0E-4F;
   private static final Matrix4f VIEW_PROJ = new Matrix4f();
   private static final Vector4f TMP = new Vector4f();
   private static double camX;
   private static double camY;
   private static double camZ;
   private static boolean ready;
   public static float tickDelta;
   public static float ndcX;
   public static float ndcY;
   public static boolean inFront;

   private Projection() {
   }

   public static void update(Matrix4fc projection, Matrix4fc view, double x, double y, double z, float delta) {
      tickDelta = delta;
      VIEW_PROJ.set(projection).mul(view);
      camX = x;
      camY = y;
      camZ = z;
      ready = true;
   }

   public static boolean project(double x, double y, double z) {
      if (!ready) {
         return false;
      } else {
         TMP.set((float)(x - camX), (float)(y - camY), (float)(z - camZ), 1.0F);
         VIEW_PROJ.transform(TMP);
         inFront = TMP.w > 1.0E-4F;
         float w = Math.max(Math.abs(TMP.w), 1.0E-4F);
         ndcX = TMP.x / w;
         ndcY = TMP.y / w;
         return true;
      }
   }
}
