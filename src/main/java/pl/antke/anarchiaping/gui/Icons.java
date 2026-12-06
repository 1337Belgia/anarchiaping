package pl.antke.anarchiaping.gui;

import net.minecraft.client.gui.DrawContext;

public final class Icons {
   private Icons() {
   }

   public static void draw(DrawContext ctx, Icons.Kind kind, int x, int y, int color) {
      switch (kind) {
         case TEAMS:
            ctx.fill(x + 1, y + 1, x + 3, y + 3, color);
            ctx.fill(x + 1, y + 4, x + 3, y + 5, color);
            ctx.fill(x, y + 5, x + 4, y + 8, color);
            ctx.fill(x + 5, y, x + 7, y + 2, color);
            ctx.fill(x + 5, y + 3, x + 7, y + 4, color);
            ctx.fill(x + 5, y + 4, x + 8, y + 7, color);
            break;
         case MARKERS:
            ctx.fill(x + 3, y, x + 5, y + 1, color);
            ctx.fill(x + 2, y + 1, x + 6, y + 2, color);
            ctx.fill(x + 1, y + 2, x + 7, y + 3, color);
            ctx.fill(x, y + 3, x + 8, y + 5, color);
            ctx.fill(x + 1, y + 5, x + 7, y + 6, color);
            ctx.fill(x + 2, y + 6, x + 6, y + 7, color);
            ctx.fill(x + 3, y + 7, x + 5, y + 8, color);
            break;
         case VISIBILITY:
            ctx.fill(x + 2, y + 1, x + 6, y + 2, color);
            ctx.fill(x, y + 2, x + 2, y + 3, color);
            ctx.fill(x + 6, y + 2, x + 8, y + 3, color);
            ctx.fill(x, y + 5, x + 2, y + 6, color);
            ctx.fill(x + 6, y + 5, x + 8, y + 6, color);
            ctx.fill(x + 2, y + 6, x + 6, y + 7, color);
            ctx.fill(x, y + 3, x + 1, y + 5, color);
            ctx.fill(x + 7, y + 3, x + 8, y + 5, color);
            ctx.fill(x + 3, y + 3, x + 5, y + 5, color);
            break;
         case NOTIFICATIONS:
            ctx.fill(x + 3, y, x + 5, y + 1, color);
            ctx.fill(x + 2, y + 1, x + 6, y + 2, color);
            ctx.fill(x + 1, y + 2, x + 7, y + 5, color);
            ctx.fill(x, y + 5, x + 8, y + 6, color);
            ctx.fill(x + 3, y + 7, x + 5, y + 8, color);
            break;
         case KEYS:
            ctx.fill(x + 1, y + 1, x + 7, y + 2, color);
            ctx.fill(x + 1, y + 7, x + 7, y + 8, color);
            ctx.fill(x, y + 2, x + 1, y + 7, color);
            ctx.fill(x + 7, y + 2, x + 8, y + 7, color);
            ctx.fill(x + 2, y + 5, x + 6, y + 6, color);
            break;
         case PLUS:
            ctx.fill(x, y + 3, x + 8, y + 5, color);
            ctx.fill(x + 3, y, x + 5, y + 8, color);
            break;
         case LEAVE:
            ctx.fill(x, y, x + 1, y + 8, color);
            ctx.fill(x, y, x + 3, y + 1, color);
            ctx.fill(x, y + 7, x + 3, y + 8, color);
            ctx.fill(x + 3, y + 3, x + 8, y + 5, color);
            ctx.fill(x + 5, y + 1, x + 6, y + 7, color);
            ctx.fill(x + 6, y + 2, x + 7, y + 6, color);
      }
   }

   public static enum Kind {
      TEAMS,
      MARKERS,
      VISIBILITY,
      NOTIFICATIONS,
      KEYS,
      PLUS,
      LEAVE;
   }
}
