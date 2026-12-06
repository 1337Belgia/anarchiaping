package pl.antke.anarchiaping.proto;

import java.util.Locale;

public enum Role {
   OWNER,
   ADMIN,
   MEMBER;

   private final String wire = this.name().toLowerCase(Locale.ROOT);

   public String wire() {
      return this.wire;
   }

   public static Role fromWire(String name) {
      for (Role r : values()) {
         if (r.wire.equals(name)) {
            return r;
         }
      }

      return null;
   }
}
