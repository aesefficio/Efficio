# Efficio Core Telemetry Worker

Receives anonymous heartbeats and returns aggregate online statistics.

## Privacy

- No usernames, IP data, or platform details are stored by the mod payload.
- The worker stores only Minecraft version, modloader, Aes Efficio mod presence, and an anonymous UUID.
- Active heartbeat keys expire after 15 minutes.
- Daily aggregate keys expire after 3 days.

## Deploy

```bat
cd C:\Users\a0ax\AesEfficioCore\worker
npm install
npx wrangler login
npx wrangler kv namespace create TELEMETRY_KV
```

Replace `REPLACE_WITH_KV_NAMESPACE_ID` in `wrangler.toml`, then:

```bat
npm run deploy
```

Set the deployed Worker URL as `efficio.core.telemetry.endpoint` or `EFFICIO_CORE_TELEMETRY_ENDPOINT` in the mod runtime.

## Endpoints

- `POST /api/heartbeat`
- `GET /api/stats`
