package tc.oc.pgm.command;

import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.Component.translatable;
import static tc.oc.pgm.util.player.PlayerComponent.player;

import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;
import tc.oc.pgm.api.PGM;
import tc.oc.pgm.api.Permissions;
import tc.oc.pgm.api.map.MapInfo;
import tc.oc.pgm.api.match.Match;
import tc.oc.pgm.channels.ChatManager;
import tc.oc.pgm.cycle.CycleMatchModule;
import tc.oc.pgm.host.HostInfo;
import tc.oc.pgm.restart.CancelRestartEvent;
import tc.oc.pgm.restart.RestartManager;
import tc.oc.pgm.start.StartMatchModule;
import tc.oc.pgm.timelimit.TimeLimitCountdown;
import tc.oc.pgm.timelimit.TimeLimitMatchModule;
import tc.oc.pgm.util.Audience;
import tc.oc.pgm.util.named.NameStyle;

public final class CancelCommand {

  @Command("cancel|cancelrestart|cr")
  @CommandDescription("Cancels all countdowns")
  @Permission(Permissions.STOP)
  public void cancel(CommandSender sender, Audience audience, Match match) {
    if (HostInfo.getHost() != null) {
      // On a host-controlled server, /cancel isn't "stop this one countdown" - it's the panic
      // button that sends everyone back to the host lobby instead, with a clean slate (no
      // pending map, no side picks) rather than trying to salvage whatever state the host was
      // mid-setup in.
      String host = HostInfo.getHost();
      HostInfo.setHost(host);

      MapInfo lobby = PGM.get().getMapLibrary().getMapById("lop");
      if (lobby != null) {
        PGM.get().getMapOrder().setNextMap(lobby);
        match.needModule(CycleMatchModule.class).cycleNow();
      }

      ChatManager.broadcastAdminMessage(
          text("Retour au lobby host...", NamedTextColor.RED)
              .append(text(" (demande par ", NamedTextColor.GRAY))
              .append(player(sender, NameStyle.FANCY))
              .append(text(")", NamedTextColor.GRAY)));
      return;
    }

    if (RestartManager.isQueued()) {
      match.callEvent(new CancelRestartEvent());
      audience.sendMessage(translatable("admin.cancelRestart.restartUnqueued", NamedTextColor.RED));
      return;
    }

    if (!match.getCountdown().getAll(TimeLimitCountdown.class).isEmpty()) {
      final TimeLimitMatchModule limits = match.getModule(TimeLimitMatchModule.class);
      limits.cancel();
      limits.setTimeLimit(null);
    }

    match.getCountdown().cancelAll();
    match.needModule(StartMatchModule.class).setAutoStart(false);
    ChatManager.broadcastAdminMessage(
        translatable("admin.cancelCountdowns.announce", player(sender, NameStyle.FANCY)));
  }
}
