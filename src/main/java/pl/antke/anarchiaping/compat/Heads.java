package pl.antke.anarchiaping.compat;

import com.mojang.authlib.GameProfile;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.util.SkinTextures;

public final class Heads {
   private static final int MAX = 64;
   private static final Map<String, CompletableFuture<Optional<GameProfile>>> PROFILES = new HashMap<>();
   private static final Map<String, Supplier<SkinTextures>> SKINS = new HashMap<>();

   private Heads() {
   }

   public static boolean draw(DrawContext ctx, String nick, int x, int y, int size) {
      try {
         Supplier<SkinTextures> skin = SKINS.get(nick);
         if (skin == null) {
            if (PROFILES.size() > 64) {
               PROFILES.clear();
               SKINS.clear();
            }

            CompletableFuture<Optional<GameProfile>> f = PROFILES.computeIfAbsent(nick, SkullBlockEntity::fetchProfileByName);
            if (!f.isDone() || f.isCompletedExceptionally()) {
               return false;
            }

            Optional<GameProfile> p = f.getNow(Optional.empty());
            if (p.isEmpty()) {
               return false;
            }

            skin = MinecraftClient.getInstance().getSkinProvider().getSkinTexturesSupplier(p.get());
            SKINS.put(nick, skin);
         }

         PlayerSkinDrawer.draw(ctx, skin.get(), x, y, size);
         return true;
      } catch (RuntimeException var8) {
         return false;
      }
   }
}
