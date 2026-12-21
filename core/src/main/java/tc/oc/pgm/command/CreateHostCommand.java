package tc.oc.pgm.command;

import static net.kyori.adventure.text.Component.translatable;

import net.kyori.adventure.text.format.NamedTextColor;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.CommandDescription;
import org.incendo.cloud.annotations.Permission;
import tc.oc.pgm.api.PGM;
import tc.oc.pgm.api.Permissions;
import tc.oc.pgm.api.player.MatchPlayer;
import tc.oc.pgm.util.Audience;

public final class CreateHostCommand {

  @Command("createhost")
  @CommandDescription("Create and configure your own match")
  @Permission(Permissions.HOST)
  public void createHost(Audience audience, MatchPlayer player) {
    PGM.get().getHostManager().createSession(player.getId());
    audience.sendMessage(translatable("host.created", NamedTextColor.GREEN));
  }
}
