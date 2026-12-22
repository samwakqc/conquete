package tc.oc.pgm.host;

import static net.kyori.adventure.text.Component.text;

import java.util.Locale;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import tc.oc.pgm.api.PGM;
import tc.oc.pgm.api.match.Match;
import tc.oc.pgm.util.Audience;

/**
 * While waiting for the host to pick a map and {@code /start}, every PGM command is disabled
 * except {@code /start} itself - the host drives everything through the book and that one
 * command, not arbitrary PGM commands.
 */
public class HostCommandGate implements Listener {

  @EventHandler(priority = EventPriority.LOWEST)
  public void onCommand(PlayerCommandPreprocessEvent event) {
    Player bukkit = event.getPlayer();
    Match match = PGM.get().getMatchManager().getMatch(bukkit);
    if (match == null || !HostInfo.isWaiting(match)) return;

    String label = event.getMessage().substring(1).split(" ", 2)[0].toLowerCase(Locale.ROOT);
    if (label.equals("start") || label.equals("begin")) return;

    PluginCommand command = Bukkit.getPluginCommand(label);
    if (command == null || !PGM.get().equals(command.getPlugin())) return;

    event.setCancelled(true);
    Audience.get(bukkit)
        .sendWarning(text(
            "Commande désactivée en attendant que le host fasse /start.", NamedTextColor.RED));
  }
}
