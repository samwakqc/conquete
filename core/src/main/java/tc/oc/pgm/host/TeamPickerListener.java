package tc.oc.pgm.host;

import static net.kyori.adventure.text.Component.text;

import java.util.List;
import net.kyori.adventure.text.Component;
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
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.jetbrains.annotations.Nullable;
import tc.oc.pgm.util.Audience;
import tc.oc.pgm.util.inventory.ItemBuilder;

/**
 * The host lobby's own team selection - a standalone hotbar item + GUI, entirely separate from
 * PGM's {@code PickerMatchModule}. The host lobby isn't a real PGM match with real teams, so
 * there's nothing for that module to attach to here; this tracks picks directly in {@link
 * HostInfo} instead, carried over onto the real map's real teams once {@code /start} cycles to
 * it.
 */
public class TeamPickerListener implements Listener {

  // Hotbar slot 4 as players count it (1-indexed) - raw inventory index 3.
  public static final int TEAM_SLOT = 3;

  private static final String TITLE = "Choisir une équipe";

  // Not LEATHER_HELMET/CHAINMAIL_HELMET/LEATHER_BOOTS - PickerMatchModule's own generic
  // right-click handler matches on those materials alone (any display name), which would
  // auto-join this player into the match the moment they open this menu.
  private static final Material ITEM_MATERIAL = Material.IRON_HELMET;

  public static ItemStack createItem(Player player) {
    HostSide current = HostInfo.getSide(player.getName());
    String label = current == null ? "Choisir une Équipe" : "Équipe: " + current.getDisplayName();
    NamedTextColor color = current == null ? NamedTextColor.WHITE : toAdventure(current);

    return new ItemBuilder()
        .material(ITEM_MATERIAL)
        .name(player, text(label, color, TextDecoration.BOLD))
        .build();
  }

  private static NamedTextColor toAdventure(HostSide side) {
    return side == HostSide.RED ? NamedTextColor.RED : NamedTextColor.BLUE;
  }

  @EventHandler
  public void onInteract(PlayerInteractEvent event) {
    ItemStack item = event.getItem();
    if (item == null || item.getType() != ITEM_MATERIAL) return;

    Player player = event.getPlayer();
    if (!HostInfo.isInLobby()) return;

    event.setCancelled(true);
    openMenu(player);
  }

  private void openMenu(Player player) {
    HostTeamPickerHolder holder = new HostTeamPickerHolder(List.of(HostSide.RED, HostSide.BLUE));
    Inventory inventory = Bukkit.createInventory(holder, 9, TITLE);
    holder.setInventory(inventory);

    inventory.setItem(2, createSideButton(player, HostSide.RED));
    inventory.setItem(6, createSideButton(player, HostSide.BLUE));

    player.openInventory(inventory);
  }

  private ItemStack createSideButton(Player player, HostSide side) {
    List<String> members = HostInfo.getSides().entrySet().stream()
        .filter(e -> e.getValue() == side)
        .map(e -> "- " + e.getKey())
        .toList();

    ItemBuilder builder = new ItemBuilder()
        .material(Material.LEATHER_CHESTPLATE)
        .name(player, text(side.getDisplayName(), toAdventure(side), TextDecoration.BOLD));

    if (members.isEmpty()) {
      builder.lore(player, text("Aucun joueur", NamedTextColor.GRAY));
    } else {
      builder.lore(
          player, members.stream().map(m -> text(m, NamedTextColor.GRAY)).toArray(Component[]::new));
    }

    ItemStack item = builder.build();
    LeatherArmorMeta meta = (LeatherArmorMeta) item.getItemMeta();
    meta.setColor(side.getArmorColor());
    item.setItemMeta(meta);
    return item;
  }

  @EventHandler
  public void onClick(InventoryClickEvent event) {
    if (!(event.getInventory().getHolder() instanceof HostTeamPickerHolder holder)) return;
    event.setCancelled(true);

    HostSide side = holder.getSide(event.getRawSlot());
    if (side == null) return;

    Player player = (Player) event.getWhoClicked();
    player.closeInventory();

    HostInfo.recordSide(player.getName(), side);
    player.getInventory().setItem(TEAM_SLOT, createItem(player));

    Audience.get(player)
        .sendMessage(text("Équipe choisie : ", NamedTextColor.GRAY)
            .append(text(side.getDisplayName(), toAdventure(side))));

    tc.oc.pgm.api.player.MatchPlayer matchPlayer =
        tc.oc.pgm.api.PGM.get().getMatchManager().getPlayer(player);
    if (matchPlayer != null) {
      HostTeams.assign(matchPlayer.getMatch(), matchPlayer, side.getDisplayName());
      HostTabList.invalidate(matchPlayer.getMatch());
    }
  }

  private static class HostTeamPickerHolder implements org.bukkit.inventory.InventoryHolder {
    private final List<HostSide> sidesBySlot;
    private Inventory inventory;

    HostTeamPickerHolder(List<HostSide> sidesBySlot) {
      this.sidesBySlot = sidesBySlot;
    }

    void setInventory(Inventory inventory) {
      this.inventory = inventory;
    }

    @Override
    public Inventory getInventory() {
      return inventory;
    }

    @Nullable HostSide getSide(int slot) {
      return slot == 2 ? sidesBySlot.get(0) : slot == 6 ? sidesBySlot.get(1) : null;
    }
  }
}
