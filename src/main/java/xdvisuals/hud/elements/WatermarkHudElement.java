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
    private static final float HEIGHT = 22.0f;
    private static final float RADIUS = 11.0f;
    private static final float PAD = 7.0f;
    private static final float ICON_SIZE = 10.0f;
    private static final float SKIN_SIZE = 10.0f;
    private boolean settingsBound;

    public WatermarkHudElement(float x, float y) {
        super(x, y);
    }

    private void bindSettings() {
        if (this.settingsBound) return;
        this.f().a(ModuleManager.WATERMARK);
        this.settingsBound = true;
    }

    private static Color alpha(Color color, float multiplier) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(),
                Math.max(0, Math.min(255, Math.round(color.getAlpha() * multiplier))));
    }

    private String username() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.getSession() == null ? "Player" : client.getSession().getUsername();
    }

    private int ping() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.getNetworkHandler() == null) return 0;
        PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
        return entry == null ? 0 : Math.max(0, entry.getLatency());
    }

    private FontRenderer font(float scale) {
        return ClientFonts.b[Math.max(6, Math.min(16, Math.round(13.0f * scale)))];
    }

    @Override
    protected void a() {
        this.bindSettings();
        Watermark module = ModuleManager.WATERMARK;
        float scale = this.g() * (module.k() ? module.scale.get() : 1.0f);
        FontRenderer font = this.font(scale);
        String name = this.username();
        float width = (PAD * 2.0f + ICON_SIZE + 7.0f + SKIN_SIZE + 5.0f) * scale + font.a(name);
        if (module.showPing.get()) width += 7.0f * scale + font.a(this.ping() + " ms");
        if (module.showFps.get()) width += 7.0f * scale + font.a(Math.round(MinecraftClient.getInstance().getCurrentFps()) + " FPS");
        this.d = width;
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
        float h = HEIGHT * scale;
        float radius = RADIUS * scale;
        float pad = PAD * scale;
        float iconSize = ICON_SIZE * scale;
        float skinSize = SKIN_SIZE * scale;

        Color background = new Color(35, 67, 91, 238);
        Color outline = new Color(116, 164, 196, 90);
        Color accent = new Color(151, 92, 255, 255);
        Color white = new Color(245, 249, 255, 255);

        shapes.a(x - 0.6f * scale, y - 0.6f * scale, this.d + 1.2f * scale,
                h + 1.2f * scale, radius + 0.6f * scale, alpha(outline, 0.75f),
                alpha(outline, 0.75f), alpha(outline, 0.75f), alpha(outline, 0.75f), matrices);
        shapes.a(x, y, this.d, h, radius, background, background, background, background, matrices);

        float cursor = x + pad;
        float iconY = y + (h - iconSize) / 2.0f;
        shapes.a(XDvisualsIcons.get("logo"), cursor, iconY, iconSize, iconSize,
                accent, matrices);
        cursor += iconSize + 7.0f * scale;

        float avatarY = y + (h - skinSize) / 2.0f;
        Identifier skin = client.player.getSkinTextures().texture();
        Color tint = Color.WHITE;
        // Face layer (8x8 pixels from the player's actual 64x64 skin texture).
        shapes.a(skin, cursor, avatarY, skinSize, skinSize,
                0.0f, 8.0f / 64.0f, 8.0f / 64.0f, 16.0f / 64.0f, 16.0f / 64.0f,
                tint, matrices);
        // Hat/outer head layer, so custom skin headwear is visible too.
        shapes.a(skin, cursor, avatarY, skinSize, skinSize,
                0.0f, 40.0f / 64.0f, 8.0f / 64.0f, 48.0f / 64.0f, 16.0f / 64.0f,
                tint, matrices);
        cursor += skinSize + 5.0f * scale;

        FontRenderer font = this.font(scale);
        float textY = y + (h - font.b(username())) / 2.0f;
        font.a(username(), cursor, (double) textY, white, matrices);
        cursor += font.a(username()) + 7.0f * scale;

        if (module.showPing.get()) {
            String pingText = ping() + " ms";
            font.a(pingText, cursor, (double) textY, alpha(white, 0.88f), matrices);
            cursor += font.a(pingText) + 7.0f * scale;
        }
        if (module.showFps.get()) {
            String fpsText = Math.round(client.getCurrentFps()) + " FPS";
            font.a(fpsText, cursor, (double) textY, white, matrices);
        }
    }
}
