package pl.antke.anarchiaping.proto;

import java.util.Locale;

public enum PingType {
   HERE,
   DANGER,
   GOING,
   LOOT,
   GATHER,
   HELP;

   private final String wire = this.name().toLowerCase(Locale.ROOT);

   public String wire() {
      return this.wire;
   }

   public static PingType fromWire(String name) {
      for (PingType t : values()) {
         if (t.wire.equals(name)) {
            return t;
         }
      }

      return null;
   }
}
