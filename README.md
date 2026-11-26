# Fair Player Spectate

Fair Player Spectate is a Minecraft mod that lets players spectate other players using a local camera switch. This repository contains the original Forge 1.20.1 binary and reconstructed source ports for Fabric 26.3 and NeoForge 1.21.1.

## Downloads

| Loader | Minecraft | Mod JAR | Source archive |
|---|---:|---|---|
| Fabric | 26.3 | [Download](artifacts/Fair-Player-Spectate-Fabric-26.3-1.0.0.jar) | [Sources](artifacts/Fair-Player-Spectate-Fabric-26.3-1.0.0-sources.jar) |
| NeoForge | 1.21.1 | [Download](artifacts/Fair-Player-Spectate-NeoForge-1.21.1-1.0.0.jar) | [Sources](artifacts/Fair-Player-Spectate-NeoForge-1.21.1-1.0.0-sources.jar) |
| Forge (original) | 1.20.1 | [Original JAR](legacy/Forge-1.20.1/Fair-Player-Spectate-Forge-1.20.1-1.0.0.jar) | Not present in uploaded original |

Do not put a JAR into a different loader or Minecraft version.

## Supported builds

| Loader | Minecraft | Java | Project |
|---|---:|---:|---|
| Forge (original) | 1.20.1 | 17 | `legacy/Forge-1.20.1/` |
| Fabric | 26.3 | 25 | `fabric-26.3/` |
| NeoForge | 1.21.1 | 21 | `neoforge-1.21.1/` |

## Controls

- **F7** — Toggle spectating.
- **Right Arrow** — Next player.
- **Left Arrow** — Previous player.
- **/privacy on** — Hide yourself from Fair Player Spectate clients.
- **/privacy off** — Allow Fair Player Spectate clients to select you again.

The three key mappings can be changed under Minecraft's Controls settings.

## Privacy behavior

Privacy is stored on the server while the player is connected. The server synchronizes privacy changes and the current private-player list to clients using this mod. When a private player disconnects, their privacy entry is cleared.

This privacy feature only controls selection by Fair Player Spectate clients. It does not override vanilla spectator mode, server operator tools, or other mods.

## Configuration

Both ports create `config/advancedspectate.properties` on first launch:

```properties
maxSpectateDistance=0.0
```

- `0.0` — no distance limit (the original Forge default).
- Any positive number — maximum distance in blocks.
- Values are clamped to the range 0–1,000,000.

## Build from source

Use the Java version listed for each target.

Fabric 26.3:

```bash
cd fabric-26.3
./gradlew build
```

NeoForge 1.21.1:

```bash
cd neoforge-1.21.1
./gradlew build
```

The compiled JARs and source archives are written to each project's `build/libs/` folder. The `artifacts/` directory contains the verified builds included with this repository.

## Source layout

- `fabric-26.3/src/` — Fabric 26.3 implementation.
- `neoforge-1.21.1/src/` — NeoForge 1.21.1 implementation.
- `legacy/Forge-1.20.1/` — original uploaded Forge JAR.
- `artifacts/` — built JARs and source archives for both new ports.

The uploaded Forge JAR contained compiled classes but no source files. The Fabric and NeoForge implementations are reconstructed ports based on the bytecode and metadata of that original JAR.

## Build status

Both target projects compile successfully with their required Java versions. GitHub Actions also builds both ports on pushes and pull requests.

## License

MIT. See [LICENSE](LICENSE).
