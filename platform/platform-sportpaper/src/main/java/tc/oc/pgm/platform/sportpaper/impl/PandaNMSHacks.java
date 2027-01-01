package tc.oc.pgm.platform.sportpaper.impl;

import static tc.oc.pgm.util.platform.Supports.Variant.PANDASPIGOT;

import java.lang.reflect.Field;
import net.minecraft.server.v1_8_R3.Entity;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import tc.oc.pgm.util.platform.Supports;

/**
 * PandaSpigot shares SportPaper's v1_8_R3 NMS/CraftBukkit classes almost entirely, so this only
 * overrides the methods that call SportPaper-only Bukkit API extensions ({@code
 * Server.postToMainThread}, {@code Server.isSuspended}/{@code setSuspended}, {@code
 * Bukkit.allocateEntityId}) that PandaSpigot doesn't have.
 */
@Supports(PANDASPIGOT)
public class PandaNMSHacks extends SpNMSHacks {
  private static final Field ENTITY_COUNT;

  static {
    try {
      ENTITY_COUNT = Entity.class.getDeclaredField("entityCount");
      ENTITY_COUNT.setAccessible(true);
    } catch (NoSuchFieldException e) {
      throw new ExceptionInInitializerError(e);
    }
  }

  @Override
  public void postToMainThread(Plugin plugin, boolean priority, Runnable task) {
    Bukkit.getScheduler().runTask(plugin, task);
  }

  @Override
  public void resumeServer() {
    // PandaSpigot has no concept of a suspended server, so there is nothing to resume.
  }

  @Override
  public synchronized int allocateEntityId() {
    // Mirrors Entity's own constructor (this.id = Entity.entityCount++), since PandaSpigot
    // doesn't expose a Bukkit.allocateEntityId() like SportPaper does.
    try {
      int id = ENTITY_COUNT.getInt(null);
      ENTITY_COUNT.setInt(null, id + 1);
      return id;
    } catch (IllegalAccessException e) {
      throw new RuntimeException(e);
    }
  }
}
