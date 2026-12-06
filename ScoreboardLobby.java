package pl.antke.anarchiaping.core;

import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.client.Minecraft;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.PlayerScoreEntry;

public final class ScoreboardLobby {
   private ScoreboardLobby() {
   }

   public static String read(Minecraft mc) {
      if (mc.level == null) {
         return null;
      } else {
         Scoreboard sb = mc.level.getScoreboard();
         Objective obj = sb.getDisplayObjective(DisplaySlot.SIDEBAR);
         if (obj == null) {
            return null;
         } else {
            for (PlayerScoreEntry e : sb.listPlayerScores(obj)) {
               Component t = e.display();
               if (t == null) {
                  PlayerTeam team = sb.getPlayersTeam(e.owner());
                  t = team == null ? e.ownerName() : PlayerTeam.formatNameForTeam(team, e.ownerName());
               }

               String lobby = Lobby.parse(t.getString());
               if (lobby != null) {
                  return lobby;
               }
            }

            return null;
         }
      }
   }
}
