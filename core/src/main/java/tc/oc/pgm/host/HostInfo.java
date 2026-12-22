package tc.oc.pgm.host;

import org.jspecify.annotations.Nullable;
import tc.oc.pgm.api.match.Match;

/**
 * Tracks which player is currently "hosting" this server, set over RCON when the Velocity
 * host-network proxy claims this process for a player (see {@code /sethost}, {@code
 * /clearhost}). Not tied to any particular {@code Match} - it persists across map cycles for as
 * long as this host stays claimed.
 */
public final class HostInfo {

  private static volatile @Nullable String host;

  private HostInfo() {}

  public static void setHost(String name) {
    host = name;
  }

  public static void clearHost() {
    host = null;
  }

  public static @Nullable String getHost() {
    return host;
  }

  /** True while this server is claimed and waiting for its host to pick a map and /start. */
  public static boolean isWaiting(Match match) {
    return host != null && !match.isRunning() && !match.isFinished();
  }
}
