// Minimal XDvisuals presence relay. Node.js 20+, no third-party packages.
"use strict";

const http = require("node:http");
const crypto = require("node:crypto");

const PORT = Number(process.env.PORT || 8787);
const TTL_MS = 20_000;
const MAX_BODY_BYTES = 8 * 1024;
const rooms = new Map(); // room hash -> Map(UUID -> presence)
const requestsByIp = new Map();

function validRoom(value) {
  return typeof value === "string" && /^[a-f0-9]{64}$/.test(value);
}
function validUuid(value) {
  return typeof value === "string" &&
    /^[0-9a-f]{8}-[0-9a-f]{4}-[1-8][0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$/i.test(value);
}
function send(res, status, data) {
  res.writeHead(status, {
    "content-type": "application/json; charset=utf-8",
    "cache-control": "no-store",
    "access-control-allow-origin": "*",
    "access-control-allow-methods": "GET, POST, OPTIONS",
    "access-control-allow-headers": "content-type"
  });
  res.end(JSON.stringify(data));
}
function readJson(req) {
  return new Promise((resolve, reject) => {
    let body = "";
    req.on("data", chunk => {
      body += chunk;
      if (Buffer.byteLength(body) > MAX_BODY_BYTES) {
        reject(new Error("body too large"));
        req.destroy();
      }
    });
    req.on("end", () => {
      try { resolve(JSON.parse(body || "{}")); }
      catch { reject(new Error("invalid JSON")); }
    });
    req.on("error", reject);
  });
}
function prune(now = Date.now()) {
  for (const [room, players] of rooms) {
    for (const [uuid, player] of players) {
      if (now - player.seenAt > TTL_MS) players.delete(uuid);
    }
    if (players.size === 0) rooms.delete(room);
  }
}
setInterval(prune, 5_000).unref();

const server = http.createServer(async (req, res) => {
  if (req.method === "OPTIONS") return send(res, 204, {});
  const ip = req.socket.remoteAddress || "unknown";
  const now = Date.now();
  const recent = (requestsByIp.get(ip) || []).filter(t => now - t < 10_000);
  if (recent.length >= 60) return send(res, 429, { error: "rate limit" });
  recent.push(now);
  requestsByIp.set(ip, recent);

  const pathname = new URL(req.url, \`http://\${req.headers.host || "localhost"}\`).pathname.replace(/\/+$/, "") || "/";

  if (req.method === "GET" && pathname === "/health") {
    return send(res, 200, { ok: true, service: "XDvisuals presence" });
  }

  if (req.method === "POST" && req.url === "/v1/presence") {
    try {
      const body = await readJson(req);
      const { room, uuid, name } = body;
      if (!validRoom(room) || !validUuid(uuid) ||
          typeof name !== "string" || !/^[A-Za-z0-9_]{3,16}$/.test(name)) {
        return send(res, 400, { error: "invalid presence payload" });
      }
      let players = rooms.get(room);
      if (!players) rooms.set(room, players = new Map());
      players.set(uuid.toLowerCase(), { uuid: uuid.toLowerCase(), name, seenAt: now });
      prune(now);
      return send(res, 200, {
        players: Array.from(players.values(), p => ({ uuid: p.uuid, name: p.name }))
      });
    } catch (error) {
      return send(res, 400, { error: error.message });
    }
  }

  if (req.method === "POST" && req.url === "/v1/leave") {
    try {
      const body = await readJson(req);
      if (!validRoom(body.room) || !validUuid(body.uuid)) {
        return send(res, 400, { error: "invalid leave payload" });
      }
      rooms.get(body.room)?.delete(body.uuid.toLowerCase());
      prune(now);
      return send(res, 200, { ok: true });
    } catch (error) {
      return send(res, 400, { error: error.message });
    }
  }

  return send(res, 404, { error: "not found" });
});

server.listen(PORT, "0.0.0.0", () => {
  console.log(`XDvisuals presence relay listening on port ${PORT}`);
});
