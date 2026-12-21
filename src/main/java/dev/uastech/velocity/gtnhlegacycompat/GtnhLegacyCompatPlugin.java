// SPDX-License-Identifier: GPL-3.0-only
package dev.uastech.velocity.gtnhlegacycompat;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.player.PlayerChooseInitialServerEvent;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.network.ProtocolVersion;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.proxy.connection.ConnectionTypes;
import com.velocitypowered.proxy.connection.MinecraftConnection;
import com.velocitypowered.proxy.connection.client.ConnectedPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Plugin(
    id = "gtnh-legacy-compat",
    name = "GTNH Legacy Compat",
    version = "0.2.0",
    description = "JoinGame compatibility for GTNH 1.7.10 dimension IDs",
    authors = {"UAS technical server contributors"})
public final class GtnhLegacyCompatPlugin {

  private static final Logger LOGGER =
      LoggerFactory.getLogger(GtnhLegacyCompatPlugin.class);

  @Subscribe
  public void onProxyInitialize(ProxyInitializeEvent event) {
    try {
      JoinGameRegistryPatcher.install();
    } catch (ReflectiveOperationException | RuntimeException error) {
      throw new IllegalStateException(
          "Unsupported Velocity build; GTNH-Legacy-Compat requires Velocity 4.4.1", error);
    }
    LOGGER.info(
        "Patched 1.7.10 JoinGame dimension field to Hodgepodge four-byte integer format");
  }

  @Subscribe
  public void onChooseInitialServer(PlayerChooseInitialServerEvent event) {
    if (!(event.getPlayer() instanceof ConnectedPlayer player)
        || player.getProtocolVersion() != ProtocolVersion.MINECRAFT_1_7_6) {
      return;
    }

    MinecraftConnection connection = player.getConnection();
    Runnable markAsLegacyForge = () -> {
      if (connection.getProtocolVersion() == ProtocolVersion.MINECRAFT_1_7_6
          && connection.getType() == ConnectionTypes.UNDETERMINED_17) {
        // 1.7.10 Forge does not send the \0FML\0 handshake marker, so Velocity
        // leaves the connection as UNDETERMINED_17. LEGACY_FORGE uses the same
        // handshake phases but is recognized when selecting a safe server switch.
        connection.setType(ConnectionTypes.LEGACY_FORGE);
        LOGGER.info("Enabled safe legacy Forge server switching for 1.7.10 client");
      }
    };

    if (connection.eventLoop().inEventLoop()) {
      markAsLegacyForge.run();
    } else {
      connection.eventLoop().execute(markAsLegacyForge);
    }
  }
}

