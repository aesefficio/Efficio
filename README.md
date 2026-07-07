# Prism Mod Template

A multi-version Minecraft mod template powered by [Prism](https://github.com/Leclowndu93150/Prism).

## Versions included

| Minecraft | Mode | Loaders | Backend |
|-----------|------|---------|---------|
| 1.12.2 | Single-loader | Forge | RetroFuturaGradle (MCP) |
| 1.16.5 | Single-loader | Forge | ForgeGradle 6 (MCP) |
| 1.20.1 | Multi-loader | Fabric + Forge | Loom + moddev-gradle |
| 1.21.1 | Multi-loader | NeoForge + Forge | moddev-gradle + ForgeGradle 7 |
| 26.1 | Single-loader | Fabric | Loom (unobfuscated) |

This covers every loader backend Prism supports. Delete the versions you don't need, or add your own.

## Setup

1. Click "Use this template" on GitHub
2. Clone your new repository
3. Open in IntelliJ IDEA
4. Wait for Gradle sync to complete
5. Start coding

## Project structure

```
versions/
  1.12.2/                      single-loader (Forge, legacy)
    src/main/java/
    src/main/resources/
  1.16.5/                      single-loader (Forge, ForgeGradle 6)
    src/main/java/
    src/main/resources/
  1.20.1/                      multi-loader
    common/src/main/java/      shared code (vanilla MC)
    fabric/src/main/java/      Fabric-specific
    forge/src/main/java/       Forge-specific
  1.21.1/                      multi-loader
    common/src/main/java/      shared code
    neoforge/src/main/java/    NeoForge-specific
    lexforge/src/main/java/    Forge (FG7)-specific
  26.1/                        single-loader (Fabric)
    src/main/java/
    src/main/resources/
```

## Building

```bash
./gradlew build                    # build everything
./gradlew :1.20.1:fabric:build     # multi-loader target
./gradlew :1.16.5:build            # single-loader target
./gradlew :1.16.5:runClient        # run single-loader
```

## Loader reference

| DSL block | Loader | Versions |
|-----------|--------|----------|
| `fabric { }` | Fabric (Loom) | all |
| `forge { }` | Forge (moddev-gradle) | 1.20.2+ |
| `neoforge { }` | NeoForge (moddev-gradle) | 1.20.2+ |
| `lexForge { }` | Forge (ForgeGradle 7) | 1.17.1 – 1.20.1 |
| `forge16 { }` | Forge (ForgeGradle 6, MCP) | 1.16.5 |
| `legacyForge { }` | Forge (RetroFuturaGradle, MCP) | 1.7.10, 1.12.2 |

## Configuration

Edit `build.gradle.kts` to change mod metadata, loader versions, and dependencies. See the [Prism documentation](https://prism.leclowndu93150.dev) for the full DSL reference.

## License

MIT
