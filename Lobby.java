package pl.antke.anarchiaping.core;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Lobby {
   private static final Pattern FORMAT = Pattern.compile("§.");
   private static final Pattern LINE = Pattern.compile("(?iu)jeste[sś]\\s+na\\s+([a-z]{1,12})(\\d{1,3})\\b");
   private static final Pattern NUMBER = Pattern.compile("(\\d+)$");
   private static final Map<String, String> LABELS = new HashMap<>();

   private Lobby() {
   }

   public static String parse(String line) {
      if (line == null) {
         return null;
      } else {
         Matcher m = LINE.matcher(FORMAT.matcher(line).replaceAll(""));
         return m.find() ? (m.group(1) + m.group(2)).toUpperCase(Locale.ROOT) : null;
      }
   }

   public static String label(String lobby) {
      String s = LABELS.get(lobby);
      if (s == null) {
         if (LABELS.size() > 64) {
            LABELS.clear();
         }

         Matcher m = NUMBER.matcher(lobby);
         s = m.find() ? "CH " + Integer.parseInt(m.group(1)) : lobby;
         LABELS.put(lobby, s);
      }

      return s;
   }
}
