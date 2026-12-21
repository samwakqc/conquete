package tc.oc.pgm.util.bukkit;

import com.viaversion.viaversion.api.Via;
import org.bukkit.entity.Player;

public class ViaUtils {
  public static final int VERSION_1_7 = 5;
  public static final int VERSION_1_8 = 47;
  public static final int VERSION_1_13 = 393;

  private static final boolean ENABLED = isViaLoaded();

  private static boolean isViaLoaded() {
    try {
      Class.forName("com.viaversion.viaversion.api.Via");
      return true;
    } catch (ClassNotFoundException ignored) {
      return false;
    }
  }

  public static boolean enabled() {
    return ENABLED;
  }

  /**
   * @see <a
   *     href="https://minecraft.wiki/w/Java_Edition_data_values/Protocol_and_data_versions">https://minecraft.wiki/w/Java_Edition_data_values/Protocol_and_data_versions</a>
   */
  public static int getProtocolVersion(Player player) {
    if (enabled()) {
      return Via.getAPI().getPlayerVersion(player.getUniqueId());
    } else {
      return VERSION_1_8;
    }
  }

  public static boolean isReady(Player player) {
    return !enabled() || Via.getAPI().isInjected(player.getUniqueId());
  }
}
