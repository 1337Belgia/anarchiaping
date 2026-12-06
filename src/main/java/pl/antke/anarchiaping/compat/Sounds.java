package pl.antke.anarchiaping.compat;

import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

public final class Sounds {
   private static final float PITCH = 1.4F;

   private Sounds() {
   }

   public static void ping(MinecraftClient mc, float volume) {
      mc.getSoundManager().play(PositionedSoundInstance.master((SoundEvent)SoundEvents.field_14793.comp_349(), 1.4F, volume));
   }
}
