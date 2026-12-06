package pl.antke.anarchiaping.core;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import pl.antke.anarchiaping.proto.Protocol;

public final class Invite {
   public static final String PREFIX = "ap1:";
   static final int MAX_INPUT = 512;
   public static final int RANDOM_LENGTH = 12;
   static final String ALPHABET = "abcdefghjkmnpqrstuvwxyz23456789";
   private static final SecureRandom RANDOM = new SecureRandom();

   private Invite() {
   }

   public static String encode(String channel, String password) {
      return "ap1:" + channel + ":" + Base64.getUrlEncoder().withoutPadding().encodeToString(password.getBytes(StandardCharsets.UTF_8));
   }

   public static Invite.Code parse(String text) {
      if (text != null && text.length() <= 512) {
         int start = text.indexOf("ap1:");
         if (start < 0) {
            return null;
         } else {
            int end = start + "ap1:".length();

            while (end < text.length() && !Character.isWhitespace(text.charAt(end))) {
               end++;
            }

            String body = text.substring(start + "ap1:".length(), end);
            int sep = body.indexOf(58);
            if (sep <= 0) {
               return null;
            } else {
               String channel = body.substring(0, sep);
               if (!channel.equals(Protocol.cleanChannel(channel))) {
                  return null;
               } else {
                  String password;
                  try {
                     password = new String(Base64.getUrlDecoder().decode(body.substring(sep + 1)), StandardCharsets.UTF_8);
                  } catch (IllegalArgumentException var8) {
                     return null;
                  }

                  if (!password.isEmpty() && password.length() <= 64 && password.equals(password.trim())) {
                     for (int i = 0; i < password.length(); i++) {
                        if (Character.isISOControl(password.charAt(i))) {
                           return null;
                        }
                     }

                     return new Invite.Code(channel, password);
                  } else {
                     return null;
                  }
               }
            }
         }
      } else {
         return null;
      }
   }

   public static String randomPassword() {
      StringBuilder b = new StringBuilder(12);

      for (int i = 0; i < 12; i++) {
         b.append("abcdefghjkmnpqrstuvwxyz23456789".charAt(RANDOM.nextInt("abcdefghjkmnpqrstuvwxyz23456789".length())));
      }

      return b.toString();
   }

   public record Code(String channel, String password) {
      @Override
      public String toString() {
         return "Code[channel=" + this.channel + "]";
      }
   }
}
