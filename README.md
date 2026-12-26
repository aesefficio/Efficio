# Efficio

Efficio is a shared library mod for Aes Efficio projects. It provides cross-loader platform support and reusable rendering helpers for Dynamic Village, Create Interiors, and related mods.

## Targets

| Minecraft | Loader |
|---|---|
| 1.19.2 | Forge |
| 1.20.1 | Forge |
| 1.21.1 | NeoForge |
| 26.1 | Fabric |

## Rendering and blockstates

The `com.efficio.rendering.BlockStateJsonBuilder` API is available on each target version. It builds version-neutral blockstate JSON, including directional variants and axis-oriented models, so a content mod can use the same blockstate definition across the supported loaders. It has no SDK or loader dependencies.

For example, a directional block's four variants can be derived from one north-facing model:

```java
String blockstate = BlockStateJsonBuilder.create()
	.horizontalFacing("facing", BlockStateJsonBuilder.Model.of("efficio:block/example"))
	.build();
```

## Limited telemetry

Efficio sends an anonymous heartbeat every five minutes to:

`https://efficio-core-telemetry.lev-s-cloudflare.workers.dev/api/heartbeat`

Only these values are sent:

- Random persistent anonymous UUID
- Minecraft version
- Modloader
- Presence of `interiors`, `bellsandwhistles`, and `dynamicvillage`

No usernames, IP-derived identifiers, OS details, world names, or server addresses are included in the mod payload.

Disable telemetry with:

```text
-Defficio.core.telemetry=false
```

Or set `EFFICIO_CORE_TELEMETRY=false`.

Override the endpoint with:

```text
-Defficio.core.telemetry.endpoint=https://your-worker.example/api/heartbeat
```

Or set `EFFICIO_CORE_TELEMETRY_ENDPOINT`.

Telemetry statistics:

- `https://efficio-core-telemetry.lev-s-cloudflare.workers.dev/api/stats`

## Desktop SDK providers

No desktop earning SDKs or provider integrations are included in Efficio.

## Build

Use JDK 21 or newer. Minecraft 26.1 is configured for Java 25:

```bat
cd C:\Users\a0ax\AesEfficioCore
.\gradlew.bat build
```

JARs are written to:

- `versions/1.19.2/build/libs`
- `versions/1.20.1/build/libs`
- `versions/1.21.1/build/libs`
- `versions/26.1/build/libs`

The Cloudflare Worker source is in `worker/`.
