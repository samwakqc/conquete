package tc.oc.pgm.integrations;

import static net.kyori.adventure.text.Component.space;
import static net.kyori.adventure.text.Component.text;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.cacheddata.CachedMetaData;
import net.luckperms.api.model.user.User;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jspecify.annotations.Nullable;
import tc.oc.pgm.api.player.MatchPlayer;
import tc.oc.pgm.teams.Team;
import tc.oc.pgm.util.named.NameStyle;
import tc.oc.pgm.util.text.TextFormatter;

/**
 * Tablist grade prefix from LuckPerms, if it's installed - shown as "GRADE Nom" before the
 * player's own name, always bold regardless of whether the prefix meta itself has {@code &l} set.
 * Does not touch the name's own color.
 */
public final class LuckPermsGradeIntegration {

  private static final LegacyComponentSerializer LEGACY =
      LegacyComponentSerializer.builder().character('&').build();

  private LuckPermsGradeIntegration() {}

  public static boolean isEnabled() {
    return Bukkit.getPluginManager().isPluginEnabled("LuckPerms");
  }

  /**
   * The player's grade prefix as a bold Component, or null if LuckPerms is absent or unset.
   *
   * @param teamColor if given, the grade is colored to match it (e.g. a team's color in the
   *     tablist), same as the player's own name there - instead of LuckPerms' own prefix color.
   */
  public static Component gradePrefix(Player player, @Nullable TextColor teamColor) {
    if (!isEnabled()) return null;

    LuckPerms api = LuckPermsProvider.get();
    User user = api.getUserManager().getUser(player.getUniqueId());
    if (user == null) return null;

    CachedMetaData meta = user.getCachedData().getMetaData();
    String prefix = meta.getPrefix();
    if (prefix == null || prefix.isEmpty()) return null;

    Component parsed = LEGACY.deserialize(prefix);
    String plain = PlainTextComponentSerializer.plainText().serialize(parsed);
    if (plain.isEmpty()) return null;

    TextColor color = teamColor != null ? teamColor : parsed.color();
    return text(plain, color).decorate(TextDecoration.BOLD);
  }

  /**
   * "GRADE Nom" for chat - the grade colored to match the player's team (like the tablist), name
   * rendered in its usual style/color, untouched.
   */
  public static Component gradedName(MatchPlayer player, NameStyle style) {
    Component name = player.getName(style);
    Player bukkit = player.getBukkit();
    if (bukkit == null) return name;

    TextColor teamColor = player.getParty() instanceof Team team
        ? TextFormatter.convert(team.getColor())
        : null;

    Component grade = gradePrefix(bukkit, teamColor);
    // grade is forced bold - appending name onto it directly would inherit that bold, so both
    // go under a neutral, undecorated parent instead.
    return grade == null ? name : text().append(grade).append(space()).append(name).build();
  }
}
