package tc.oc.pgm.platform.sportpaper.packets;

import static net.minecraft.server.v1_8_R3.PacketPlayOutPlayerInfo.EnumPlayerInfoAction.ADD_PLAYER;
import static net.minecraft.server.v1_8_R3.PacketPlayOutPlayerInfo.EnumPlayerInfoAction.REMOVE_PLAYER;
import static net.minecraft.server.v1_8_R3.PacketPlayOutPlayerInfo.EnumPlayerInfoAction.UPDATE_DISPLAY_NAME;
import static net.minecraft.server.v1_8_R3.PacketPlayOutPlayerInfo.EnumPlayerInfoAction.UPDATE_LATENCY;
import static tc.oc.pgm.util.platform.Supports.Variant.SPORTPAPER;
import static tc.oc.pgm.util.platform.Supports.Variant.PANDASPIGOT;

import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import net.kyori.adventure.platform.bukkit.MinecraftComponentSerializer;
import net.kyori.adventure.text.Component;
import net.minecraft.server.v1_8_R3.DataWatcher;
import net.minecraft.server.v1_8_R3.EntityPlayer;
import net.minecraft.server.v1_8_R3.IChatBaseComponent;
import net.minecraft.server.v1_8_R3.PacketPlayOutNamedEntitySpawn;
import net.minecraft.server.v1_8_R3.PacketPlayOutPlayerInfo;
import net.minecraft.server.v1_8_R3.PacketPlayOutPlayerListHeaderFooter;
import net.minecraft.server.v1_8_R3.PacketPlayOutScoreboardTeam;
import net.minecraft.server.v1_8_R3.ScoreboardTeamBase;
import net.minecraft.server.v1_8_R3.WorldSettings;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.NameTagVisibility;
import org.jspecify.annotations.Nullable;
import tc.oc.pgm.platform.sportpaper.utils.Skins;
import tc.oc.pgm.util.nms.EnumPlayerInfoAction;
import tc.oc.pgm.util.nms.packets.Packet;
import tc.oc.pgm.util.nms.packets.TabPackets;
import tc.oc.pgm.util.platform.Supports;
import tc.oc.pgm.util.skin.Skin;

@Supports(SPORTPAPER)
@Supports(PANDASPIGOT)
public class SpTabPackets implements TabPackets, PacketSender {

  private static final MinecraftComponentSerializer SERIALIZER = MinecraftComponentSerializer.get();

  // SportPaper and PandaSpigot both keep these private on this one packet (unlike the others
  // this class writes fields on directly), so they're set through reflection instead.
  private static final Field HEADER_FOOTER_HEADER;
  private static final Field HEADER_FOOTER_FOOTER;

  // PandaSpigot keeps every field of PacketPlayOutScoreboardTeam private too (SportPaper leaves
  // them package-visible), so these also go through reflection.
  private static final Field TEAM_NAME;
  private static final Field TEAM_DISPLAY_NAME;
  private static final Field TEAM_PREFIX;
  private static final Field TEAM_SUFFIX;
  private static final Field TEAM_NAME_TAG_VISIBILITY;
  private static final Field TEAM_PLAYERS;
  private static final Field TEAM_METHOD;
  private static final Field TEAM_FLAGS;

  // Same story for PacketPlayOutPlayerInfo's entry list.
  private static final Field PLAYER_INFO_DATA;

  static {
    try {
      HEADER_FOOTER_HEADER = PacketPlayOutPlayerListHeaderFooter.class.getDeclaredField("a");
      HEADER_FOOTER_HEADER.setAccessible(true);
      HEADER_FOOTER_FOOTER = PacketPlayOutPlayerListHeaderFooter.class.getDeclaredField("b");
      HEADER_FOOTER_FOOTER.setAccessible(true);

      TEAM_NAME = PacketPlayOutScoreboardTeam.class.getDeclaredField("a");
      TEAM_NAME.setAccessible(true);
      TEAM_DISPLAY_NAME = PacketPlayOutScoreboardTeam.class.getDeclaredField("b");
      TEAM_DISPLAY_NAME.setAccessible(true);
      TEAM_PREFIX = PacketPlayOutScoreboardTeam.class.getDeclaredField("c");
      TEAM_PREFIX.setAccessible(true);
      TEAM_SUFFIX = PacketPlayOutScoreboardTeam.class.getDeclaredField("d");
      TEAM_SUFFIX.setAccessible(true);
      TEAM_NAME_TAG_VISIBILITY = PacketPlayOutScoreboardTeam.class.getDeclaredField("e");
      TEAM_NAME_TAG_VISIBILITY.setAccessible(true);
      TEAM_PLAYERS = PacketPlayOutScoreboardTeam.class.getDeclaredField("g");
      TEAM_PLAYERS.setAccessible(true);
      TEAM_METHOD = PacketPlayOutScoreboardTeam.class.getDeclaredField("h");
      TEAM_METHOD.setAccessible(true);
      TEAM_FLAGS = PacketPlayOutScoreboardTeam.class.getDeclaredField("i");
      TEAM_FLAGS.setAccessible(true);

      PLAYER_INFO_DATA = PacketPlayOutPlayerInfo.class.getDeclaredField("b");
      PLAYER_INFO_DATA.setAccessible(true);
    } catch (ReflectiveOperationException e) {
      throw new ExceptionInInitializerError(e);
    }
  }

  @Override
  public PlayerInfo createPlayerInfoPacket(EnumPlayerInfoAction action) {
    return new SpPlayerInfo(new PacketPlayOutPlayerInfo(toNmsAction(action)));
  }

  @Override
  public Packet spawnPlayerPacket(int entityId, UUID uuid, Location location, Player player) {
    DataWatcher dataWatcher = copyDataWatcher(player);
    return new SpPacket<>(new PacketPlayOutNamedEntitySpawn(
        entityId,
        uuid,
        location.getX(),
        location.getY(),
        location.getZ(),
        (byte) location.getYaw(),
        (byte) location.getPitch(),
        CraftItemStack.asNMSCopy(null),
        dataWatcher));
  }

  @Override
  public Packet headerFooterPacket(Component header, Component footer) {
    PacketPlayOutPlayerListHeaderFooter packet = new PacketPlayOutPlayerListHeaderFooter();
    try {
      HEADER_FOOTER_HEADER.set(packet, SERIALIZER.serialize(header));
      HEADER_FOOTER_FOOTER.set(packet, SERIALIZER.serialize(footer));
    } catch (IllegalAccessException e) {
      throw new RuntimeException(e);
    }
    return new SpPacket<>(packet);
  }

  @Override
  public Packet teamPacket(
      TeamPacketOperation operation,
      String name,
      String displayName,
      String prefix,
      String suffix,
      boolean friendlyFire,
      boolean seeFriendlyInvisibles,
      NameTagVisibility nameTagVisibility,
      Collection<String> players) {
    PacketPlayOutScoreboardTeam packet = new PacketPlayOutScoreboardTeam();
    int flags = 0;
    if (friendlyFire) {
      flags |= 1;
    }
    if (seeFriendlyInvisibles) {
      flags |= 2;
    }
    try {
      TEAM_NAME.set(packet, name);
      TEAM_DISPLAY_NAME.set(packet, displayName);
      TEAM_PREFIX.set(packet, prefix);
      TEAM_SUFFIX.set(packet, suffix);
      TEAM_NAME_TAG_VISIBILITY.set(
          packet,
          nameTagVisibility == null
              ? null
              // CraftTeam.bukkitToNotch does the same lookup but CraftTeam is package-private on
              // PandaSpigot - Bukkit's and NMS's enum constant names match 1:1, so skip it.
              : ScoreboardTeamBase.EnumNameTagVisibility.valueOf(nameTagVisibility.name()).e);
      // TEAM_COLOR (field "f") intentionally left unset, same as before
      TEAM_PLAYERS.set(packet, players == null ? Lists.newArrayList() : players);
      TEAM_METHOD.set(packet, operation.ordinal());
      TEAM_FLAGS.set(packet, flags);
    } catch (IllegalAccessException e) {
      throw new RuntimeException(e);
    }

    return new SpPacket<>(packet);
  }

  @Override
  public void removeAndAddAllTabPlayers(Player viewer) {
    List<EntityPlayer> players = new ArrayList<>();
    for (Player player : Bukkit.getOnlinePlayers()) {
      if (viewer.canSee(player) || player == viewer)
        players.add(((CraftPlayer) player).getHandle());
    }

    send(new PacketPlayOutPlayerInfo(REMOVE_PLAYER, players), viewer);
    send(new PacketPlayOutPlayerInfo(ADD_PLAYER, players), viewer);
  }

  private static PacketPlayOutPlayerInfo.EnumPlayerInfoAction toNmsAction(
      EnumPlayerInfoAction action) {
    return switch (action) {
      case ADD_PLAYER -> ADD_PLAYER;
      case UPDATE_LATENCY -> UPDATE_LATENCY;
      case UPDATE_DISPLAY_NAME -> UPDATE_DISPLAY_NAME;
      case REMOVE_PLAYER -> REMOVE_PLAYER;
    };
  }

  private static DataWatcher copyDataWatcher(Player player) {
    DataWatcher original = ((CraftPlayer) player).getHandle().getDataWatcher();
    List<DataWatcher.WatchableObject> values = original.c();
    DataWatcher copy = new DataWatcher(null);
    for (DataWatcher.WatchableObject value : values) {
      copy.a(value.a(), value.b());
    }
    return copy;
  }

  @SuppressWarnings("UnstableApiUsage")
  class SpPlayerInfo extends SpPacket<PacketPlayOutPlayerInfo> implements PlayerInfo {
    private static final MinecraftComponentSerializer SERIALIZER =
        MinecraftComponentSerializer.get();

    public SpPlayerInfo(PacketPlayOutPlayerInfo packet) {
      super(packet);
    }

    @Override
    public void addPlayerInfo(
        UUID uuid, String name, int ping, @Nullable Skin skin, @Nullable Component displayName) {
      GameProfile profile = new GameProfile(uuid, name);
      if (skin != null) Skins.toProfile(profile, skin);

      var nmsComponent =
          displayName == null ? null : (IChatBaseComponent) SERIALIZER.serialize(displayName);

      entries().add(packet
      .new PlayerInfoData(profile, ping, WorldSettings.EnumGamemode.SURVIVAL, nmsComponent));
    }

    @Override
    public boolean isNotEmpty() {
      return !entries().isEmpty();
    }

    @SuppressWarnings("unchecked")
    private List<PacketPlayOutPlayerInfo.PlayerInfoData> entries() {
      try {
        return (List<PacketPlayOutPlayerInfo.PlayerInfoData>) PLAYER_INFO_DATA.get(packet);
      } catch (IllegalAccessException e) {
        throw new RuntimeException(e);
      }
    }
  }
}
