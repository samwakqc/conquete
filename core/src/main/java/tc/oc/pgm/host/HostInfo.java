package tc.oc.pgm.host;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.jspecify.annotations.Nullable;
import tc.oc.pgm.api.map.MapInfo;
import tc.oc.pgm.api.match.Match;
import tc.oc.pgm.api.match.MatchPhase;

/**
 * Tracks which player is currently "hosting" this server, set over RCON when the Velocity
 * host-network proxy claims this process for a player (see {@code /sethost}, {@code
 * /clearhost}). Not tied to any particular {@code Match} - it persists across map cycles for as
 * long as this host stays claimed.
 *
 * <p>Also owns the host-lobby state itself: this is a standalone waiting room, not a real PGM
 * match with real teams - {@link #inLobby} and {@link #sides} are the source of truth for it, not
 * anything derived from the placeholder map.
 */
public final class HostInfo {

  private static volatile @Nullable String host;

  // True from the moment this server is claimed until the host's first /start cycles it onto
  // the real map. While true, Observing hands out the host lobby's own book + team-select item
  // instead of anything PGM would normally give.
  private static volatile boolean inLobby;

  // The map the host picked from the book, before it's actually cycled to (that only
  // happens on the first /start) - shown on the scoreboard as "Map:" / "Mode de jeu:".
  private static volatile @Nullable MapInfo pendingMap;

  // Side each player picked in the host lobby (username -> side). This is the host lobby's own
  // team state, independent of any PGM TeamMatchModule - carried over onto the real map's real
  // teams once /start cycles to it.
  private static final Map<String, HostSide> sides = new ConcurrentHashMap<>();

  // Set right when the lobby-exiting /start cycles to the real map, consumed once that map
  // finishes loading - tells HostAutoStartListener this is the one load it should lock in the
  // carried-over teams and begin the match for, instead of waiting on a second /start.
  private static volatile boolean pendingAutoStart;

  private HostInfo() {}

  public static void setHost(String name) {
    host = name;
    inLobby = true;
    pendingMap = null;
    sides.clear();
    pendingAutoStart = false;
  }

  public static void clearHost() {
    host = null;
    inLobby = false;
    pendingMap = null;
    sides.clear();
    pendingAutoStart = false;
  }

  public static @Nullable String getHost() {
    return host;
  }

  public static boolean isInLobby() {
    return host != null && inLobby;
  }

  /** Called once, right when the first /start cycles onto the real map. */
  public static void exitLobby() {
    inLobby = false;
  }

  public static void setPendingMap(@Nullable MapInfo map) {
    pendingMap = map;
  }

  public static @Nullable MapInfo getPendingMap() {
    return pendingMap;
  }

  public static void recordSide(String username, HostSide side) {
    sides.put(username, side);
  }

  public static void clearSide(String username) {
    sides.remove(username);
  }

  public static @Nullable HostSide getSide(String username) {
    return sides.get(username);
  }

  public static Map<String, HostSide> getSides() {
    return Map.copyOf(sides);
  }

  public static void markPendingAutoStart() {
    pendingAutoStart = true;
  }

  /** Returns whether an auto-start was pending, and clears the flag either way. */
  public static boolean consumePendingAutoStart() {
    boolean was = pendingAutoStart;
    pendingAutoStart = false;
    return was;
  }

  /**
   * True while this server is claimed and the host hasn't run the final {@code /start} yet -
   * normal PGM behavior (auto-start, etc.) is suspended during this whole phase, whether that's
   * still the host lobby or the real map loaded but not yet actually started. The instant
   * {@code /start} queues the real countdown (phase moves to {@link MatchPhase#STARTING}), this
   * flips false and PGM resumes its usual flow for the rest of that match.
   */
  public static boolean isWaiting(Match match) {
    return host != null && match.getPhase() == MatchPhase.IDLE;
  }
}
