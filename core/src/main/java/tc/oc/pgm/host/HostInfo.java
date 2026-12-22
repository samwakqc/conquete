package tc.oc.pgm.host;

import org.jspecify.annotations.Nullable;
import tc.oc.pgm.api.map.MapInfo;
import tc.oc.pgm.api.match.Match;
import tc.oc.pgm.api.match.MatchPhase;

/**
 * Tracks which player is currently "hosting" this server, set over RCON when the Velocity
 * host-network proxy claims this process for a player (see {@code /sethost}, {@code
 * /clearhost}). Not tied to any particular {@code Match} - it persists across map cycles for as
 * long as this host stays claimed.
 */
public final class HostInfo {

  private static volatile @Nullable String host;

  // The map the host picked from the book, before it's actually cycled to (that only
  // happens on the first /start) - shown on the scoreboard as "Map:" / "Mode de jeu:".
  private static volatile @Nullable MapInfo pendingMap;

  private HostInfo() {}

  public static void setHost(String name) {
    host = name;
  }

  public static void clearHost() {
    host = null;
    pendingMap = null;
  }

  public static @Nullable String getHost() {
    return host;
  }

  public static void setPendingMap(@Nullable MapInfo map) {
    pendingMap = map;
  }

  public static @Nullable MapInfo getPendingMap() {
    return pendingMap;
  }

  /**
   * True while this server is claimed and the host hasn't run {@code /start} yet - normal PGM
   * behavior (auto-start, etc.) is suspended during this phase. The instant {@code /start} queues
   * the countdown (phase moves to {@link MatchPhase#STARTING}), this flips false and PGM resumes
   * its usual flow for the rest of that match.
   */
  public static boolean isWaiting(Match match) {
    return host != null && match.getPhase() == MatchPhase.IDLE;
  }
}
