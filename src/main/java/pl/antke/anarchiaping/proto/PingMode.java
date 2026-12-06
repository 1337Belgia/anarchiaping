package pl.antke.anarchiaping.proto;

import java.util.Locale;

public enum PingMode {
   TIMED(3000, 60000, 5),
   LONG(300000, 300000, 2),
   FOLLOW(30000, 30000, 1);

   public static final int MAX_TOTAL = 5;
   public static final int DEFAULT_TIMED_MS = 30000;
   private final String wire = this.name().toLowerCase(Locale.ROOT);
   private final int minMs;
   private final int maxMs;
   private final int maxActive;

   private PingMode(int minMs, int maxMs, int maxActive) {
      this.minMs = minMs;
      this.maxMs = maxMs;
      this.maxActive = maxActive;
   }

   public String wire() {
      return this.wire;
   }

   public int minMs() {
      return this.minMs;
   }

   public int maxMs() {
      return this.maxMs;
   }

   public int maxActive() {
      return this.maxActive;
   }

   public boolean allows(long lifetimeMs) {
      return lifetimeMs >= this.minMs && lifetimeMs <= this.maxMs;
   }

   public int clamp(long lifetimeMs) {
      return (int)Math.max((long)this.minMs, Math.min((long)this.maxMs, lifetimeMs));
   }

   public static PingMode fromWire(String name) {
      for (PingMode m : values()) {
         if (m.wire.equals(name)) {
            return m;
         }
      }

      return null;
   }
}
