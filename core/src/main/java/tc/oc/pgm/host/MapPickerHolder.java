package tc.oc.pgm.host;

import java.util.List;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import tc.oc.pgm.api.map.MapInfo;

/** Backs the map-picker GUI the host's book opens: which map each slot represents. */
public class MapPickerHolder implements InventoryHolder {

  private final List<MapInfo> mapsBySlot;
  private Inventory inventory;

  public MapPickerHolder(List<MapInfo> mapsBySlot) {
    this.mapsBySlot = mapsBySlot;
  }

  public void setInventory(Inventory inventory) {
    this.inventory = inventory;
  }

  @Override
  public Inventory getInventory() {
    return inventory;
  }

  public MapInfo getMap(int slot) {
    return slot >= 0 && slot < mapsBySlot.size() ? mapsBySlot.get(slot) : null;
  }
}
