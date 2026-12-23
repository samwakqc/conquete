package tc.oc.pgm.integrations;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.cacheddata.CachedMetaData;
import net.luckperms.api.model.user.User;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/**
 * Tablist grade prefix from LuckPerms, if it's installed - shown as "GRADE Nom" before the
 * player's own name, color from LuckPerms but always bold, regardless of whether the prefix meta
 * itself has {@code &l} set. Does not touch the name's own color.
 */
public final class LuckPermsGradeIntegration {

  private static final LegacyComponentSerializer LEGACY =
      LegacyComponentSerializer.builder().character('&').build();

  private LuckPermsGradeIntegration() {}

  public static boolean isEnabled() {
    return Bukkit.getPluginManager().isPluginEnabled("LuckPerms");
  }

  /** The player's grade prefix as a bold Component, or null if LuckPerms is absent or unset. */
  public static Component gradePrefix(Player player) {
    if (!isEnabled()) return null;

    LuckPerms api = LuckPermsProvider.get();
    User user = api.getUserManager().getUser(player.getUniqueId());
    if (user == null) return null;

    CachedMetaData meta = user.getCachedData().getMetaData();
    String prefix = meta.getPrefix();
    if (prefix == null || prefix.isEmpty()) return null;

    return LEGACY.deserialize(prefix).decorate(TextDecoration.BOLD);
  }
}
