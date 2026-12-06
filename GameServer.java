package pl.antke.anarchiaping.core;

import java.util.Locale;

public final class GameServer {
   private static final String ANARCHIA = "anarchia.gg";

   private GameServer() {
   }

   public static boolean isAnarchia(String address) {
      if (address == null) {
         return false;
      } else {
         String host = address.trim().toLowerCase(Locale.ROOT);
         int colon = host.lastIndexOf(58);
         if (colon >= 0) {
            host = host.substring(0, colon);
         }

         if (host.endsWith(".")) {
            host = host.substring(0, host.length() - 1);
         }

         return host.equals("anarchia.gg") || host.endsWith(".anarchia.gg");
      }
   }
}
