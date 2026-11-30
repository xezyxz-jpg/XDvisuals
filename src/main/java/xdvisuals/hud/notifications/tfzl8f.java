package xdvisuals.hud.notifications;

import xdvisuals.hud.core.HudIconRenderer;
import xdvisuals.hud.notifications.ijsfy3;
import xdvisuals.modules.hud.ClientColor;
import xdvisuals.render.font.FontRenderer;
import xdvisuals.render.font.ClientFonts;
import xdvisuals.render.ShapeRenderer;
import xdvisuals.theme.pryrvd;
import java.awt.Color;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class tfzl8f extends ijsfy3 {
    private static final Color TEXT_WHITE = new Color(245, 240, 235, 255);
    private static final Color TEXT_DIM = new Color(180, 150, 130, 220);
    private static final Color AVATAR_BG = new Color(18, 18, 22, 255);
    private static final float ROW_H = 20.0f;
    private static final float ROW_GAP = 2.0f;
    private static final float RADIUS = 7.0f;
    private static final float PAD_X = 6.0f;
    private static final float GAP = 4.0f;
    private static final float AVATAR_SIZE = 18.0f;
    private static final float AVATAR_FRAME = 20.0f;

    public void renderStandalone(MatrixStack matrixStack, ShapeRenderer renderer, float x, float y, float alpha) {
        if (alpha < 0.01f) return;
        this.a(matrixStack, renderer, x, y, this.a(), this.b(), alpha);
    }

    public tfzl8f() {
        this.g = 9.0f;
        this.h = 0.0f;
    }

    @Override
    public float b() {
        return ROW_H * 2.0f + ROW_GAP;
    }

    @Override
    public float a() {
        FontRenderer font = ClientFonts.MEDIUM[14];
        String nickname = getNickname();
        String server = getServerAddress();
        String fps = String.valueOf(getFps());
        String ping = String.valueOf(getPingMs());
        String tps = String.valueOf(getTps());

        float first = PAD_X + 16.0f + GAP + font.a("XD") + GAP
                + 10.0f + GAP + font.a(nickname) + GAP + AVATAR_FRAME + PAD_X;
        float second = PAD_X + 10.0f + GAP + font.a(fps) + font.a("fps") + GAP
                + 10.0f + GAP + font.a(ping) + font.a("ms") + GAP
                + 10.0f + GAP + font.a(server) + GAP
                + 10.0f + GAP + font.a(tps) + font.a("tps") + PAD_X;
        return Math.max(first, second) - this.g * 2.0f;
    }

    @Override
    public void a(MatrixStack matrices, ShapeRenderer renderer, float x, float y,
                  float width, float height, float alpha) {
        if (alpha < 0.01f) return;

        MinecraftClient client = MinecraftClient.getInstance();
        FontRenderer font = ClientFonts.MEDIUM[14];
        float row2Y = y + ROW_H + ROW_GAP;
        float center1 = y + ROW_H / 2.0f;
        float center2 = row2Y + ROW_H / 2.0f;

        Color panel = this.a(pryrvd.a(pryrvd.PANEL_BG_TOP, 242), alpha);
        Color accentBase = ClientColor.currentColor() != null ? ClientColor.currentColor() : pryrvd.ACCENT;
        Color accent = this.a(accentBase, alpha);
        Color white = this.a(TEXT_WHITE, alpha);
        Color dim = this.a(TEXT_DIM, alpha);
        Color frameBg = this.a(AVATAR_BG, alpha);

        // Two separate 20px panels, matching the supplied WaterMark.DefaultStyle layout.
        renderer.a(x, y, this.c(), ROW_H, RADIUS, panel, panel, panel, panel, matrices);
        renderer.a(x, row2Y, this.c(), ROW_H, RADIUS, panel, panel, panel, panel, matrices);

        float cursor = x + this.g + PAD_X;
        HudIconRenderer.drawWatermarkIcon(renderer, matrices, cursor, y + 2.0f, 16.0f, accent);
        cursor += 16.0f + GAP;

        font.a("XD", cursor, (double)(center1 - 5.0f), white, matrices);
        cursor += font.a("XD") + GAP;

        drawUserIcon(renderer, matrices, cursor, center1, accent);
        cursor += 10.0f + GAP;
        font.a(getNickname(), cursor, (double)(center1 - 5.0f), white, matrices);

        // Pixel-art player portrait in a small frame. Nearest-neighbour filtering keeps skin pixels crisp.
        float avatarX = x + this.c() - this.g - PAD_X - AVATAR_FRAME;
        float avatarY = y;
        renderer.a(avatarX, avatarY, AVATAR_FRAME, AVATAR_FRAME, 4.0f,
                frameBg, frameBg, frameBg, frameBg, matrices);
        renderer.a(avatarX + 1.0f, avatarY + 1.0f, AVATAR_SIZE, AVATAR_SIZE, 3.0f,
                this.a(accentBase, alpha), this.a(accentBase, alpha),
                this.a(accentBase, alpha), this.a(accentBase, alpha), matrices);
        drawPlayerHead(renderer, matrices, avatarX + 2.0f, avatarY + 2.0f, AVATAR_SIZE - 2.0f, alpha);

        cursor = x + this.g + PAD_X;
        drawFpsIcon(renderer, matrices, cursor, center2, accent);
        cursor += 10.0f + GAP;
        String fps = String.valueOf(getFps());
        font.a(fps, cursor, (double)(center2 - 5.0f), white, matrices);
        cursor += font.a(fps);
        font.a("fps", cursor, (double)(center2 - 4.0f), dim, matrices);
        cursor += font.a("fps") + GAP + 3.0f;

        drawPingIcon(renderer, matrices, cursor, center2, accent);
        cursor += 10.0f + GAP;
        String ping = String.valueOf(getPingMs());
        font.a(ping, cursor, (double)(center2 - 5.0f), white, matrices);
        cursor += font.a(ping);
        font.a("ms", cursor, (double)(center2 - 4.0f), dim, matrices);
        cursor += font.a("ms") + GAP + 3.0f;

        drawSeparator(renderer, matrices, cursor, center2, this.a(pryrvd.a(pryrvd.ACCENT, 70), alpha));
        cursor += 7.0f;

        String server = getServerAddress();
        int accentAt = getServerAccentIndex(server);
        String serverPrefix = accentAt >= 0 ? server.substring(0, accentAt + 1) : server;
        String serverSuffix = accentAt >= 0 && accentAt + 1 < server.length() ? server.substring(accentAt + 1) : "";
        drawServerIcon(renderer, matrices, cursor, center2, accent);
        cursor += 10.0f + GAP;
        font.a(serverPrefix, cursor, (double)(center2 - 5.0f), white, matrices);
        if (!serverSuffix.isEmpty()) {
            font.a(serverSuffix, cursor + font.a(serverPrefix), (double)(center2 - 5.0f), accent, matrices);
        }
        cursor += font.a(server) + GAP + 3.0f;

        drawTpsIcon(renderer, matrices, cursor, center2, accent);
        cursor += 10.0f + GAP;
        String tps = String.valueOf(getTps());
        font.a(tps, cursor, (double)(center2 - 5.0f), white, matrices);
        cursor += font.a(tps);
        font.a("tps", cursor, (double)(center2 - 4.0f), dim, matrices);
    }

    private String getNickname() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client != null && client.getSession() != null ? client.getSession().getUsername() : "Player";
    }

    private int getFps() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client == null ? 0 : Math.max(0, client.getCurrentFps());
    }

    private int getPingMs() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null) return 0;
        ClientPlayNetworkHandler network = client.getNetworkHandler();
        if (network == null) return 0;
        PlayerListEntry entry = network.getPlayerListEntry(client.player.getUuid());
        return entry == null ? 0 : Math.max(0, entry.getLatency());
    }

    private String getServerAddress() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null && client.getCurrentServerEntry() != null
                && client.getCurrentServerEntry().address != null
                && !client.getCurrentServerEntry().address.isEmpty()) {
            return client.getCurrentServerEntry().address;
        }
        return "localhost";
    }

    private int getServerAccentIndex(String server) {
        int first = server.indexOf('.');
        if (first < 0) return -1;
        int second = server.indexOf('.', first + 1);
        return second >= 0 ? second : first;
    }

    private int getTps() {
        // Vanilla has no public client-side TPS getter; use the normal 20 TPS baseline.
        return 20;
    }

    private void drawPlayerHead(ShapeRenderer renderer, MatrixStack matrices,
                                float x, float y, float size, float alpha) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null) return;
        Identifier skin;
        try {
            skin = client.player.getSkinTextures().texture();
        } catch (Throwable ignored) {
            return;
        }
        if (skin == null) return;
        Color tint = this.a(Color.WHITE, alpha);
        // 8x8 face and 8x8 hat layer from the 64x64 skin. 'true' enables nearest filtering.
        renderer.a(skin, x, y, size, size, 2.0f,
                0.125f, 0.125f, 0.125f, 0.125f, tint, matrices, true);
        renderer.a(skin, x, y, size, size, 2.0f,
                0.625f, 0.125f, 0.125f, 0.125f, tint, matrices, true);
    }

    private void drawUserIcon(ShapeRenderer r, MatrixStack m, float x, float cy, Color c) {
        r.a(x + 2.0f, cy - 4.0f, 5.0f, 5.0f, 2.5f, c, m);
        r.a(x, cy + 2.0f, 9.0f, 4.0f, 2.0f, c, m);
    }

    private void drawFpsIcon(ShapeRenderer r, MatrixStack m, float x, float cy, Color c) {
        r.a(x, cy - 3.5f, 1.2f, 7.0f, 0.5f, c, c, c, c, m);
        r.a(x + 3.0f, cy - 2.2f, 1.2f, 4.4f, 0.5f, c, c, c, c, m);
        r.a(x + 6.0f, cy - 4.2f, 1.2f, 5.8f, 0.5f, c, c, c, c, m);
    }

    private void drawPingIcon(ShapeRenderer r, MatrixStack m, float x, float cy, Color c) {
        r.a(x, cy + 2.0f, 5.8f, 1.2f, 0.5f, c, c, c, c, m);
        r.a(x + 0.8f, cy - 0.8f, 4.5f, 1.2f, 0.5f, c, c, c, c, m);
        r.a(x + 1.6f, cy - 3.6f, 3.2f, 1.2f, 0.5f, c, c, c, c, m);
    }

    private void drawServerIcon(ShapeRenderer r, MatrixStack m, float x, float cy, Color c) {
        r.a(x, cy - 4.0f, 8.0f, 3.0f, 1.0f, c, c, c, c, m);
        r.a(x, cy + 1.0f, 8.0f, 3.0f, 1.0f, c, c, c, c, m);
        r.a(x + 2.0f, cy - 3.0f, 1.0f, 1.0f, 0.5f, this.a(Color.BLACK, c.getAlpha() / 255.0f), m);
        r.a(x + 2.0f, cy + 2.0f, 1.0f, 1.0f, 0.5f, this.a(Color.BLACK, c.getAlpha() / 255.0f), m);
    }


    private void drawTpsIcon(ShapeRenderer r, MatrixStack m, float x, float cy, Color c) {
        r.a(x, cy - 4.0f, 8.0f, 8.0f, 2.0f, c, m);
        r.a(x + 3.0f, cy - 2.5f, 2.0f, 5.0f, 1.0f,
                this.a(pryrvd.PANEL_BG_TOP, c.getAlpha() / 255.0f), m);
    }

    private void drawSeparator(ShapeRenderer r, MatrixStack m, float x, float cy, Color c) {
        r.a(x, cy - 6.0f, 1.0f, 12.0f, 0.5f, c, c, c, c, m);
    }
}
