package tc.oc.pgm.host;

import static net.kyori.adventure.text.Component.text;

import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import tc.oc.pgm.api.PGM;
import tc.oc.pgm.api.match.Match;
import tc.oc.pgm.api.match.event.MatchAfterLoadEvent;
import tc.oc.pgm.command.StartCommand;
import tc.oc.pgm.start.StartMatchModule;

/**
 * The host picks mode/map/teams entirely in the lobby, then one {@code /start} does everything:
 * cycles onto the real map, locks each player's carried-over team in (see {@code
 * Observing#lockInCarriedOverTeam}), and begins the match - no second {@code /start}. That
 * carryover happens per-player, a tick after each one resets into the new match, so this waits a
 * couple seconds past the new match loading before actually starting it, to give every
 * currently-online player's team assignment time to land.
 */
public class HostAutoStartListener implements Listener {

  @EventHandler
  public void onMatchAfterLoad(MatchAfterLoadEvent event) {
    if (!HostInfo.consumePendingAutoStart()) return;

    Match match = event.getMatch();
    Bukkit.getScheduler().runTaskLater(PGM.get(), () -> beginMatch(match), 40L);
  }

  private void beginMatch(Match match) {
    if (!match.isLoaded() || match.isRunning() || match.isFinished()) return;

    StartMatchModule start = match.getModule(StartMatchModule.class);
    if (start == null) return;

    if (match.getParticipants().isEmpty()) {
      match.sendWarning(text(
          "Personne n'a choisi d'équipe dans le lobby - fais /start pour démarrer manuellement.",
          NamedTextColor.RED));
      return;
    }

    StartCommand.beginMatch(
        match,
        match,
        start,
        text(HostInfo.getHost() == null ? "Host" : HostInfo.getHost()),
        false);
  }
}
