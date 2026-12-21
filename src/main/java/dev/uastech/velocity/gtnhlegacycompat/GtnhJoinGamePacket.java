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

  private int hodgepodgeDimensionId;

  public int getHodgepodgeDimensionId() {
    return hodgepodgeDimensionId;
  }

  public void setHodgepodgeDimensionId(int hodgepodgeDimensionId) {
    this.hodgepodgeDimensionId = hodgepodgeDimensionId;
  }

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
    super.decode(buf, direction, version);
    // Hodgepodge injects at TAIL and preserves the vanilla fields, then
    // appends the full four-byte dimension ID.
    if (buf.readableBytes() != Integer.BYTES) {
      throw new IllegalStateException(
          "GTNH JoinGame trailer must contain exactly one four-byte dimension ID");
    }
    hodgepodgeDimensionId = buf.readInt();
  }

  @Override
  public void encode(ByteBuf buf, ProtocolUtils.Direction direction, ProtocolVersion version) {
    if (!appliesTo(version)) {
      super.encode(buf, direction, version);
      return;
    }
    super.encode(buf, direction, version);
    buf.writeInt(hodgepodgeDimensionId);
  }
}

