package pl.antke.anarchiaping.core;

import java.util.Arrays;

public final class SendLimiter {
   public static final int LIMIT = 4;
   private static final long WINDOW_MS = 1000L;
   private final long[] times = new long[4];
   private int next;

   public SendLimiter() {
      Arrays.fill(this.times, -4611686018427387904L);
   }

   public boolean tryAcquire(long now) {
      if (now - this.times[this.next] < 1000L) {
         return false;
      } else {
         this.times[this.next] = now;
         this.next = (this.next + 1) % 4;
         return true;
      }
   }
}
