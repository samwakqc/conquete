package tc.oc.pgm.host;

import tc.oc.pgm.api.PGM;
import tc.oc.pgm.api.match.Match;
import tc.oc.pgm.tablist.MatchTabManager;
import tc.oc.pgm.util.tablist.DynamicTabEntry;
import tc.oc.pgm.util.tablist.TabEntry;

/**
 * PGM's own tablist renderer ({@code MatchTabManager}) repaints the header/footer/player-count
 * rows on almost every match event anyway - fighting it with a separate header/footer call
 * always lost that race. Instead, {@code MapTabEntry}/{@code AuthorTabEntry}/{@code
 * MatchFooterTabEntry}/{@code FreeForAllTabEntry} each render host-lobby content directly when
 * {@link HostInfo#isWaiting} is true. This just forces an immediate repaint of those rows right
 * when the host is claimed/released, instead of waiting for some unrelated event to mark them
 * dirty.
 */
public final class HostTabList {

  private HostTabList() {}

  public static void invalidate(Match match) {
    MatchTabManager manager = PGM.get().getMatchTabManager();
    if (manager == null) return;

    manager.getMapEntry(match).invalidate();
    manager.getFooterEntry(match).invalidate();
    manager.getFreeForAllEntry(match).invalidate();

    for (TabEntry entry : manager.getHeaderEntries(match)) {
      if (entry instanceof DynamicTabEntry dynamic) dynamic.invalidate();
    }
  }
}
