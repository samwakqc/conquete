package tc.oc.pgm.host;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;
import org.bukkit.Bukkit;
import tc.oc.pgm.api.PGM;

/**
 * The host's {@code /cancel} panic button - instead of just stopping the current countdown,
 * restarts the whole process. That's the only reliable way to actually clear every bit of host
 * state (teams, pending map, the match itself, HostInfo's own fields) in one shot, and leaves the
 * server back at its base, unclaimed state for Velocity's pool to hand out again.
 */
public final class HostRestartService {

  private HostRestartService() {}

  public static void restart() {
    // Registered before shutdown, not after - Bukkit#shutdown ends in the JVM exiting, so this
    // is the only point left to launch the next process from. By the time it actually runs, the
    // old process is far enough into teardown that the port is free for the new one to bind.
    Runtime.getRuntime()
        .addShutdownHook(
            new Thread(
                () -> {
                  try {
                    new ProcessBuilder("cmd", "/c", "run.bat")
                        .directory(new File(System.getProperty("user.dir")))
                        .redirectOutput(ProcessBuilder.Redirect.appendTo(new File("boot.log")))
                        .redirectErrorStream(true)
                        .start();
                  } catch (IOException e) {
                    PGM.get().getLogger().log(Level.SEVERE, "Failed to relaunch host server", e);
                  }
                }));

    Bukkit.getServer().shutdown();
  }
}
