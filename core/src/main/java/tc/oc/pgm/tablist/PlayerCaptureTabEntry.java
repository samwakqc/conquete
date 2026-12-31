package tc.oc.pgm.tablist;

import static net.kyori.adventure.text.Component.empty;
import static net.kyori.adventure.text.Component.text;

import java.time.Duration;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;
import tc.oc.pgm.api.PGM;
import tc.oc.pgm.api.match.Match;
import tc.oc.pgm.api.player.MatchPlayer;
import tc.oc.pgm.stats.PlayerStats;
import tc.oc.pgm.stats.StatsMatchModule;
import tc.oc.pgm.util.tablist.DynamicTabEntry;
import tc.oc.pgm.util.tablist.TabView;

/** The flag-capture-count/hold-time cell shown in its own tab list column next to a player's row. */
public class PlayerCaptureTabEntry extends DynamicTabEntry {

  private final Player player;
  private @Nullable Future<?> tickTask;

  public PlayerCaptureTabEntry(Player player) {
    this.player = player;
  }

  @Override
  public void addToView(TabView view) {
    super.addToView(view);
    if (this.tickTask == null) {
      this.tickTask =
          PGM.get().getExecutor().scheduleWithFixedDelay(this::invalidate, 1, 1, TimeUnit.SECONDS);
    }
  }

  @Override
  public void removeFromView(TabView view) {
    super.removeFromView(view);
    if (!this.hasViews() && this.tickTask != null) {
      this.tickTask.cancel(true);
      this.tickTask = null;
    }
  }

  @Override
  public Component getContent(TabView view) {
    MatchPlayer mp = PGM.get().getMatchManager().getPlayer(player);
    if (mp == null) return empty();

    Match match = mp.getMatch();
    if (!match.isRunning() && !match.isFinished()) return empty();

    PlayerStats stats = match.needModule(StatsMatchModule.class).getPlayerStat(mp);
    return text()
        .append(text(String.format("%2d", stats.getFlagsCaptured()), NamedTextColor.LIGHT_PURPLE))
        .append(text("\u2691 ", NamedTextColor.LIGHT_PURPLE))
        .append(text(formatHoldTime(stats.getLongestFlagHold()), NamedTextColor.GOLD))
        .build();
  }

  /** Compact "49s" / "1m16s" style duration, matching the requested tab-list format exactly. */
  private static String formatHoldTime(Duration duration) {
    long seconds = duration.getSeconds();
    long minutes = seconds / 60;
    seconds %= 60;
    return minutes > 0 ? minutes + "m" + seconds + "s" : seconds + "s";
  }
}
