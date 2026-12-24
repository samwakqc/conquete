package tc.oc.pgm.spawns.states;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import tc.oc.pgm.api.match.event.MatchStartEvent;
import tc.oc.pgm.api.party.Competitor;
import tc.oc.pgm.api.player.MatchPlayer;
import tc.oc.pgm.events.PlayerChangePartyEvent;
import tc.oc.pgm.host.HostInfo;
import tc.oc.pgm.host.HostSide;
import tc.oc.pgm.host.HostTeams;
import tc.oc.pgm.host.MapPickerListener;
import tc.oc.pgm.host.TeamPickerListener;
import tc.oc.pgm.spawns.ObsTools;
import tc.oc.pgm.spawns.Spawn;
import tc.oc.pgm.spawns.SpawnMatchModule;
import tc.oc.pgm.spawns.events.ObserverKitApplyEvent;
import tc.oc.pgm.util.block.BlockVectors;
import tc.oc.pgm.util.material.Materials;

public class Observing extends State {

  private static final double VOID_HEIGHT = -64;

  private final boolean reset;
  private final boolean teleport;

  public Observing(MatchPlayer player, boolean reset, boolean teleport) {
    super(player);
    this.reset = reset;
    this.teleport = teleport;
    this.permission = new StatePermissions.Observer();
  }

  @Override
  public void enterState() {
    super.enterState();
    player.setDead(false);
    resetPlayer(smm, player, reset, teleport);
    player.setVisible(true);
    player.resetVisibility();
  }

  // Made static to allow for reuse
  public static void resetPlayer(
      SpawnMatchModule smm, MatchPlayer player, boolean reset, boolean teleport) {
    var bukkit = player.getBukkit();
    if (reset) player.reset();
    player.resetInteraction();

    boolean hostWaiting = HostInfo.isWaiting(player.getMatch());
    // Waiting on the host to /start: everyone stays in plain survival, not the usual creative
    // observer-fly, so the host lobby feels like a normal room to wait in. No damage/hunger
    // loss either way (see onEvent(EntityDamageEvent)/onEvent(FoodLevelChangeEvent) below).
    bukkit.setGameMode(hostWaiting ? GameMode.SURVIVAL : GameMode.CREATIVE);
    bukkit.setAllowFlight(!hostWaiting);

    Spawn spawn = smm.getDefaultSpawn();

    if (teleport || player.getBukkit().getLocation().getY() <= VOID_HEIGHT) {
      Location location = spawn.getSpawn(player);
      if (location != null) {
        PlayerRespawnEvent event = new PlayerRespawnEvent(player.getBukkit(), location, false);
        player.getMatch().callEvent(event);

        player.getBukkit().teleport(event.getRespawnLocation());
      }
    }

    if (reset) {
      if (HostInfo.isWaiting(player.getMatch())) {
        // Waiting for the host to pick a map and /start - no compass/edit wand. The host lobby
        // is a standalone system, not a real PGM match with real teams: team picking never goes
        // through PickerMatchModule here. Still fire ObserverKitApplyEvent for the generic
        // observer settings tool (diamond) - PickerMatchModule/AntiGriefListener both already
        // self-guard against HostInfo.isWaiting, so this can't leak their own items back in.
        if (HostInfo.isInLobby()) {
          // Still in the lobby: this is where sides get picked, via the host lobby's own item.
          player.getInventory().setItem(TeamPickerListener.TEAM_SLOT, TeamPickerListener.createItem(bukkit));

          // Put them on lop's own Red/Blue/Aucune team (purely so the native tablist's
          // per-team grid shows them under the right column) - Aucune by default until they
          // pick a side.
          HostSide side = HostInfo.getSide(bukkit.getName());
          HostTeams.assign(
              player.getMatch(), player, side == null ? HostTeams.NONE_TEAM_NAME : side.getDisplayName());

          if (bukkit.getName().equals(HostInfo.getHost())) {
            player.getInventory().setItem(MapPickerListener.BOOK_SLOT, MapPickerListener.createBook(bukkit));
          }
        } else {
          // Real map loaded - the side picked back in the lobby carries over and gets locked
          // in right away; nothing left to pick here, and the host's book goes with the lobby
          // (/start already committed to this map, no picking a different one anymore).
          lockInCarriedOverTeam(player, bukkit);
          player.getInventory().setItem(MapPickerListener.BOOK_SLOT, null);
        }

        player.getMatch().callEvent(new ObserverKitApplyEvent(player));
      } else if (HostInfo.getHost() != null && HostInfo.getSide(bukkit.getName()) != null) {
        // Mid-match reconnect: PGM already dropped them from their team on disconnect (see
        // PGMListener#dropItemsOnQuit's PlayerLeavePartyEvent) - put them straight back on it
        // instead of leaving them a plain observer. HostTeams.assign's setParty fires a
        // PlayerChangePartyEvent, which this state's own onEvent(PlayerChangePartyEvent) above
        // already turns into a Joining transition since the match is running by now.
        lockInCarriedOverTeam(player, bukkit);
      } else {
        // Give basic observer items
        player.getInventory().setItem(0, ObsTools.getTeleportTool(bukkit));

        if (ObsTools.canUseEditWand(bukkit)) {
          player.getInventory().setItem(1, ObsTools.getEditWand(bukkit));
        }

        // Let other modules give observer items
        player.getMatch().callEvent(new ObserverKitApplyEvent(player));

        // Apply observer spawn kit, if there is one
        spawn.applyKit(player);
      }
    }

    player.getBukkit().updateInventory();

    // The player is not standing on anything, turn their flying on
    if (bukkit.getAllowFlight()) {
      Block block = bukkit.getLocation().subtract(0, 0.1, 0).getBlock();
      if (block == null || !BlockVectors.isSupportive(block.getType())) {
        bukkit.setFlying(true);
      }
    }
  }

  private static void lockInCarriedOverTeam(MatchPlayer player, org.bukkit.entity.Player bukkit) {
    HostSide side = HostInfo.getSide(bukkit.getName());
    if (side == null) return;

    HostTeams.assign(player.getMatch(), player, side.getDisplayName());
  }

  @Override
  public void onEvent(MatchStartEvent event) {
    super.onEvent(event);
    if (player.isParticipating()) {
      transition(new Joining(player, 0, false));
    }
  }

  @Override
  public void onEvent(PlayerChangePartyEvent event) {
    if (event.getNewParty() instanceof Competitor && event.getMatch().isRunning()) {
      transition(new Joining(player, smm.getJoinPenalty(event), false));
    }
  }

  @Override
  public void onEvent(EntityDamageEvent event) {
    super.onEvent(event);
    event.setCancelled(true);
  }

  @Override
  public void onEvent(FoodLevelChangeEvent event) {
    super.onEvent(event);
    // Only matters while waiting on the host: that's the only time an Observing player is in
    // survival at all (see resetPlayer) - creative observers never lose food in the first place.
    if (HostInfo.isWaiting(player.getMatch())) event.setCancelled(true);
  }

  @Override
  public void onEvent(InventoryClickEvent event) {
    super.onEvent(event);

    var inv = event.getInventory();
    if (inv == null
        || !(inv instanceof PlayerInventory || inv.getType() == InventoryType.CRAFTING)
        || event.getCursor() == null) return;

    ItemStack item = event.getCursor();
    if (Materials.FORBIDDEN_OBSERVER_TYPES.matches(item)) {
      event.setCancelled(true);
    }
  }
}
