package tc.oc.pgm.platform.sportpaper.impl;

import static tc.oc.pgm.util.platform.Supports.Priority.HIGH;
import static tc.oc.pgm.util.platform.Supports.Variant.PANDASPIGOT;

import org.bukkit.event.Event;
import org.bukkit.event.EventException;
import tc.oc.pgm.util.platform.Supports;

/**
 * PandaSpigot lacks SportPaper's {@code Event.yield()} and the {@code EventException(Throwable,
 * Event)} constructor, so this falls back to the same no-op/degraded behavior {@link
 * tc.oc.pgm.util.bukkit.MiscUtils}'s default methods use on platforms without those extensions.
 */
@Supports(value = PANDASPIGOT, priority = HIGH)
public class PandaMiscUtil extends SpMiscUtil {
  @Override
  public boolean yield(Event event) {
    return false;
  }

  @Override
  public EventException createEventException(Throwable cause, Event event) {
    return new EventException(cause);
  }
}
