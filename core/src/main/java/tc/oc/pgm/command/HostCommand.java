package tc.oc.pgm.command;

import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;
import tc.oc.pgm.api.Permissions;
import tc.oc.pgm.host.HostInfo;
import tc.oc.pgm.host.HostTabList;

/** Set over RCON by the Velocity host-network proxy when it claims/releases this server. */
public final class HostCommand {

  @Command("sethost <name>")
  @CommandDescription("Mark this server as hosted by a player")
  @Permission(Permissions.START)
  public void setHost(@Argument("name") String name) {
    HostInfo.setHost(name);
  }

  @Command("clearhost")
  @CommandDescription("Clear this server's current host")
  @Permission(Permissions.START)
  public void clearHost() {
    HostInfo.clearHost();
    HostTabList.clear();
  }
}
