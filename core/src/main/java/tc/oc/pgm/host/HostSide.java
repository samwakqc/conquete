package tc.oc.pgm.host;

import org.bukkit.ChatColor;
import org.bukkit.Color;

/**
 * The only two sides the host lobby ever offers - matches the Red/Blue team names every
 * installed map uses, so a pick here carries straight over onto the real map's real teams.
 */
public enum HostSide {
  RED("Red", ChatColor.RED, Color.fromRGB(170, 0, 0)),
  BLUE("Blue", ChatColor.BLUE, Color.fromRGB(0, 0, 170));

  private final String displayName;
  private final ChatColor chatColor;
  private final Color armorColor;

  HostSide(String displayName, ChatColor chatColor, Color armorColor) {
    this.displayName = displayName;
    this.chatColor = chatColor;
    this.armorColor = armorColor;
  }

  public String getDisplayName() {
    return displayName;
  }

  public ChatColor getChatColor() {
    return chatColor;
  }

  public Color getArmorColor() {
    return armorColor;
  }
}
