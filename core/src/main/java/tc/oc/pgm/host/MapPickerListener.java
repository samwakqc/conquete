package tc.oc.pgm.host;

import static net.kyori.adventure.text.Component.text;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import tc.oc.pgm.api.PGM;
import tc.oc.pgm.api.map.MapInfo;
import tc.oc.pgm.api.match.Match;
import tc.oc.pgm.cycle.CycleMatchModule;
import tc.oc.pgm.util.inventory.ItemBuilder;
import tc.oc.pgm.util.named.MapNameStyle;

/**
 * The book a freshly-claimed host gets instead of the normal observer kit: right-clicking it
 * opens a GUI of every loaded map, and picking one sets it as the next map and cycles to it
 * immediately (same effect as {@code /cycle <map>}), leaving the match in the usual
 * waiting-to-start state for {@code /start}.
 */
public class MapPickerListener implements Listener {

  // Hotbar slot 5 as players count it (1-indexed) - raw inventory index 4.
  public static final int BOOK_SLOT = 4;

  public static ItemStack createBook(Player player) {
    return new ItemBuilder()
        .material(Material.BOOK)
        .name(
            player,
            text("Choisir la carte", NamedTextColor.LIGHT_PURPLE, TextDecoration.BOLD))
        .build();
  }

  @EventHandler
  public void onInteract(PlayerInteractEvent event) {
    ItemStack item = event.getItem();
    if (item == null || item.getType() != Material.BOOK) return;

    Player player = event.getPlayer();
    if (!player.getName().equals(HostInfo.getHost())) return;

    event.setCancelled(true);
    openMenu(player);
  }

  private void openMenu(Player player) {
    List<MapInfo> maps = new ArrayList<>();
    Iterator<MapInfo> it = PGM.get().getMapLibrary().getMaps();
    while (it.hasNext() && maps.size() < 54) {
      maps.add(it.next());
    }
    maps.sort((a, b) -> a.getNormalizedName().compareTo(b.getNormalizedName()));

    int rows = Math.max(1, (int) Math.ceil(maps.size() / 9.0));
    MapPickerHolder holder = new MapPickerHolder(maps);
    Inventory inventory = Bukkit.createInventory(holder, rows * 9, "Choisir la carte");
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
    if (!(event.getInventory().getHolder() instanceof MapPickerHolder holder)) return;
    event.setCancelled(true);

    MapInfo map = holder.getMap(event.getRawSlot());
    if (map == null) return;

    Player player = (Player) event.getWhoClicked();
    player.closeInventory();

    Match match = PGM.get().getMatchManager().getMatch(player);
    if (match == null) return;

    PGM.get().getMapOrder().setNextMap(map);
    match.needModule(CycleMatchModule.class).cycleNow();
  }
}
