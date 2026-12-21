// SPDX-License-Identifier: GPL-3.0-only
package dev.uastech.velocity.gtnhlegacycompat;

import com.velocitypowered.api.network.ProtocolVersion;
import com.velocitypowered.proxy.protocol.MinecraftPacket;
import com.velocitypowered.proxy.protocol.ProtocolUtils;
import com.velocitypowered.proxy.protocol.StateRegistry;
import com.velocitypowered.proxy.protocol.packet.JoinGamePacket;
import io.netty.util.collection.IntObjectMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.lang.reflect.Field;
import java.util.function.Supplier;

final class JoinGameRegistryPatcher {

  private static final int JOIN_GAME_PACKET_ID = 0x01;

  private JoinGameRegistryPatcher() {}

  static void install() throws ReflectiveOperationException {
    StateRegistry.PacketRegistry.ProtocolRegistry registry =
        StateRegistry.PLAY.getProtocolRegistry(
            ProtocolUtils.Direction.CLIENTBOUND, ProtocolVersion.MINECRAFT_1_7_6);

    MinecraftPacket original = registry.createPacket(JOIN_GAME_PACKET_ID);
    if (!(original instanceof JoinGamePacket)) {
      throw new IllegalStateException(
          "Velocity PLAY/clientbound packet 0x01 is not JoinGamePacket: "
              + (original == null ? "null" : original.getClass().getName()));
    }

    @SuppressWarnings("unchecked")
    IntObjectMap<Supplier<? extends MinecraftPacket>> suppliers =
        (IntObjectMap<Supplier<? extends MinecraftPacket>>)
            getField(registry, "packetIdToSupplier").get(registry);
    @SuppressWarnings("unchecked")
    Object2IntMap<Class<? extends MinecraftPacket>> classes =
        (Object2IntMap<Class<? extends MinecraftPacket>>)
            getField(registry, "packetClassToId").get(registry);

    suppliers.put(JOIN_GAME_PACKET_ID, GtnhJoinGamePacket::new);
    classes.put(GtnhJoinGamePacket.class, JOIN_GAME_PACKET_ID);

    MinecraftPacket patched = registry.createPacket(JOIN_GAME_PACKET_ID);
    if (!(patched instanceof GtnhJoinGamePacket)) {
      throw new IllegalStateException("JoinGame registry patch did not take effect");
    }
    if (registry.getPacketId(patched) != JOIN_GAME_PACKET_ID) {
      throw new IllegalStateException("Patched JoinGame packet has no outbound packet ID");
    }
  }

  private static Field getField(Object owner, String name) throws NoSuchFieldException {
    Field field = owner.getClass().getDeclaredField(name);
    field.setAccessible(true);
    return field;
  }
}

