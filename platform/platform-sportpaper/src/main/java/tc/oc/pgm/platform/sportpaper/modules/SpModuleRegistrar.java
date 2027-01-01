package tc.oc.pgm.platform.sportpaper.modules;

import static tc.oc.pgm.util.platform.Supports.Variant.SPORTPAPER;
import static tc.oc.pgm.util.platform.Supports.Variant.PANDASPIGOT;

import tc.oc.pgm.api.Modules;
import tc.oc.pgm.util.platform.Supports;

@Supports(SPORTPAPER)
@Supports(PANDASPIGOT)
public class SpModuleRegistrar implements Modules.ModuleRegistrar {
  @Override
  public void registerModules(Modules modules) {}
}
