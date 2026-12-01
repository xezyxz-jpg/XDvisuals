package xdvisuals.hud.elements;

import xdvisuals.hud.core.HudElement;
import xdvisuals.module.ModuleManager;
import xdvisuals.modules.hud.ClientColor;
import xdvisuals.modules.hud.Watermark;
import xdvisuals.render.font.FontRenderer;
import xdvisuals.render.font.ClientFonts;
import xdvisuals.render.icons.XDvisualsIcons;
import xdvisuals.render.ShapeRenderer;
import xdvisuals.theme.pryrvd;
import java.awt.Color;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.math.MatrixStack;

public class WatermarkHudElement extends HudElement {
    private static final float PAD_X = 6.0f;
    private static final float GAP = 4.0f;
    private static final float LAYER_GAP = 2.0f;
    private static final float ROW_HEIGHT = 20.0f;
    private static final float RADIUS = 6.0f;
    private boolean settingsBound;

    private void bindSettings() {
        if (this.settingsBound) {
            return;
        }
        this.f().a(ModuleManager.WATERMARK);
        this.settingsBound = true;
    }

    private static Color alpha(Color color, float opacity) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(),
                Math.max(0, Math.min(255, Math.round(color.getAlpha() * opacity))));
    }

    private static float width(FontRenderer font, String text) {
        return text == null || text.isEmpty() ? 0.0f : font.a(text);
    }

    private String username() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.getSession() == null ? "Player" : client.getSession().getUsername();
    }

    private int ping() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getNetworkHandler() == null || client.player == null) {
            return 0;
        }
        PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
        return entry == null ? 0 : Math.max(0, entry.getLatency());
    }

    private String serverAddress() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getCurrentServerEntry() == null
                || client.getCurrentServerEntry().address == null
                || client.getCurrentServerEntry().address.isEmpty()) {
            return "localhost";
        }
        return client.getCurrentServerEntry().address;
    }

    private float metricWidth(FontRenderer font, String label, String value, float scale) {
        return width(font, label) + 2.0f * scale + width(font, value);
    }

    private void drawMetric(FontRenderer font, MatrixStack matrices, String label, String value,
                            float x, float y, float scale, Color accent, Color text) {
        font.a(label, x, (double)y, accent, matrices);
        float valueX = x + width(font, label) + 2.0f * scale;
        font.a(value, valueX, (double)y, text, matrices);
    }

    public WatermarkHudElement(float x, float y) {
        super(x, y);
    }

    @Override
    protected void a() {
        this.bindSettings();
        float scale = this.g() * (ModuleManager.WATERMARK.k() ? ModuleManager.WATERMARK.scale.get() : 1.0f);
        FontRenderer font = ClientFonts.b[Math.max(6, Math.min(16, Math.round(13.0f * scale)))];

        String brand = "XDvisuals";
        String nickname = this.username();
        float logoSize = 14.0f * scale;
        float firstWidth = PAD_X * 2.0f * scale + logoSize + GAP * scale
                + width(font, brand) + GAP * scale + width(font, nickname);

        MinecraftClient client = MinecraftClient.getInstance();
        String fps = String.valueOf(Math.max(0, client.getCurrentFps()));
        String ping = this.ping() + "ms";
        String server = this.serverAddress();
        // Server TPS is not exposed by this client's current HUD services.
        // Keep the slot visible without displaying a fabricated measurement.
        String tps = "--";

        Watermark module = ModuleManager.WATERMARK;
        float secondWidth = PAD_X * 2.0f * scale;
        boolean firstMetric = true;
        if (module.showFps.get()) {
            secondWidth += (firstMetric ? 0.0f : GAP * scale) + metricWidth(font, "FPS", fps, scale);
            firstMetric = false;
        }
        if (module.showPing.get()) {
            secondWidth += (firstMetric ? 0.0f : GAP * scale) + metricWidth(font, "PING", ping, scale);
            firstMetric = false;
        }
        secondWidth += (firstMetric ? 0.0f : GAP * scale) + metricWidth(font, "SERVER", server, scale);
        secondWidth += GAP * scale + metricWidth(font, "TPS", tps, scale);

        this.d = Math.max(firstWidth, secondWidth);
        this.e = (ROW_HEIGHT * 2.0f + LAYER_GAP) * scale;
    }

    @Override
    public void a(MatrixStack matrices, ShapeRenderer renderer, float screenWidth, float screenHeight) {
        if (this.a.player == null) {
            return;
        }
        this.a();
        float scale = this.g() * (ModuleManager.WATERMARK.k() ? ModuleManager.WATERMARK.scale.get() : 1.0f);
        FontRenderer font = ClientFonts.b[Math.max(6, Math.min(16, Math.round(13.0f * scale)))];
        float x = this.b;
        float y = this.c;
        float rowHeight = ROW_HEIGHT * scale;
        float rowGap = LAYER_GAP * scale;
        float pad = PAD_X * scale;
        float gap = GAP * scale;
        float logoSize = 14.0f * scale;

        String brand = "XDvisuals";
        String nickname = this.username();
        String fps = String.valueOf(Math.max(0, this.a.getCurrentFps()));
        String ping = this.ping() + "ms";
        String server = this.serverAddress();
        String tps = "--";

        Watermark module = ModuleManager.WATERMARK;
        Color panelTop = pryrvd.a(pryrvd.PANEL_BG_TOP, 232);
        Color panelBottom = pryrvd.a(pryrvd.PANEL_BG_BOT, 236);
        Color accent = ClientColor.currentColor();
        Color white = Color.WHITE;
        Color glow = alpha(Color.WHITE, 0.08f);

        float firstWidth = pad * 2.0f + logoSize + gap + width(font, brand) + gap + width(font, nickname);
        float secondWidth = pad * 2.0f;
        boolean firstMetric = true;
        if (module.showFps.get()) {
            secondWidth += (firstMetric ? 0.0f : gap) + this.metricWidth(font, "FPS", fps, scale);
            firstMetric = false;
        }
        if (module.showPing.get()) {
            secondWidth += (firstMetric ? 0.0f : gap) + this.metricWidth(font, "PING", ping, scale);
            firstMetric = false;
        }
        secondWidth += (firstMetric ? 0.0f : gap) + this.metricWidth(font, "SERVER", server, scale);
        secondWidth += gap + this.metricWidth(font, "TPS", tps, scale);

        float secondY = y + rowHeight + rowGap;
        renderer.a(x - 0.8f * scale, y - 0.8f * scale,
                firstWidth + 1.6f * scale, rowHeight + 1.6f * scale,
                RADIUS * scale, glow, glow, glow, glow, matrices);
        renderer.a(x, y, firstWidth, rowHeight, RADIUS * scale,
                panelTop, panelTop, panelTop, panelTop, matrices);
        renderer.a(x - 0.8f * scale, secondY - 0.8f * scale,
                secondWidth + 1.6f * scale, rowHeight + 1.6f * scale,
                RADIUS * scale, glow, glow, glow, glow, matrices);
        renderer.a(x, secondY, secondWidth, rowHeight, RADIUS * scale,
                panelBottom, panelBottom, panelBottom, panelBottom, matrices);

        float drawX = x + pad;
        float logoY = y + (rowHeight - logoSize) / 2.0f;
        renderer.a(XDvisualsIcons.get(XDvisualsIcons.LOGO), drawX, logoY,
                logoSize, logoSize, logoSize * 0.22f, 1.0f, 1.0f,
                -1.0f, -1.0f, alpha(accent, 1.0f), matrices);
        drawX += logoSize + gap;
        float textY = y + 7.0f * scale;
        font.a(brand, drawX, (double)textY, white, matrices);
        drawX += width(font, brand) + gap;
        font.a(nickname, drawX, (double)textY, white, matrices);

        drawX = x + pad;
        textY = secondY + 7.0f * scale;
        boolean hasMetric = false;
        if (module.showFps.get()) {
            drawMetric(font, matrices, "FPS", fps, drawX, textY, scale, accent, white);
            drawX += this.metricWidth(font, "FPS", fps, scale) + gap;
            hasMetric = true;
        }
        if (module.showPing.get()) {
            if (hasMetric) drawX += 0.0f;
            drawMetric(font, matrices, "PING", ping, drawX, textY, scale, accent, white);
            drawX += this.metricWidth(font, "PING", ping, scale) + gap;
            hasMetric = true;
        }
        drawMetric(font, matrices, "SERVER", server, drawX, textY, scale, accent, white);
        drawX += this.metricWidth(font, "SERVER", server, scale) + gap;
        drawMetric(font, matrices, "TPS", tps, drawX, textY, scale, accent, white);
    }
}
