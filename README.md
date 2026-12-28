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

## Optional IdlePay connection sharing

Efficio includes IdlePay's desktop C SDK for Windows x64, macOS, Linux x64, and Linux ARM64. It uses the supplied native libraries through JNA. The Android AAR is not used: it depends on Android APIs and is not compatible with the desktop Minecraft JVM.

On the first client launch, a compact HUD toast appears at the top-right of the title screen without replacing or dimming the screen. It clearly explains that vetted business traffic may be routed through the user's connection, that Aes Efficio may earn while the device is online, that the user is not paid by this mod, and that IdlePay receives the public IP and basic device information. No sharing starts before the user agrees. Agree/disagree is saved in the config directory and the prompt is not repeated after a choice.

The SDK uses a 500 MB/day cap by default. Settings are in `config/efficio.properties`:

```properties
idlepay.enabled=true
idlepay.maxDailyMB=500
idlepay.consent=true
```

Set `idlepay.enabled=false` to stop sharing. The change is checked while the game runs; the SDK is stopped promptly. Consent can also be withdrawn by setting `idlepay.consent=false`. Re-enable sharing only by keeping `idlepay.enabled=true` and a saved affirmative consent. Set `idlepay.maxDailyMB=0` for no daily cap.

The build reads only the `ipsk_` IdlePay SDK key from the local, git-ignored `api keys.txt` and places that app key in the mod resource. IdlePay's docs describe this SDK key as an app identifier rather than a password. The key value is never printed by the build scripts or shown here. Keep `api keys.txt` private; the SDK key is extractable from a distributed mod JAR and should be revoked in IdlePay if abused.

IdlePay sharing is optional and runs only on the Minecraft client. It is not supported on servers, ARMv7 Linux, or Android. The bundled library/runtime size increases each desktop mod JAR substantially.

## Optional EarnFM FleetShare

The supplied self-contained FleetShare Java SDK is bundled in the Forge 1.19.2/1.20.1 and NeoForge 1.21.1 JARs. Its consent panel follows the IdlePay prompt and has a **Read more** button that displays the full consent wording used by `storeConsent`. The SDK records each grant/revocation with EarnFM before sharing can start; the supplier ID is included in consent metadata.

The EarnFM SDK requires an **EarnFM account API key** from the EarnFM dashboard. A Supplier ID is not a substitute for that API key. No FleetShare API key was present in the provided local keys file, so sharing remains unavailable until you add your account key to the runtime config:

```properties
# config/efficio-fleetshare.properties
fleetshare.apiKey=YOUR_EARNFM_ACCOUNT_API_KEY
fleetshare.enabled=true
```

Do not commit or share that config file. The key is read at runtime and is not embedded in the mod JAR. FleetShare remains off until the player presses **Enable** and EarnFM confirms the consent record. **Not now** records a revocation when the API key is configured; a pending revocation is retried when the key becomes available. Set `fleetshare.enabled=false` to stop sharing and revoke consent.

The integration uses the Supplier ID supplied for this integration: `f99eaad6-faae-497e-90b4-ced25d013e22`.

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
