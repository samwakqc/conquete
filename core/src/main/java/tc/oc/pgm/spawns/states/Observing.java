package tc.oc.pgm.spawns.states;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import tc.oc.pgm.api.PGM;
import tc.oc.pgm.api.match.Match;
import tc.oc.pgm.api.match.event.MatchStartEvent;
import tc.oc.pgm.api.party.Competitor;
import tc.oc.pgm.api.player.MatchPlayer;
import tc.oc.pgm.events.PlayerChangePartyEvent;
import tc.oc.pgm.host.HostInfo;
import tc.oc.pgm.host.MapPickerListener;
import tc.oc.pgm.spawns.ObsTools;
import tc.oc.pgm.spawns.Spawn;
import tc.oc.pgm.spawns.SpawnMatchModule;
import tc.oc.pgm.spawns.events.ObserverKitApplyEvent;
import tc.oc.pgm.teams.Team;
import tc.oc.pgm.teams.TeamMatchModule;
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
    bukkit.setGameMode(GameMode.CREATIVE);
    bukkit.setAllowFlight(true);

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
        // Waiting for the host to pick a map and /start - no compass/edit wand/other PGM
        // items anywhere in this phase.
        if ("lop".equals(player.getMatch().getMap().getBaseId())) {
          // Still on the placeholder: this is where teams get picked, via team selection
          // (PickerMatchModule, through this same event).
          player.getMatch().callEvent(new ObserverKitApplyEvent(player));
        } else {
          // Real map loaded - the team picked back on "lop" carries over and gets locked in
          // right away; nothing left to pick here, so no kit at all.
          lockInCarriedOverTeam(player, bukkit);
        }

        if (bukkit.getName().equals(HostInfo.getHost())) {
          player.getInventory().setItem(MapPickerListener.BOOK_SLOT, MapPickerListener.createBook(bukkit));
        }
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

  // Forcing the party here, synchronously, re-enters the player's own state machine while it's
  // still mid-transition into this state - so defer it a tick instead.
  private static void lockInCarriedOverTeam(MatchPlayer player, org.bukkit.entity.Player bukkit) {
    String teamName = HostInfo.getPendingTeam(bukkit.getName());
    if (teamName == null) return;

    Match match = player.getMatch();
    Bukkit.getScheduler().runTask(PGM.get(), () -> {
      MatchPlayer mp = match.getPlayer(bukkit);
      TeamMatchModule tmm = match.getModule(TeamMatchModule.class);
      if (mp == null || tmm == null) return;

      for (Team team : tmm.getTeams()) {
        if (team.getNameLegacy().equalsIgnoreCase(teamName)) {
          match.setParty(mp, team);
          break;
        }
      }
    });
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
