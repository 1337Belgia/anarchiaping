package pl.antke.anarchiaping.proto;

import java.util.Locale;

public enum ErrorCode {
   BAD_MESSAGE,
   VERSION,
   BAD_PASSWORD,
   NICK_TAKEN,
   CHANNEL_FULL,
   TOO_MANY_CONNECTIONS,
   RATE_LIMIT,
   NOT_JOINED,
   TOO_MANY_CHANNELS,
   NOT_ALLOWED,
   KICKED,
   CHANNEL_DELETED,
   STORE_FULL,
   PING_LIMIT;

   private final String wire = this.name().toLowerCase(Locale.ROOT);

   public String wire() {
      return this.wire;
   }

   public static ErrorCode fromWire(String name) {
      for (ErrorCode c : values()) {
         if (c.wire.equals(name)) {
            return c;
         }
      }

      return null;
   }
}
