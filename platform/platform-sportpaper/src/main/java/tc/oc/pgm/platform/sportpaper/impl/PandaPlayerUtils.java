package tc.oc.pgm.platform.sportpaper.impl;

import static tc.oc.pgm.util.platform.Supports.Priority.HIGH;
import static tc.oc.pgm.util.platform.Supports.Variant.PANDASPIGOT;

import net.minecraft.server.v1_8_R3.GenericAttributes;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.util.Vector;
import tc.oc.pgm.util.platform.Supports;
import tc.oc.pgm.util.skin.Skin;

/**
 * PandaSpigot lacks several SportPaper-only extensions directly on {@link Player}
 * ({@code willBeOnline}, {@code teleportRelative}, fake skins, {@code showInvisibles},
 * knockback-reduction, {@code setArrowsStuck}, {@code setPotionParticles}), so this overrides
 * everything in {@link SpPlayerUtils} that touches them with either a real NMS-backed equivalent
 * (knockback reduction, via the vanilla {@code generic.knockbackResistance} attribute) or a
 * best-effort/no-op fallback for the purely cosmetic ones.
 */
@Supports(value = PANDASPIGOT, priority = HIGH)
public class PandaPlayerUtils extends SpPlayerUtils {

  @Override
  public boolean willBeOnline(Player player) {
    return player.isOnline();
  }

  @Override
  public boolean teleportRelative(
      Player player,
      Vector deltaPos,
      float deltaYaw,
      float deltaPitch,
      PlayerTeleportEvent.TeleportCause cause) {
    Location from = player.getLocation();
    Location to = from.clone().add(deltaPos);
    to.setYaw(from.getYaw() + deltaYaw);
    to.setPitch(from.getPitch() + deltaPitch);
    return player.teleport(to, cause);
  }

  @Override
  public Skin getPlayerSkinForViewer(Player player, Player viewer) {
    // No fake-skin support on PandaSpigot, so every viewer sees the player's real skin.
    return getPlayerSkin(player);
  }

  @Override
  public void showInvisibles(Player player, boolean showInvisibles) {
    // No equivalent on PandaSpigot; spectators simply won't see invisible entities.
  }

  @Override
  public void setKnockbackReduction(Player player, float reduction) {
    ((CraftPlayer) player)
        .getHandle()
        .getAttributeInstance(GenericAttributes.c)
        .setValue(reduction);
  }

  @Override
  public float getKnockbackReduction(Player player) {
    return (float)
        ((CraftPlayer) player).getHandle().getAttributeInstance(GenericAttributes.c).getValue();
  }

  @Override
  public void clearArrowsInPlayer(Player player) {
    // No settable arrows-stuck count on 1.8's EntityLiving; nothing to clear.
  }

  @Override
  public void setPotionParticles(Player player, boolean enabled) {
    // No equivalent on PandaSpigot; particle visibility stays tied to the real effects.
  }
}
