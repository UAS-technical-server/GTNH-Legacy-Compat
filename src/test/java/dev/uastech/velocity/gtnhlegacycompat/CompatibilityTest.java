// SPDX-License-Identifier: GPL-3.0-only
package dev.uastech.velocity.gtnhlegacycompat;

import com.velocitypowered.api.network.ProtocolVersion;
import com.velocitypowered.proxy.protocol.MinecraftPacket;
import com.velocitypowered.proxy.protocol.ProtocolUtils;
import com.velocitypowered.proxy.protocol.StateRegistry;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

public final class CompatibilityTest {

  private CompatibilityTest() {}

  public static void main(String[] args) throws Exception {
    testJoinGameRoundTrip();
    testRegistryPatch();
    System.out.println("GTNH-Legacy-Compat verification passed");
  }

  private static void testJoinGameRoundTrip() {
    GtnhJoinGamePacket outbound = new GtnhJoinGamePacket();
    outbound.setEntityId(0x10203040);
    outbound.setGamemode(1);
    outbound.setIsHardcore(false);
    outbound.setDimension(-1);
    outbound.setDifficulty((short) 3);
    outbound.setMaxPlayers(16);
    outbound.setLevelType("rwg2_continents");
    outbound.setHodgepodgeDimensionId(1234);

    ByteBuf buffer = Unpooled.buffer();
    outbound.encode(
        buffer,
        ProtocolUtils.Direction.CLIENTBOUND,
        ProtocolVersion.MINECRAFT_1_7_6);

    GtnhJoinGamePacket inbound = new GtnhJoinGamePacket();
    inbound.decode(
        buffer,
        ProtocolUtils.Direction.CLIENTBOUND,
        ProtocolVersion.MINECRAFT_1_7_6);
    check(!buffer.isReadable(), "all encoded bytes were consumed");
    check(inbound.getEntityId() == 0x10203040, "entity id");
    check(inbound.getGamemode() == 1, "gamemode");
    check(!inbound.getIsHardcore(), "hardcore flag");
    check(inbound.getDimension() == -1, "vanilla dimension field");
    check(inbound.getDifficulty() == 3, "difficulty");
    check(inbound.getMaxPlayers() == 16, "max players");
    check("rwg2_continents".equals(inbound.getLevelType()), "level type");
    check(inbound.getHodgepodgeDimensionId() == 1234, "Hodgepodge trailing dimension");
    buffer.release();
  }

  private static void testRegistryPatch() throws Exception {
    JoinGameRegistryPatcher.install();
    MinecraftPacket packet =
        StateRegistry.PLAY
            .getProtocolRegistry(
                ProtocolUtils.Direction.CLIENTBOUND, ProtocolVersion.MINECRAFT_1_7_6)
            .createPacket(0x01);
    check(packet instanceof GtnhJoinGamePacket, "registry supplies patched JoinGame");
  }

  private static void check(boolean condition, String description) {
    if (!condition) {
      throw new AssertionError("failed: " + description);
    }
  }
}

