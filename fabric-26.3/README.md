# Fair Player Spectate — Fabric 26.3

Fabric port of Fair Player Spectate for Minecraft Java 26.3.

## Features

- **F7** toggles spectating.
- **Right Arrow** selects the next player.
- **Left Arrow** selects the previous player.
- `/privacy on` prevents other clients using this mod from spectating you.
- `/privacy off` allows spectating again.
- Privacy status is synchronized by the server to connected clients.
- Optional distance limit through the config file.

## Requirements

- Minecraft Java 26.3
- Fabric Loader 0.20.1 or newer
- Fabric API 0.166.2+26.3 or newer
- Java 25

## Configuration

On first launch, the mod creates `config/advancedspectate.properties`:

```properties
maxSpectateDistance=0.0
```

A value of `0.0` disables the distance limit. Positive values set the maximum distance in blocks.

## Build

Run:

```bash
./gradlew build
```

The mod JAR is created in `build/libs/`. The `sourcesJar` task also produces a source archive.

## Notes

Spectating changes only the local camera. Privacy is enforced by the mod's server-side state and synchronized to clients running Fair Player Spectate.
