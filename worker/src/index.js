export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    if (request.method === "OPTIONS") {
      return new Response(null, { headers: corsHeaders() });
    }

    if (url.pathname === "/api/heartbeat" && request.method === "POST") {
      if (!env.TELEMETRY_KV) return json({ error: "KV not configured" }, 500);

      let payload;
      try { payload = await request.json(); } catch { return json({ error: "invalid JSON" }, 400); }

      const minecraft = /^[0-9]+\.[0-9]+(?:\.[0-9]+)?$/.test(payload.minecraft || "") ? payload.minecraft : "unknown";
      const modloader = ["forge", "neoforge", "fabric"].includes(payload.modloader) ? payload.modloader : "unknown";
      const anonymousId = /^[a-f0-9-]{36}$/i.test(payload.anonymousId || "") ? payload.anonymousId : null;
      if (!anonymousId) return json({ error: "invalid anonymousId" }, 400);

      const aesMods = {
        interiors: payload.aesMods?.interiors === true,
        bellsandwhistles: payload.aesMods?.bellsandwhistles === true,
        dynamicvillage: payload.aesMods?.dynamicvillage === true
      };
      const record = { minecraft, modloader, aesMods, heartbeatAt: Date.now() };

      await env.TELEMETRY_KV.put(`active:${anonymousId}`, JSON.stringify(record), { expirationTtl: 900 });
      await env.TELEMETRY_KV.put(`heartbeats:${new Date().toISOString().slice(0, 10)}:${anonymousId}`, "1", { expirationTtl: 259200 });
      await incrementDaily(env, minecraft, modloader, aesMods);

      return json({ ok: true }, 200);
    }

    if (url.pathname === "/api/stats" && request.method === "GET") {
      if (!env.TELEMETRY_KV) return json({ error: "KV not configured" }, 500);
      const active = await env.TELEMETRY_KV.list({ prefix: "active:" });
      const values = await Promise.all(active.keys.map((key) => env.TELEMETRY_KV.get(key.name, "json")));
      const records = values.filter(Boolean);

      const stats = {
        onlineUsers: records.length,
        minecraft: countBy(records, (r) => r.minecraft),
        modloaders: countBy(records, (r) => r.modloader),
        aesMods: {
          interiors: records.filter((r) => r.aesMods.interiors).length,
          bellsandwhistles: records.filter((r) => r.aesMods.bellsandwhistles).length,
          dynamicvillage: records.filter((r) => r.aesMods.dynamicvillage).length
        },
        updatedAt: new Date().toISOString()
      };
      return json(stats, 200);
    }

    return json({ error: "not found" }, 404);
  }
};

async function incrementDaily(env, minecraft, modloader, aesMods) {
  const date = new Date().toISOString().slice(0, 10);
  const key = `stats:${date}`;
  const current = await env.TELEMETRY_KV.get(key, "json") || { date, sessions: 0, minecraft: {}, modloaders: {}, aesMods: { interiors: 0, bellsandwhistles: 0, dynamicvillage: 0 } };
  current.sessions += 1;
  current.minecraft[minecraft] = (current.minecraft[minecraft] || 0) + 1;
  current.modloaders[modloader] = (current.modloaders[modloader] || 0) + 1;
  for (const mod of ["interiors", "bellsandwhistles", "dynamicvillage"]) if (aesMods[mod]) current.aesMods[mod] += 1;
  await env.TELEMETRY_KV.put(key, JSON.stringify(current), { expirationTtl: 259200 });
}

function countBy(records, selector) {
  const result = {};
  for (const record of records) {
    const key = selector(record);
    result[key] = (result[key] || 0) + 1;
  }
  return result;
}

function corsHeaders() {
  return { "Access-Control-Allow-Origin": "*", "Access-Control-Allow-Headers": "Content-Type", "Access-Control-Allow-Methods": "POST, OPTIONS, GET" };
}

function json(value, status) {
  return new Response(JSON.stringify(value), { status, headers: { ...corsHeaders(), "Content-Type": "application/json", "Cache-Control": "no-store" } });
}
