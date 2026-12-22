package tc.oc.pgm.host;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import tc.oc.pgm.api.PGM;
import tc.oc.pgm.api.match.event.MatchFinishEvent;

/**
 * When a host-claimed match finishes, PGM's normal auto-cycle-to-a-random-next-map is suppressed
 * (see {@code CycleMatchModule.onMatchEnd}) - the host decides what happens next, not chance.
 * Stragglers get up to 2 minutes on the finished match's scoreboard before being forced back to
 * the lobby; once host-01 is empty, Velocity's own release logic resets it to "lop" and frees it
 * for the next claim.
 */
public class HostMatchEndListener implements Listener {

  private static final long IDLE_TICKS = 20L * 60 * 2; // 2 minutes

  @EventHandler
  public void onMatchFinish(MatchFinishEvent event) {
    String host = HostInfo.getHost();
    if (host == null) return;

    Bukkit.getScheduler()
        .runTaskLater(
            PGM.get(),
            () -> {
              // Already released, or re-claimed by someone else in the meantime.
              if (!host.equals(HostInfo.getHost())) return;
              for (Player player : Bukkit.getOnlinePlayers()) {
                sendToLobby(player);
              }
            },
            IDLE_TICKS);
  }

  private void sendToLobby(Player player) {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    DataOutputStream out = new DataOutputStream(bytes);
    try {
      out.writeUTF("Connect");
      out.writeUTF("lobby");
    } catch (IOException e) {
      return;
    }
    player.sendPluginMessage(PGM.get(), "BungeeCord", bytes.toByteArray());
  }
}
