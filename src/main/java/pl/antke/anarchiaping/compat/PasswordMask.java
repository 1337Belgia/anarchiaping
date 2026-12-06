package pl.antke.anarchiaping.compat;

import java.util.function.BooleanSupplier;
import net.minecraft.text.Text;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.OrderedText;

public final class PasswordMask {
   private PasswordMask() {
   }

   public static void apply(TextFieldWidget field, BooleanSupplier hidden) {
      field.setRenderTextProvider((visible, start) -> hidden.getAsBoolean() ? mask(visible) : Text.literal(visible).asOrderedText());
   }

   private static OrderedText mask(String visible) {
      return Text.literal("*".repeat(visible.length())).asOrderedText();
   }
}
