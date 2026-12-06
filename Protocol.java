package pl.antke.anarchiaping.proto;

import java.text.Normalizer;
import java.text.Normalizer.Form;
import java.util.Locale;

public final class Protocol {
   public static final int VERSION = 3;
   public static final int MAX_COLOR = 16777215;
   public static final int MAX_MESSAGE_CHARS = 4096;
   public static final int MAX_CHANNEL_LENGTH = 32;
   public static final int MAX_PASSWORD_LENGTH = 64;
   public static final int MAX_NICK_LENGTH = 16;
   public static final int MAX_DIMENSION_LENGTH = 64;
   public static final int MAX_LOBBY_LENGTH = 16;
   public static final int MAX_ERROR_TEXT_LENGTH = 200;
   public static final int MAX_ROSTER_SIZE = 32;
   public static final int MAX_CHANNELS = 4;
   public static final int MAX_TOKEN_LENGTH = 64;
   public static final int MAX_LOG_ENTRIES = 32;
   public static final int MIN_MEMBERS = 2;
   public static final long MAX_TIME_MS = 10000000000000L;
   public static final double MAX_HORIZONTAL = 3.0E7;
   public static final double MAX_VERTICAL = 4096.0;

   public static String cleanChannel(String raw) {
      String s = Normalizer.normalize(raw.trim().toLowerCase(Locale.ROOT).replace('ł', 'l'), Form.NFD);
      StringBuilder b = new StringBuilder();

      for (int i = 0; i < s.length() && b.length() < 32; i++) {
         char c = s.charAt(i) == ' ' ? 45 : s.charAt(i);
         if (c >= 'a' && c <= 'z' || c >= '0' && c <= '9' || c == '_' || c == '-') {
            b.append(c);
         }
      }

      return b.toString();
   }

   private Protocol() {
   }
}
