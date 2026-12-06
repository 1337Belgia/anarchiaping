package pl.antke.anarchiaping.compat;

import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil.Type;

public final class Keys {
   private static final String CATEGORY = "key.categories.anarchiaping";

   private Keys() {
   }

   public static KeyBinding create(String name, int key) {
      return new KeyBinding(name, Type.field_1668, key, "key.categories.anarchiaping");
   }
}
