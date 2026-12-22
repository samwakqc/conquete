package tc.oc.pgm.command;

import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.Component.translatable;
import static tc.oc.pgm.util.player.PlayerComponent.player;
import static tc.oc.pgm.util.text.TemporalComponent.duration;
import static tc.oc.pgm.util.text.TextException.exception;

import java.time.Duration;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;
import tc.oc.pgm.api.PGM;
import tc.oc.pgm.api.Permissions;
import tc.oc.pgm.api.map.MapInfo;
import tc.oc.pgm.api.match.Match;
import tc.oc.pgm.api.player.MatchPlayer;
import tc.oc.pgm.channels.ChatManager;
import tc.oc.pgm.cycle.CycleMatchModule;
import tc.oc.pgm.host.HostInfo;
import tc.oc.pgm.start.StartCountdown;
import tc.oc.pgm.start.StartMatchModule;
import tc.oc.pgm.start.UnreadyReason;
import tc.oc.pgm.teams.TeamMatchModule;
import tc.oc.pgm.util.Audience;
import tc.oc.pgm.util.named.NameStyle;

public final class StartCommand {

  // /start always counts down 30 seconds - no custom duration, uniform everywhere.
  private static final Duration START_DURATION = Duration.ofSeconds(30);

  @Command("start|begin")
  @CommandDescription("Start the match")
  @Permission(Permissions.START)
  public void start(Audience audience, CommandSender sender, Match match, StartMatchModule start) {
    if (match.isRunning()) {
      throw exception("admin.start.matchRunning");
    } else if (match.isFinished()) {
      throw exception("admin.start.matchFinished");
    }

    if (HostInfo.isWaiting(match)) {
      if ("lop".equals(match.getMap().getBaseId())) {
        // First /start while still on the placeholder: load the host's pending pick instead
        // of starting anything - the host runs /start again once teams look good.
        MapInfo pending = HostInfo.getPendingMap();
        if (pending == null) {
          audience.sendWarning(
              text("Choisis une carte avec le livre avant de faire /start.", NamedTextColor.RED));
          return;
        }

        // Snapshot who picked which team on "lop" so it carries over onto the real map -
        // teams are locked in by the time it loads, no re-picking there.
        for (MatchPlayer mp : match.getParticipants()) {
          HostInfo.recordPendingTeam(mp.getBukkit().getName(), mp.getParty().getNameLegacy());
        }

        PGM.get().getMapOrder().setNextMap(pending);
        match.needModule(CycleMatchModule.class).cycleNow();
        audience.sendWarning(text(
            "Carte chargée. Laisse les joueurs choisir leur équipe, puis refais /start.",
            NamedTextColor.AQUA));
        return;
      }

      if (match.getParticipants().isEmpty()) {
        audience.sendWarning(text(
            "Au moins 1 joueur doit faire partie d'une équipe avant de démarrer.",
            NamedTextColor.RED));
        return;
      }

      match.needModule(TeamMatchModule.class).balanceTeams();
    }

    if (!start.canStart(true)) {
      audience.sendWarning(translatable("admin.start.unknownState"));
      for (UnreadyReason reason : start.getUnreadyReasons(true)) {
        audience.sendWarning(reason.getReason());
      }
      return;
    }

    match.getCountdown().cancelAll(StartCountdown.class);
    start.forceStartCountdown(START_DURATION, null);
    ChatManager.broadcastAdminMessage(translatable(
        "admin.start.announce",
        player(sender, NameStyle.FANCY),
        duration(START_DURATION, NamedTextColor.AQUA)));
  }
}
