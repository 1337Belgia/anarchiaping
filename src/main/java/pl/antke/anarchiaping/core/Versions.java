package pl.antke.anarchiaping.core;

import java.util.Arrays;

public final class Versions {
   static final int MAX_LENGTH = 32;
   private static final int MAX_DIGITS = 5;

   private Versions() {
   }

   public static int[] parse(String text) {
      if (text != null && text.length() <= 32) {
         String[] parts = text.trim().split("\\.", -1);
         if (parts.length != 3) {
            return null;
         } else {
            int[] out = new int[3];

            for (int i = 0; i < 3; i++) {
               String s = parts[i];
               if (s.isEmpty() || s.length() > 5) {
                  return null;
               }

               for (int k = 0; k < s.length(); k++) {
                  if (s.charAt(k) < '0' || s.charAt(k) > '9') {
                     return null;
                  }
               }

               out[i] = Integer.parseInt(s);
            }

            return out;
         }
      } else {
         return null;
      }
   }

   public static boolean isNewer(String candidate, String current) {
      int[] a = parse(candidate);
      int[] b = parse(current);
      return a != null && b != null && Arrays.compare(a, b) > 0;
   }
}
