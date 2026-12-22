package tc.oc.pgm.host;

import static net.kyori.adventure.text.Component.text;

import java.util.Locale;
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
 * While waiting for the host to pick a map and {@code /start}, every PGM command is disabled
 * except {@code /start} itself - the host drives everything through the book and that one
 * command, not arbitrary PGM commands.
 *
 * <p>This is a cloud {@link CommandPreprocessor}, not a {@code PlayerCommandPreprocessEvent}
 * listener - {@code LegacyPaperCommandManager.createNative} registers commands through Paper's
 * native/Brigadier dispatch, which doesn't go through that Bukkit event, so cancelling it never
 * actually blocked anything. Since this only runs for commands cloud itself is dispatching, it
 * only ever sees PGM's own commands in the first place - no need to separately check ownership.
 */
public class HostCommandGate implements CommandPreprocessor<CommandSender> {

  @Override
  public void accept(CommandPreprocessingContext<CommandSender> context) {
    if (!(context.commandContext().sender() instanceof Player bukkit)) return;

    Match match = PGM.get().getMatchManager().getMatch(bukkit);
    if (match == null || !HostInfo.isWaiting(match)) return;

    String label = context.commandInput().peekString().toLowerCase(Locale.ROOT);
    if (label.equals("start") || label.equals("begin")) return;

    Audience.get(bukkit)
        .sendWarning(text(
            "Commande désactivée en attendant que le host fasse /start.", NamedTextColor.RED));
    ConsumerService.interrupt();
  }
}
