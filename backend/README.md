# XDvisuals presence relay

This small relay lets XDvisuals clients discover other XDvisuals clients on the
same multiplayer server and display the XD icon in the TAB list.

## Run

Requires Node.js 20 or newer. No npm install is required.

```sh
PORT=8787 node server.js
```

Put the service behind HTTPS in production. The health endpoint is
`GET /health`.

## Configure the Minecraft client

After the relay is deployed, open:

`.minecraft/config/xdvisuals-network.properties`

Set:

```properties
service_url=https://YOUR-RELAY-HOST/
```

Restart Minecraft. Keep the trailing slash optional. An empty value disables
network presence and the client remains otherwise usable.

## Protocol

- `POST /v1/presence` with `{ "room": "<sha256>", "uuid": "<uuid>", "name": "<name>" }`
- Response: `{ "players": [{ "uuid": "...", "name": "..." }] }`
- Presence expires after 20 seconds without a heartbeat.

The client hashes the normalized server address locally before sending it;
the relay does not receive the raw Minecraft server address.

## Important limitations

This is an initial relay, not identity verification. A modified client can
claim another name or UUID. The relay only indicates that a client reported
XDvisuals presence; it cannot cryptographically prove a Minecraft account's
identity. Use HTTPS, firewall the service, and add authenticated account
verification before treating presence as trusted.
