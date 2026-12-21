// SPDX-License-Identifier: GPL-3.0-only
package dev.uastech.velocity.gtnhlegacycompat;

import com.velocitypowered.api.network.ProtocolVersion;
import com.velocitypowered.proxy.protocol.ProtocolUtils;
import com.velocitypowered.proxy.protocol.packet.JoinGamePacket;
import io.netty.buffer.ByteBuf;

/**
 * 1.7.10 JoinGame codec compatible with Hodgepodge's
 * MixinS01PacketJoinGame_FixDimensionID, which stores dimension as an int.
 */
public final class GtnhJoinGamePacket extends JoinGamePacket {

  static boolean appliesTo(ProtocolVersion version) {
    // Protocol 5 covers 1.7.6 through 1.7.10. This plugin is installed only
    // on the dedicated GTNH proxy.
    return version == ProtocolVersion.MINECRAFT_1_7_6;
  }

  @Override
  public void decode(ByteBuf buf, ProtocolUtils.Direction direction, ProtocolVersion version) {
    if (!appliesTo(version)) {
      super.decode(buf, direction, version);
      return;
    }

    setEntityId(buf.readInt());
    int gamemode = buf.readUnsignedByte();
    setIsHardcore((gamemode & 0x08) != 0);
    setGamemode(gamemode & ~0x08);
    // Hodgepodge writes this vanilla byte field as a four-byte int.
    setDimension(buf.readInt());
    setDifficulty((short) buf.readUnsignedByte());
    setMaxPlayers(buf.readUnsignedByte());
    setLevelType(ProtocolUtils.readString(buf, 16));
  }

  @Override
  public void encode(ByteBuf buf, ProtocolUtils.Direction direction, ProtocolVersion version) {
    if (!appliesTo(version)) {
      super.encode(buf, direction, version);
      return;
    }

    buf.writeInt(getEntityId());
    buf.writeByte(getIsHardcore() ? getGamemode() | 0x08 : getGamemode());
    buf.writeInt(getDimension());
    buf.writeByte(getDifficulty());
    buf.writeByte(getMaxPlayers());
    ProtocolUtils.writeString(buf, getLevelType());
  }
}

