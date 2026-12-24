package tc.oc.pgm.host;

import static net.kyori.adventure.text.Component.text;

import java.util.Locale;
import java.util.Set;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.incendo.cloud.execution.preprocessor.CommandPreprocessingContext;
import org.incendo.cloud.execution.preprocessor.CommandPreprocessor;
import org.incendo.cloud.services.type.ConsumerService;
import tc.oc.pgm.api.PGM;
import tc.oc.pgm.api.match.Match;
import tc.oc.pgm.util.Audience;

/**
 * Two separate rules for a host-claimed server:
 *
 * <ol>
 *   <li>While waiting for the host to pick a map and {@code /start}, every PGM command is
 *       disabled except {@code /start} itself - the host drives everything through the book and
 *       that one command, not arbitrary PGM commands.
 *   <li>For as long as this server is claimed at all (lobby or mid-match, not just while
 *       waiting) - {@code /join}, {@code /leave} and their aliases are always disabled. Teams are
 *       the host lobby's own picks, locked in on {@code /start}; nobody switches sides mid-game.
 * </ol>
 *
 * <p>This is a cloud {@link CommandPreprocessor}, not a {@code PlayerCommandPreprocessEvent}
 * listener - {@code LegacyPaperCommandManager.createNative} registers commands through Paper's
 * native/Brigadier dispatch, which doesn't go through that Bukkit event, so cancelling it never
 * actually blocked anything. Since this only runs for commands cloud itself is dispatching, it
 * only ever sees PGM's own commands in the first place - no need to separately check ownership.
 */
public class HostCommandGate implements CommandPreprocessor<CommandSender> {

  // JoinCommand's two @Command labels: "join|play [team]" and "leave|obs|spectator|spec".
  private static final Set<String> TEAM_CHANGE_LABELS =
      Set.of("join", "play", "leave", "obs", "spectator", "spec");

  // GlobalChannel's and TeamChannel's own aliases - chat should always work, even before /start.
  private static final Set<String> CHAT_LABELS = Set.of("g", "all", "shout", "t");

  @Override
  public void accept(CommandPreprocessingContext<CommandSender> context) {
    if (!(context.commandContext().sender() instanceof Player bukkit)) return;

    String label = context.commandInput().peekString().toLowerCase(Locale.ROOT);

    if (HostInfo.getHost() != null && TEAM_CHANGE_LABELS.contains(label)) {
      Audience.get(bukkit)
          .sendWarning(text(
              "Les équipes sont gérées par le host, pas de changement en jeu.", NamedTextColor.RED));
      ConsumerService.interrupt();
      return;
    }

    Match match = PGM.get().getMatchManager().getMatch(bukkit);
    if (match == null || !HostInfo.isWaiting(match)) return;

    if (label.equals("start") || label.equals("begin") || CHAT_LABELS.contains(label)) return;

    Audience.get(bukkit)
        .sendWarning(text(
            "Commande désactivée en attendant que le host fasse /start.", NamedTextColor.RED));
    ConsumerService.interrupt();
  }
}
