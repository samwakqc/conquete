package tc.oc.pgm.host;

import static net.kyori.adventure.text.Component.text;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import tc.oc.pgm.api.PGM;
import tc.oc.pgm.api.map.Gamemode;
import tc.oc.pgm.api.map.MapInfo;
import tc.oc.pgm.api.match.Match;
import tc.oc.pgm.scoreboard.SidebarMatchModule;
import tc.oc.pgm.util.Audience;
import tc.oc.pgm.util.inventory.ItemBuilder;
import tc.oc.pgm.util.named.MapNameStyle;

/**
 * The book a freshly-claimed host gets instead of the normal observer kit: right-clicking it
 * opens a two-step GUI - first the gamemode (KOTH, KOTF or CTF), then a map within that mode.
 * Picking a map only records it as pending (shown on the scoreboard as "Map:" / "Mode de jeu:")
 * - it isn't actually cycled to until the host runs {@code /start}, so re-picking doesn't spam
 * map loads.
 */
public class MapPickerListener implements Listener {

  // Hotbar slot 6 as players count it (1-indexed) - raw inventory index 5.
  public static final int BOOK_SLOT = 5;

  // Only these modes are ever playable here - everything else is filtered out.
  private static final List<Gamemode> MODES =
      List.of(Gamemode.KING_OF_THE_HILL, Gamemode.KING_OF_THE_FLAG, Gamemode.CAPTURE_THE_FLAG);

  public static ItemStack createBook(Player player) {
    return new ItemBuilder()
        .material(Material.BOOK)
        .name(player, text("Choisir la carte", NamedTextColor.LIGHT_PURPLE, TextDecoration.BOLD))
        .build();
  }

  @EventHandler
  public void onInteract(PlayerInteractEvent event) {
    ItemStack item = event.getItem();
    if (item == null || item.getType() != Material.BOOK) return;

    Player player = event.getPlayer();
    if (!player.getName().equals(HostInfo.getHost()) || !HostInfo.isInLobby()) return;

    event.setCancelled(true);
    openModeMenu(player);
  }

  private void openModeMenu(Player player) {
    ModePickerHolder holder = new ModePickerHolder(MODES);
    Inventory inventory = Bukkit.createInventory(holder, 9, "Choisir le mode");
    holder.setInventory(inventory);

    for (int slot = 0; slot < MODES.size(); slot++) {
      Gamemode mode = MODES.get(slot);
      inventory.setItem(
          slot,
          new ItemBuilder()
              .material(Material.NETHER_STAR)
              .name(
                  player,
                  text(mode.getFullName(), NamedTextColor.LIGHT_PURPLE, TextDecoration.BOLD))
              .build());
    }

    player.openInventory(inventory);
  }

  private void openMapMenu(Player player, Gamemode mode) {
    List<MapInfo> maps = new ArrayList<>();
    Iterator<MapInfo> it = PGM.get().getMapLibrary().getMaps();
    while (it.hasNext() && maps.size() < 54) {
      MapInfo map = it.next();
      if (map.getGamemodes().contains(mode)) maps.add(map);
    }
    maps.sort((a, b) -> a.getNormalizedName().compareTo(b.getNormalizedName()));

    int rows = Math.max(1, (int) Math.ceil(maps.size() / 9.0));
    MapPickerHolder holder = new MapPickerHolder(maps);
    // 1.8 inventory titles are capped at 32 characters - stick to the acronym.
    Inventory inventory =
        Bukkit.createInventory(holder, rows * 9, "Carte - " + mode.getAcronym());
    holder.setInventory(inventory);

    for (int slot = 0; slot < maps.size(); slot++) {
      MapInfo map = maps.get(slot);
      inventory.setItem(
          slot,
          new ItemBuilder()
              .material(Material.PAPER)
              .name(player, map.getStyledName(MapNameStyle.COLOR))
              .lore(player, text(map.getDescription(), NamedTextColor.GRAY))
              .build());
    }

    player.openInventory(inventory);
  }

  @EventHandler
  public void onClick(InventoryClickEvent event) {
    if (event.getInventory().getHolder() instanceof ModePickerHolder holder) {
      event.setCancelled(true);
      Gamemode mode = holder.getMode(event.getRawSlot());
      if (mode == null) return;
      openMapMenu((Player) event.getWhoClicked(), mode);
      return;
    }

    if (event.getInventory().getHolder() instanceof MapPickerHolder holder) {
      event.setCancelled(true);
      MapInfo map = holder.getMap(event.getRawSlot());

      Player player = (Player) event.getWhoClicked();
      player.closeInventory();

      // /start may have already cycled to the real map in the moment between opening this
      // menu and clicking - don't let a stale click set a new pending map after that.
      if (map == null || !HostInfo.isInLobby()) return;

      HostInfo.setPendingMap(map);
      Audience.get(player)
          .sendMessage(text("Carte choisie : ", NamedTextColor.GRAY)
              .append(map.getStyledName(MapNameStyle.COLOR))
              .append(text(" - fais /start pour la charger.", NamedTextColor.GRAY)));

      Match match = PGM.get().getMatchManager().getMatch(player);
      if (match != null) match.needModule(SidebarMatchModule.class).refresh();
    }
  }
}
