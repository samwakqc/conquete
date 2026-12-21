package tc.oc.pgm.host;

import java.time.Instant;
import java.util.UUID;
import org.jspecify.annotations.NonNull;

/**
 * Tracks a match a player is currently setting up through {@code /createhost}, before it becomes a
 * real {@link tc.oc.pgm.api.match.Match}.
 */
public class HostSession {

  private final UUID hostId;
  private final Instant createdAt;

  public HostSession(@NonNull UUID hostId) {
    this.hostId = hostId;
    this.createdAt = Instant.now();
  }

  public UUID getHostId() {
    return hostId;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }
}
