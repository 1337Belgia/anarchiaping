package pl.antke.anarchiaping.compat;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public final class Keys {
   private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("anarchiaping", "main"));

   private Keys() {
   }

   public static KeyMapping create(String name, int key) {
      return new KeyMapping(name, InputConstants.Type.KEYSYM, key, CATEGORY);
   }
}
