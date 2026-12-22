package tc.oc.pgm.host;

import java.util.List;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import tc.oc.pgm.api.map.Gamemode;

/** Backs the gamemode-picker GUI the host's book opens first: which mode each slot represents. */
public class ModePickerHolder implements InventoryHolder {

  private final List<Gamemode> modesBySlot;
  private Inventory inventory;

  public ModePickerHolder(List<Gamemode> modesBySlot) {
    this.modesBySlot = modesBySlot;
  }

  public void setInventory(Inventory inventory) {
    this.inventory = inventory;
  }

  @Override
  public Inventory getInventory() {
    return inventory;
  }

  public Gamemode getMode(int slot) {
    return slot >= 0 && slot < modesBySlot.size() ? modesBySlot.get(slot) : null;
  }
}
