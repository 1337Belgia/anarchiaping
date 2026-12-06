package pl.antke.anarchiaping.net;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import pl.antke.anarchiaping.core.Versions;

public final class UpdateCheck {
   public static final URI URL = URI.create("http://77.216.208.16:8080/version.txt");
   private static final int MAX_BYTES = 64;
   private static volatile String newer;

   private UpdateCheck() {
   }

   public static String newer() {
      return newer;
   }

   public static void start(String current) {
      HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5L)).followRedirects(Redirect.NEVER).build();
      HttpRequest request = HttpRequest.newBuilder(URL).timeout(Duration.ofSeconds(10L)).GET().build();
      client.sendAsync(request, BodyHandlers.ofInputStream()).thenAccept(r -> {
         try (InputStream in = r.body()) {
            if (r.statusCode() == 200) {
               String text = new String(in.readNBytes(64), StandardCharsets.US_ASCII).trim();
               if (Versions.isNewer(text, current)) {
                  newer = text;
               }
            }
         } catch (IOException var7) {
         }
      }).exceptionally(e -> null);
   }
}
