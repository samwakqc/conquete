package tc.oc.pgm.platform.sportpaper.inventory;

import static tc.oc.pgm.util.platform.Supports.Variant.PANDASPIGOT;

import tc.oc.pgm.util.inventory.tag.ItemTag;
import tc.oc.pgm.util.platform.Supports;

@Supports(PANDASPIGOT)
public class PandaItemTagFactory implements ItemTag.Factory {
  @Override
  public ItemTag<String> newString(String key) {
    return new PandaItemTag<>(key, SpItemTag.Codec.STRING);
  }

  @Override
  public ItemTag<Boolean> newBoolean(String key) {
    return new PandaItemTag<>(key, SpItemTag.Codec.BOOLEAN);
  }
}
