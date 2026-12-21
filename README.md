# GTNH Legacy Compat

Velocity 4.4.1 compatibility plugin for GTNH 1.7.10 servers that include
Hodgepodge 2.7.x dimension-ID fixes.

## Problem

Hodgepodge's `MixinS01PacketJoinGame_FixDimensionID` changes the Minecraft
1.7.10 `S01PacketJoinGame.dimension` field from one byte to a four-byte integer.
Velocity 4.4.1 decodes the pre-1.9.1 field as one byte, so the remaining fields
become misaligned and the backend connection is closed with:

```text
Packet sent for class ...JoinGamePacket was too big
```

The plugin replaces only the `PLAY / CLIENTBOUND / 0x01` codec for protocol 5
(Minecraft 1.7.6 through 1.7.10). It writes and reads the GTNH dimension field
as an integer while leaving every other Velocity packet untouched.

## Compatibility

- Velocity: **4.4.1-1 only**.
- Minecraft: 1.7.10 / protocol 5, GTNH with Hodgepodge dimension IDs.
- Java: 25.
- Install this plugin only on the dedicated GTNH proxy. The modified protocol
  is not compatible with vanilla 1.7.10 servers.

Velocity exposes no public API for replacing a built-in packet codec. Version
0.1.0 therefore uses the pinned Velocity 4.4.1 internal packet registry. The
build verifies that the expected registry fields exist and fails closed if the
layout changes.

## Build

```bash
./build.sh
```

The script downloads the pinned Velocity 4.4.1 server JAR, verifies its
SHA-256, compiles with JDK 25, builds the plugin JAR, and runs protocol and
registry checks. Set `VELOCITY_JAR=/path/to/velocity-4.4.1-1.jar` to reuse an
existing verified copy.

Output:

```text
build/GTNH-Legacy-Compat-0.1.0.jar
```

## Install

Place the JAR in Velocity's `plugins/` directory and restart Velocity. The
startup log must contain:

```text
[gtnh-legacy-compat] Patched 1.7.10 JoinGame dimension field to Hodgepodge four-byte integer format
```

## Security and scope

The plugin does not parse chat, commands, credentials, NEB frames, or Forge
handshake payloads. It implements only the documented Hodgepodge `JoinGame`
field width difference for protocol 5.

