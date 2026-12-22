package tc.oc.pgm.host;

import static net.kyori.adventure.text.Component.text;

import java.util.Map;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import tc.oc.pgm.util.Audience;

/**
 * Header/footer branding for the host lobby, listing who picked which side. Deliberately stays
 * away from Bukkit's Scoreboard/Team system for this - {@code ScoreboardMatchModule} already
 * manages that per-party for nametag visibility, and putting these same player entries on a
 * second team there would just fight it over who owns their nametag color.
 */
public final class HostTabList {

  private HostTabList() {}

  public static void refresh() {
    if (HostInfo.getHost() == null) return;

    Component header = text("CONQUETE", NamedTextColor.AQUA, TextDecoration.BOLD)
        .append(text(" | ", NamedTextColor.GRAY))
        .append(text("Host", NamedTextColor.LIGHT_PURPLE));
    Component footer = buildFooter();

    for (Player player : Bukkit.getOnlinePlayers()) {
      Audience.get(player).sendPlayerListHeaderAndFooter(header, footer);
    }
  }

  private static Component buildFooter() {
    Map<String, HostSide> sides = HostInfo.getSides();

    String red = joinNames(sides, HostSide.RED);
    String blue = joinNames(sides, HostSide.BLUE);

    return text("Rouge: ", NamedTextColor.RED)
        .append(text(red, NamedTextColor.WHITE))
        .append(text("\n"))
        .append(text("Bleu: ", NamedTextColor.BLUE))
        .append(text(blue, NamedTextColor.WHITE))
        .append(text("\n"))
        .append(text("octc.fr", NamedTextColor.DARK_AQUA));
  }

  private static String joinNames(Map<String, HostSide> sides, HostSide side) {
    String names = sides.entrySet().stream()
        .filter(e -> e.getValue() == side)
        .map(Map.Entry::getKey)
        .reduce((a, b) -> a + ", " + b)
        .orElse("");
    return names.isEmpty() ? "-" : names;
  }

  public static void clear() {
    for (Player player : Bukkit.getOnlinePlayers()) {
      Audience.get(player).sendPlayerListHeaderAndFooter(Component.empty(), Component.empty());
    }
  }
}
