package tc.oc.pgm.platform.sportpaper.inventory;

import net.minecraft.server.v1_8_R3.NBTBase;
import net.minecraft.server.v1_8_R3.NBTTagCompound;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;
import tc.oc.pgm.util.inventory.tag.ItemTag;

/**
 * Same idea as {@link SpItemTag}, but PandaSpigot made {@code CraftMetaItem} package-private, so
 * its "unhandled tags" map is no longer reachable from outside the craftbukkit package. This
 * round-trips the item through its raw NMS NBT tag compound instead, which stays public.
 */
public class PandaItemTag<T, N extends NBTBase> implements ItemTag<T> {
  private final String key;
  private final SpItemTag.Codec<T, N> type;

  PandaItemTag(String key, SpItemTag.Codec<T, N> type) {
    this.key = "PGM:" + key;
    this.type = type;
  }

  @Nullable
  @Override
  @SuppressWarnings("unchecked")
  public T get(ItemStack item) {
    var nms = CraftItemStack.asNMSCopy(item);
    if (nms == null || !nms.hasTag()) return null;
    var root = nms.getTag();
    if (!root.hasKey(key)) return null;

    return type.fromNbt().apply((N) root.get(key));
  }

  @Override
  public void set(ItemStack item, T value) {
    var nms = CraftItemStack.asNMSCopy(item);
    if (nms == null) return;

    NBTTagCompound root = nms.hasTag() ? nms.getTag() : new NBTTagCompound();
    root.set(key, type.toNbt().apply(value));
    nms.setTag(root);
    item.setItemMeta(CraftItemStack.asBukkitCopy(nms).getItemMeta());
  }

  @Override
  public void clear(ItemStack item) {
    var nms = CraftItemStack.asNMSCopy(item);
    if (nms == null || !nms.hasTag()) return;

    NBTTagCompound root = nms.getTag();
    if (!root.hasKey(key)) return;

    root.remove(key);
    nms.setTag(root);
    item.setItemMeta(CraftItemStack.asBukkitCopy(nms).getItemMeta());
  }
}
