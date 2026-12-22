package tc.oc.pgm.host;

import org.bukkit.Bukkit;
import tc.oc.pgm.api.PGM;
import tc.oc.pgm.api.match.Match;
import tc.oc.pgm.api.player.MatchPlayer;
import tc.oc.pgm.teams.Team;
import tc.oc.pgm.teams.TeamMatchModule;

/**
 * Moves a player into a real PGM {@link Team} by its legacy name. Used two ways: while still in
 * the host lobby, to put everyone into lop's own Red/Blue/Aucune teams purely so the native
 * tablist's per-team grid ({@code MatchTabView}) renders the side picks with its usual gabarit;
 * and once {@code /start} cycles to the real map, to lock the lobby's side pick into that map's
 * real Red/Blue team.
 */
public final class HostTeams {

  private HostTeams() {}

  public static final String NONE_TEAM_NAME = "Aucune";

  public static void assign(Match match, MatchPlayer player, String teamNameLegacy) {
    Bukkit.getScheduler().runTask(PGM.get(), () -> {
      MatchPlayer mp = match.getPlayer(player.getBukkit());
      TeamMatchModule tmm = match.getModule(TeamMatchModule.class);
      if (mp == null || tmm == null) return;

      for (Team team : tmm.getTeams()) {
        if (team.getNameLegacy().equalsIgnoreCase(teamNameLegacy)) {
          match.setParty(mp, team);
          break;
        }
      }
    });
  }
}
