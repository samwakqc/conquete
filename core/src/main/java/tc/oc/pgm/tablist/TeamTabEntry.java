package tc.oc.pgm.tablist;

import static net.kyori.adventure.text.Component.space;
import static net.kyori.adventure.text.Component.text;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import tc.oc.pgm.teams.Team;
import tc.oc.pgm.util.tablist.DynamicTabEntry;
import tc.oc.pgm.util.tablist.TabView;
import tc.oc.pgm.util.text.TextFormatter;

public class TeamTabEntry extends DynamicTabEntry {

  // Column labels for the per-player stat suffix MatchTabManager appends to each row -
  // printed once per team here instead of as a separate header row, so no extra row of grid
  // space needs to be reserved for it.
  static final Component STAT_COLUMN_LABELS = text()
      .append(text("  Kills · Morts · Ratio Dégâts   ", NamedTextColor.DARK_GRAY))
      .append(text("Points · Temps Tenu", NamedTextColor.DARK_GRAY))
      .build();

  private final Team team;

  protected TeamTabEntry(Team team) {
    this.team = team;
  }

  @Override
  public Component getContent(TabView view) {
    Component content = text()
        .append(text(team.getPlayers().size(), NamedTextColor.WHITE))
        .append(text("/", NamedTextColor.DARK_GRAY))
        .append(text(team.getMaxPlayers(), NamedTextColor.GRAY))
        .append(space())
        .append(
            text(team.getShortName(), TextFormatter.convert(team.getColor()), TextDecoration.BOLD))
        .build();

    boolean showStats = team.getMatch().isRunning() || team.getMatch().isFinished();
    return showStats ? content.append(STAT_COLUMN_LABELS) : content;
  }
}
