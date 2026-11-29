package xdvisuals.player;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.HexFormat;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONObject;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;

/**
 * Shares XDvisuals presence with other clients through the optional XDvisuals
 * presence service. The service URL is configured in config/xdvisuals-network.properties.
 */
public final class XDvisualsPlayerTracker {
    private static final Logger LOGGER = LogManager.getLogger("XDvisualsPlayerTracker");
    private static final XDvisualsPlayerTracker INSTANCE = new XDvisualsPlayerTracker();
    private static final long HEARTBEAT_INTERVAL_MS = 5_000L;
    private static final String DEFAULT_SERVICE_URL = "https://xdvisuals-2.onrender.com";
    private static final Set<String> PRESENT_PLAYERS = ConcurrentHashMap.newKeySet();

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(4))
            .version(HttpClient.Version.HTTP_1_1)
            .build();
    private final AtomicBoolean requestInFlight = new AtomicBoolean(false);

    private volatile URI serviceBase;
    private volatile String lastRoom;
    private volatile long lastHeartbeat;
    private volatile boolean initialized;

    private XDvisualsPlayerTracker() {}

    public static XDvisualsPlayerTracker get() {
        return INSTANCE;
    }

    public void init() {
        if (initialized) return;
        initialized = true;
        loadConfiguration();

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            lastRoom = null;
            lastHeartbeat = 0L;
            PRESENT_PLAYERS.clear();
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            lastRoom = null;
            lastHeartbeat = 0L;
            PRESENT_PLAYERS.clear();
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (serviceBase == null || client.player == null || client.getNetworkHandler() == null) {
                PRESENT_PLAYERS.clear();
                return;
            }

            ServerInfo server = client.getCurrentServerEntry();
            if (server == null || server.address == null || server.address.isBlank()) {
                PRESENT_PLAYERS.clear();
                return;
            }

            long now = System.currentTimeMillis();
            if (now - lastHeartbeat < HEARTBEAT_INTERVAL_MS || !requestInFlight.compareAndSet(false, true)) {
                return;
            }

            String room = hashServerAddress(server.address);
            UUID uuid = client.player.getUuid();
            String name = client.player.getGameProfile().getName();
            lastHeartbeat = now;
            lastRoom = room;
            sendHeartbeat(room, uuid, name);
        });
        LOGGER.info("[XDvisuals] Presence service {}", serviceBase == null ? "disabled (URL not configured)" : "configured");
    }

    public boolean has(String playerName) {
        return playerName != null && PRESENT_PLAYERS.contains(playerName.toLowerCase(java.util.Locale.ROOT));
    }

    private void loadConfiguration() {
        Path config = FabricLoader.getInstance().getConfigDir().resolve("xdvisuals-network.properties");
        try {
            if (Files.notExists(config)) {
                Files.createDirectories(config.getParent());
                Files.writeString(config,
                        "# XDvisuals presence service URL. Example: https://presence.example.com\n"
                        + "# Leave empty to disable cross-client TAB icons.\n"
                        + "service_url=\n",
                        StandardCharsets.UTF_8);
            }
            java.util.Properties properties = new java.util.Properties();
            try (var reader = Files.newBufferedReader(config, StandardCharsets.UTF_8)) {
                properties.load(reader);
            }
            String configured = properties.getProperty("service_url", DEFAULT_SERVICE_URL).trim();
            if (configured.isEmpty()) configured = DEFAULT_SERVICE_URL;
            if (!configured.isEmpty()) {
                URI uri = URI.create(configured.endsWith("/") ? configured : configured + "/");
                if (!"https".equalsIgnoreCase(uri.getScheme()) && !"http".equalsIgnoreCase(uri.getScheme())) {
                    throw new IllegalArgumentException("service_url must use HTTP or HTTPS");
                }
                serviceBase = uri;
            }
        } catch (Exception exception) {
            serviceBase = null;
            LOGGER.error("[XDvisuals] Could not load presence service configuration", exception);
        }
    }

    private void sendHeartbeat(String room, UUID uuid, String name) {
        JSONObject payload = new JSONObject()
                .put("room", room)
                .put("uuid", uuid.toString())
                .put("name", name);

        HttpRequest request = HttpRequest.newBuilder(serviceBase.resolve("v1/presence"))
                .timeout(Duration.ofSeconds(6))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                .build();

        http.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() != 200) {
                        throw new IllegalStateException("Presence service returned HTTP " + response.statusCode());
                    }
                    JSONObject json = new JSONObject(response.body());
                    JSONArray players = json.optJSONArray("players");
                    Set<String> fresh = ConcurrentHashMap.newKeySet();
                    if (players != null) {
                        for (int i = 0; i < players.length(); i++) {
                            JSONObject player = players.optJSONObject(i);
                            if (player == null) continue;
                            String playerName = player.optString("name", "").trim();
                            if (!playerName.isEmpty()) fresh.add(playerName.toLowerCase(java.util.Locale.ROOT));
                        }
                    }
                    PRESENT_PLAYERS.clear();
                    PRESENT_PLAYERS.addAll(fresh);
                    return null;
                })
                .exceptionally(error -> {
                    LOGGER.debug("[XDvisuals] Presence request failed: {}", error.toString());
                    return null;
                })
                .whenComplete((ignored, error) -> requestInFlight.set(false));
    }

    private static String hashServerAddress(String address) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(address.trim().toLowerCase(java.util.Locale.ROOT).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }
}
