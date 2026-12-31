package tc.oc.pgm.tablist;

import static net.kyori.adventure.text.Component.empty;
import static net.kyori.adventure.text.Component.text;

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

/** The kills/deaths/damage-ratio cell shown in its own tab list column next to a player's row. */
public class PlayerStatsTabEntry extends DynamicTabEntry {

  private final Player player;
  private @Nullable Future<?> tickTask;

  public PlayerStatsTabEntry(Player player) {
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
        .append(text(String.format("%2d", stats.getKills()), NamedTextColor.GREEN))
        .append(text(" · ", NamedTextColor.DARK_GRAY))
        .append(text(String.format("%2d", stats.getDeaths()), NamedTextColor.RED))
        .append(text(" · ", NamedTextColor.DARK_GRAY))
        .append(text(String.format("%.2f", stats.getDamageRatio()), NamedTextColor.YELLOW))
        .build();
  }
}
