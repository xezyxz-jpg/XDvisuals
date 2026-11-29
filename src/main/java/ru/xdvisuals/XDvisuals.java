package ru.xdvisuals;

import xdvisuals.config.LocalConfigManager;
import xdvisuals.gui.core.ClickGuiKeybind;
import xdvisuals.gui.core.ClickGuiScreen;
import xdvisuals.hud.core.HudServices;
import xdvisuals.module.ModuleManager;
import xdvisuals.player.XDvisualsPlayerTracker;
import xdvisuals.render.icons.XDvisualsIcons;
import xdvisuals.render.ShapeRenderer;
import xdvisuals.render.shader.DefaultShaders;
import xdvisuals.render.ShaderShapeRenderer;
import java.util.concurrent.ThreadFactory;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.gui.screen.Screen;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class XDvisuals
implements Runnable,
ThreadFactory,
ClientModInitializer {
    public static final String CLIENT_VERSION = "2.0.1";
    private static final String TELEGRAM_BOT_URL = "https://t.me/nativevm";
    private static final String TELEGRAM_CHANNEL_URL = "https://t.me/nativevm";
    public static final String CLIENT_NAME = "XDvisuals";
    private static final Logger LOGGER = LogManager.getLogger((String)"XDvisuals");
    private static final XDvisuals instance = new XDvisuals();
    private ShapeRenderer render;
    private Screen clickGui;
    private boolean init = false;

    public void onInitializeClient() {
        XDvisualsPlayerTracker.get().init();
        ClickGuiKeybind.register();
        ClientPlayConnectionEvents.DISCONNECT.register((clientPlayNetworkHandler, minecraftClient) -> {
            LOGGER.info("[XDvisuals] Disconnect — saving config");
            LocalConfigManager.get().flushSaveNow("disconnect");
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(minecraftClient -> {
            LOGGER.info("[XDvisuals] Client stop — saving config");
            LocalConfigManager.get().flushSaveNow("client-stop");
        });
        LOGGER.info("XDvisuals initialized");
    }

    public static String getBackendUrl() {
        return "https://t.me/nativevm";
    }

    public static String getDirectApiUrl() {
        return "https://t.me/nativevm";
    }

    public ShapeRenderer getRender() {
        int n = 110;
        return this.render;
    }

    public static String getMainUrl() {
        return "https://t.me/nativevm";
    }

    public static Logger getLOGGER() {
        return LOGGER;
    }

    public Screen getClickGui() {
        return this.clickGui;
    }

    @Override
    public void run() {
    }

    public static XDvisuals getInstance() {
        return instance;
    }

    public void init() {
        XDvisualsIcons.load();
        DefaultShaders.loadDefaultShaders();
        this.render = new ShaderShapeRenderer();
        HudServices.initialize();
        ModuleManager.init();
        LOGGER.info("[XDvisuals] Loading config (dir: {})", (Object)LocalConfigManager.get().configDirectory());
        try {
            LocalConfigManager.get().init();
            LOGGER.info("[XDvisuals] Config load finished");
        }
        catch (Exception exception) {
            LOGGER.warn("[XDvisuals] Config load failed", (Throwable)exception);
        }
        this.clickGui = new ClickGuiScreen();
        this.init = true;
        LOGGER.info("XDvisuals Java GUI initialized");
    }

    @Override
    public Thread newThread(Runnable runnable) {
        return null;
    }
}
