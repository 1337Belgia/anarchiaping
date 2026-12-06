package pl.antke.anarchiaping.compat;

import com.mojang.authlib.GameProfile;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.level.block.entity.SkullBlockEntity;

public final class Heads {
   private static final int MAX = 64;
   private static final Map<String, CompletableFuture<Optional<GameProfile>>> PROFILES = new HashMap<>();
   private static final Map<String, Supplier<PlayerSkin>> SKINS = new HashMap<>();

   private Heads() {
   }

   public static boolean draw(GuiGraphicsExtractor ctx, String nick, int x, int y, int size) {
      try {
         Supplier<PlayerSkin> skin = SKINS.get(nick);
         if (skin == null) {
            if (PROFILES.size() > 64) {
               PROFILES.clear();
               SKINS.clear();
            }

            CompletableFuture<Optional<GameProfile>> f = PROFILES.computeIfAbsent(nick, SkullBlockEntity::fetchGameProfile);
            if (!f.isDone() || f.isCompletedExceptionally()) {
               return false;
            }

            Optional<GameProfile> p = f.getNow(Optional.empty());
            if (p.isEmpty()) {
               return false;
            }

            skin = Minecraft.getInstance().getSkinManager().createLookup(p.get(), false);
            SKINS.put(nick, skin);
         }

         PlayerFaceRenderer.draw(ctx, skin.get(), x, y, size);
         return true;
      } catch (RuntimeException var8) {
         return false;
      }
   }
}
