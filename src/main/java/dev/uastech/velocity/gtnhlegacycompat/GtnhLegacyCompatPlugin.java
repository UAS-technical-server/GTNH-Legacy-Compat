// SPDX-License-Identifier: GPL-3.0-only
package dev.uastech.velocity.gtnhlegacycompat;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Plugin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Plugin(
    id = "gtnh-legacy-compat",
    name = "GTNH Legacy Compat",
    version = "0.1.1",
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
}

