package tc.oc.pgm.platform.sportpaper.impl;

import static tc.oc.pgm.util.platform.Supports.Variant.PANDASPIGOT;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import tc.oc.pgm.util.platform.Supports;

/**
 * PandaSpigot shares SportPaper's v1_8_R3 NMS/CraftBukkit classes almost entirely, so this only
 * overrides the methods that call SportPaper-only Bukkit API extensions ({@code
 * Server.postToMainThread}, {@code Server.isSuspended}/{@code setSuspended}) that PandaSpigot
 * doesn't have.
 */
@Supports(PANDASPIGOT)
public class PandaNMSHacks extends SpNMSHacks {
  @Override
  public void postToMainThread(Plugin plugin, boolean priority, Runnable task) {
    Bukkit.getScheduler().runTask(plugin, task);
  }

  @Override
  public void resumeServer() {
    // PandaSpigot has no concept of a suspended server, so there is nothing to resume.
  }
}
