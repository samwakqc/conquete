package tc.oc.pgm.tablist;

import static net.kyori.adventure.text.Component.empty;
import static net.kyori.adventure.text.Component.text;
import static net.kyori.adventure.text.Component.translatable;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import tc.oc.pgm.api.map.MapInfo;
import tc.oc.pgm.api.match.Match;
import tc.oc.pgm.host.HostInfo;
import tc.oc.pgm.host.HostSide;
import tc.oc.pgm.util.named.NameStyle;
import tc.oc.pgm.util.tablist.DynamicTabEntry;
import tc.oc.pgm.util.tablist.TabView;

public class AuthorTabEntry extends DynamicTabEntry {

  private final Match match;
  private final MapInfo map;
  private final int authorIdx;

  public AuthorTabEntry(Match match, int authorIdx) {
    this.match = match;
    this.map = match.getMap();
    this.authorIdx = authorIdx;
  }

  @Override
  public Component getContent(TabView view) {
    if (HostInfo.isWaiting(match)) {
      // Waiting on the host - these two rows show who picked which side instead of authors.
      HostSide side = authorIdx == 0 ? HostSide.RED : HostSide.BLUE;
      NamedTextColor color = side == HostSide.RED ? NamedTextColor.RED : NamedTextColor.BLUE;
      String names = HostInfo.getSides().entrySet().stream()
          .filter(e -> e.getValue() == side)
          .map(java.util.Map.Entry::getKey)
          .reduce((a, b) -> a + ", " + b)
          .orElse("-");
      return text(side == HostSide.RED ? "Rouge: " : "Bleu: ", color)
          .append(text(names, NamedTextColor.GRAY));
    }

    return map.getAuthors().stream()
        .skip(authorIdx)
        .findFirst()
        .<Component>map(
            author ->
                translatable(
                    authorIdx == 0 ? "misc.by" : "misc.and",
                    NamedTextColor.GRAY,
                    author.getName(NameStyle.FANCY)))
        .orElse(empty());
  }
}
