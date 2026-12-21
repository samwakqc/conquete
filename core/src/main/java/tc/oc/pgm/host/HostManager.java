package tc.oc.pgm.host;

import static tc.oc.pgm.util.text.TextException.exception;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/** Tracks every in-progress {@link HostSession}, keyed by the hosting player's id. */
public class HostManager {

  // Safety bound on how many setup sessions (and eventually matches/worlds) can coexist.
  private static final int MAX_CONCURRENT_SESSIONS = 20;

  private final Map<UUID, HostSession> sessionsByHost = new ConcurrentHashMap<>();

  public @Nullable HostSession getSession(@NonNull UUID hostId) {
    return sessionsByHost.get(hostId);
  }

  public Collection<HostSession> getSessions() {
    return sessionsByHost.values();
  }

  /**
   * Starts a new {@link HostSession} for the given player.
   *
   * @throws tc.oc.pgm.util.text.TextException if the player already has a session, or the server is
   *     already at capacity.
   */
  public HostSession createSession(@NonNull UUID hostId) {
    if (sessionsByHost.containsKey(hostId)) {
      throw exception("host.alreadyHosting");
    }
    if (sessionsByHost.size() >= MAX_CONCURRENT_SESSIONS) {
      throw exception("host.atCapacity");
    }

    final HostSession session = new HostSession(hostId);
    sessionsByHost.put(hostId, session);
    return session;
  }

  public void removeSession(@NonNull UUID hostId) {
    sessionsByHost.remove(hostId);
  }
}
