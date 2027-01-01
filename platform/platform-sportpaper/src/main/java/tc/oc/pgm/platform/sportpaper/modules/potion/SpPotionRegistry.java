package tc.oc.pgm.platform.sportpaper.modules.potion;

import static tc.oc.pgm.util.platform.Supports.Variant.SPORTPAPER;
import static tc.oc.pgm.util.platform.Supports.Variant.PANDASPIGOT;

import org.jspecify.annotations.NullMarked;
import tc.oc.pgm.util.bukkit.PotionClassification;
import tc.oc.pgm.util.platform.Supports;

@NullMarked
@Supports(SPORTPAPER)
@Supports(PANDASPIGOT)
public class SpPotionRegistry extends PotionClassification.PotionRegistry {}
