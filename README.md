# Efficio Core

Efficio Core is a mod that helps maintain cross-platform, cross-version, and cross-loader Minecraft mods for Aes Efficio projects.

## Targets

| Minecraft | Loader |
|---|---|
| 1.19.2 | Forge |
| 1.20.1 | Forge |
| 1.21.1 | NeoForge |

## Limited telemetry

Efficio Core sends an anonymous heartbeat every five minutes to:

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

The registry includes EarnFM FleetShare, IdlePay, and Honeygain as opt-in provider adapters. Official SDK artifacts and credentials must be supplied explicitly; no provider is started automatically.

## Build

Use JDK 21:

```bat
cd C:\Users\a0ax\AesEfficioCore
.\gradlew.bat build
```

JARs are written to:

- `versions/1.19.2/build/libs`
- `versions/1.20.1/build/libs`
- `versions/1.21.1/build/libs`

The Cloudflare Worker source is in `worker/`.
