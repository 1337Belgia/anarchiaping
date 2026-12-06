package pl.antke.anarchiaping.compat;

import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

public final class PasswordMask {
   private PasswordMask() {
   }

   public static void apply(EditBox field, BooleanSupplier hidden) {
      field.addFormatter((visible, start) -> hidden.getAsBoolean() ? mask(visible) : Component.literal(visible).getVisualOrderText());
   }

   private static FormattedCharSequence mask(String visible) {
      return Component.literal("*".repeat(visible.length())).getVisualOrderText();
   }
}
