package pl.antke.anarchiaping.core;

import net.minecraft.text.Text;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Team;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardEntry;

public final class ScoreboardLobby {
   private ScoreboardLobby() {
   }

   public static String read(MinecraftClient mc) {
      if (mc.world == null) {
         return null;
      } else {
         Scoreboard sb = mc.world.getScoreboard();
         ScoreboardObjective obj = sb.getObjectiveForSlot(ScoreboardDisplaySlot.field_45157);
         if (obj == null) {
            return null;
         } else {
            for (ScoreboardEntry e : sb.getScoreboardEntries(obj)) {
               Text t = e.comp_2129();
               if (t == null) {
                  Team team = sb.getScoreHolderTeam(e.comp_2127());
                  t = (Text)(team == null ? e.name() : team.decorateName(e.name()));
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
