package pl.antke.anarchiaping.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import pl.antke.anarchiaping.proto.PingMode;
import pl.antke.anarchiaping.proto.Protocol;

public final class Settings {
   public static final float MIN_SCALE = 0.6F;
   public static final float MAX_SCALE = 2.0F;
   public static final int MIN_LIFETIME_S = 3;
   public static final int MAX_LIFETIME_S = 60;
   public static final int MAX_RANGE = 2000;
   public static final int MAX_TEAMS = 4;
   private static final SecureRandom RANDOM = new SecureRandom();
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   public String channel = "";
   public String password = "";
   public List<Settings.Team> teams = new ArrayList<>();
   public String activeTeam = "";
   public float markerScale = 1.0F;
   public int timedSeconds = 30;
   public String defaultMode = "timed";
   public boolean fadeNearCrosshair = true;
   public int maxDistance = 0;
   public int playerColor = -1;
   public boolean showNick = true;
   public boolean showDistance = true;
   public boolean showLobby = true;
   public boolean showAge = true;
   public boolean teamSound = true;
   public float soundVolume = 0.8F;
   public boolean pingMessages = true;
   public int feedCorner = 0;
   public List<String> mutedPlayers = new ArrayList<>();

   public static Settings load(Path file) {
      Settings s = null;

      try {
         if (Files.exists(file)) {
            s = (Settings)GSON.fromJson(Files.readString(file), Settings.class);
         }
      } catch (JsonParseException | IOException var3) {
         s = null;
      }

      if (s == null) {
         s = new Settings();
      }

      s.clamp();
      return s;
   }

   public String toJson() {
      this.clamp();
      return GSON.toJson(this);
   }

   public static synchronized void write(Path file, String json) throws IOException {
      Files.createDirectories(file.toAbsolutePath().getParent());
      Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
      Files.writeString(tmp, json);
      Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
   }

   void clamp() {
      this.clampTeams();
      if (!Float.isFinite(this.markerScale)) {
         this.markerScale = 1.0F;
      }

      this.markerScale = Math.clamp(this.markerScale, 0.6F, 2.0F);
      this.timedSeconds = Math.clamp((long)this.timedSeconds, 3, 60);
      if (PingMode.fromWire(this.defaultMode) == null) {
         this.defaultMode = "timed";
      }

      this.maxDistance = Math.clamp((long)this.maxDistance, 0, 2000);
      if (this.playerColor < -1 || this.playerColor > 16777215) {
         this.playerColor = -1;
      }

      if (!Float.isFinite(this.soundVolume)) {
         this.soundVolume = 0.8F;
      }

      this.soundVolume = Math.clamp(this.soundVolume, 0.0F, 1.0F);
      if (this.mutedPlayers == null) {
         this.mutedPlayers = new ArrayList<>();
      }
   }

   public Settings.Team team(String name) {
      for (Settings.Team t : this.teams) {
         if (t.channel.equals(name)) {
            return t;
         }
      }

      return null;
   }

   public void fixActiveTeam() {
      String a = Protocol.cleanChannel(this.activeTeam == null ? "" : this.activeTeam);
      Settings.Team t = this.team(a);
      if (t != null && !t.muted) {
         this.activeTeam = a;
      } else {
         this.activeTeam = "";

         for (Settings.Team x : this.teams) {
            if (!x.muted) {
               this.activeTeam = x.channel;
               return;
            }
         }
      }
   }

   private void clampTeams() {
      List<Settings.Team> in = new ArrayList<>();
      String old = Protocol.cleanChannel(this.channel == null ? "" : this.channel);
      if (!old.isEmpty()) {
         in.add(new Settings.Team(old, this.password));
         if (this.activeTeam == null || this.activeTeam.isEmpty()) {
            this.activeTeam = old;
         }
      }

      if (this.teams != null) {
         in.addAll(this.teams);
      }

      this.channel = "";
      this.password = "";
      this.teams = new ArrayList<>();
      Set<String> seen = new HashSet<>();
      int enabled = 0;

      for (Settings.Team t : in) {
         if (t != null) {
            t.channel = Protocol.cleanChannel(t.channel == null ? "" : t.channel);
            t.password = cut(t.password, 64);
            t.ownerToken = cleanToken(t.ownerToken);
            t.adminToken = cleanToken(t.adminToken);
            if (!t.channel.isEmpty() && this.teams.size() < 4 && seen.add(t.channel)) {
               if (!t.muted) {
                  if (++enabled > 4) {
                     t.muted = true;
                  }
               }

               this.teams.add(t);
            }
         }
      }

      this.fixActiveTeam();
   }

   public static String newToken() {
      byte[] b = new byte[32];
      RANDOM.nextBytes(b);
      return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
   }

   static String cleanToken(String s) {
      if (s != null && s.length() <= 64) {
         for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if ((c < 'a' || c > 'z') && (c < 'A' || c > 'Z') && (c < '0' || c > '9') && c != '_' && c != '-') {
               return "";
            }
         }

         return s;
      } else {
         return "";
      }
   }

   private static String cut(String s, int max) {
      if (s == null) {
         return "";
      } else {
         s = s.trim();
         return s.length() > max ? s.substring(0, max) : s;
      }
   }

   public static final class Team {
      public String channel = "";
      public String password = "";
      public boolean muted;
      public String ownerToken = "";
      public String adminToken = "";
      public List<String> known = new ArrayList<>();

      public Team() {
      }

      public Team(String channel, String password) {
         this.channel = channel;
         this.password = password;
      }

      public String token() {
         return !this.ownerToken.isEmpty() ? this.ownerToken : (!this.adminToken.isEmpty() ? this.adminToken : null);
      }
   }
}
