package pl.antke.anarchiaping.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

public final class Sounds {
   private static final float PITCH = 1.4F;

   private Sounds() {
   }

   public static void ping(Minecraft mc, float volume) {
      mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_PLING.value(), 1.4F, volume));
   }
}
