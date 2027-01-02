package tc.oc.pgm.host;

import org.bukkit.Bukkit;
import org.jspecify.annotations.Nullable;
import tc.oc.pgm.api.PGM;
import tc.oc.pgm.api.match.Match;
import tc.oc.pgm.api.player.MatchPlayer;
import tc.oc.pgm.teams.Team;
import tc.oc.pgm.teams.TeamMatchModule;

/**
 * Moves a player into a real PGM {@link Team}. Used two ways: while still in the host lobby, to
 * put everyone into lop's own Red/Blue/Aucune teams purely so the native tablist's per-team grid
 * ({@code MatchTabView}) renders the side picks with its usual gabarit; and once {@code /start}
 * cycles to the real map, to lock the lobby's side pick into that map's real Red/Blue team.
 *
 * <p>Matches by {@link Team#getColor()}, not by name - maps name their teams in whatever language
 * they want (e.g. "ROUGE"/"BLEU" instead of "Red"/"Blue"), but every Red/Blue team still colors
 * itself {@link org.bukkit.ChatColor#RED}/{@link org.bukkit.ChatColor#BLUE} regardless.
 */
public final class HostTeams {

  private HostTeams() {}

  public static final String NONE_TEAM_NAME = "Aucune";

  /** @param side null for the host lobby's own "Aucune" placeholder team. */
  public static void assign(Match match, MatchPlayer player, @Nullable HostSide side) {
    Bukkit.getScheduler().runTask(PGM.get(), () -> {
      MatchPlayer mp = match.getPlayer(player.getBukkit());
      TeamMatchModule tmm = match.getModule(TeamMatchModule.class);
      if (mp == null || tmm == null) return;

      for (Team team : tmm.getTeams()) {
        boolean isMatch = side == null
            ? team.getNameLegacy().equalsIgnoreCase(NONE_TEAM_NAME)
            : team.getColor() == side.getChatColor();
        if (isMatch) {
          match.setParty(mp, team);
          break;
        }
      }
    });
  }
}
