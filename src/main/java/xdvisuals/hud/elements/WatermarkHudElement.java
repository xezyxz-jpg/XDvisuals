package xdvisuals.hud.elements;

import xdvisuals.hud.core.HudElement;
import xdvisuals.module.ModuleManager;
import xdvisuals.modules.hud.Watermark;
import xdvisuals.render.ShapeRenderer;
import xdvisuals.render.font.ClientFonts;
import xdvisuals.render.font.FontRenderer;
import xdvisuals.render.icons.XDvisualsIcons;
import java.awt.Color;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class WatermarkHudElement extends HudElement {
    private static final float WIDTH = 172.0f;
    private static final float HEIGHT = 32.0f;
    private static final float RADIUS = 16.0f;
    private boolean settingsBound;

    public WatermarkHudElement(float x, float y) {
        super(x, y);
    }

    private void bindSettings() {
        if (this.settingsBound) return;
        this.f().a(ModuleManager.WATERMARK);
        this.settingsBound = true;
    }

    private int ping() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.getNetworkHandler() == null) return 0;
        PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
        return entry == null ? 0 : Math.max(0, entry.getLatency());
    }

    private static Color alpha(Color color, float multiplier) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(),
                Math.max(0, Math.min(255, Math.round(color.getAlpha() * multiplier))));
    }

    @Override
    protected void a() {
        this.bindSettings();
        float scale = this.g() * (ModuleManager.WATERMARK.k() ? ModuleManager.WATERMARK.scale.get() : 1.0f);
        this.d = WIDTH * scale;
        this.e = HEIGHT * scale;
    }

    @Override
    public void a(MatrixStack matrices, ShapeRenderer shapes, float mouseX, float mouseY) {
        MinecraftClient client = this.a;
        if (client.player == null) return;

        this.a();
        Watermark module = ModuleManager.WATERMARK;
        float scale = this.g() * (module.k() ? module.scale.get() : 1.0f);
        float x = this.b;
        float y = this.c;
        float w = WIDTH * scale;
        float h = HEIGHT * scale;

        // Match the supplied compact blue capsule, including its thin pale outline.
        Color bg = new Color(34, 67, 94, 245);
        Color edge = new Color(125, 177, 207, 135);
        Color logoTint = new Color(154, 91, 255, 255);
        Color mainText = new Color(239, 245, 250, 255);
        Color mutedText = new Color(194, 211, 224, 255);
        shapes.a(x - 0.6f * scale, y - 0.6f * scale, w + 1.2f * scale, h + 1.2f * scale,
                RADIUS * scale + 0.6f * scale, edge, edge, edge, edge, matrices);
        shapes.a(x, y, w, h, RADIUS * scale, bg, bg, bg, bg, matrices);

        // Left mark replaces the pulse glyph.
        float iconSize = 12.0f * scale;
        float iconX = x + 9.0f * scale;
        float iconY = y + (h - iconSize) / 2.0f;
        shapes.a(XDvisualsIcons.get("logo"), iconX, iconY, iconSize, iconSize, logoTint, matrices);

        // Render the local player's actual skin head (base face + hat layer).
        float headSize = 12.0f * scale;
        float headX = x + 39.0f * scale;
        float headY = y + (h - headSize) / 2.0f;
        Identifier skin = client.player.getSkinTextures().texture();
        shapes.a(skin, headX, headY, headSize, headSize, 0.0f,
                8.0f / 64.0f, 8.0f / 64.0f, 16.0f / 64.0f, 16.0f / 64.0f,
                Color.WHITE, matrices);
        shapes.a(skin, headX, headY, headSize, headSize, 0.0f,
                40.0f / 64.0f, 8.0f / 64.0f, 48.0f / 64.0f, 16.0f / 64.0f,
                Color.WHITE, matrices);

        FontRenderer font = ClientFonts.b[Math.max(6, Math.min(16, Math.round(10.0f * scale)))];
        float textY = y + (h - font.b("pulse")) / 2.0f;
        // Keep the original label from the reference; do not replace it with the username.
        font.a("pulse", x + 68.0f * scale, (double) textY, mainText, matrices);

        if (module.showPing.get()) {
            String pingText = ping() + " ms";
            font.a(pingText, x + 119.0f * scale, (double) textY, mutedText, matrices);
        }
        if (module.showFps.get()) {
            String fpsText = Math.round(client.getCurrentFps()) + " FPS";
            font.a(fpsText, x + 151.0f * scale, (double) textY, mainText, matrices);
        }
    }
}
