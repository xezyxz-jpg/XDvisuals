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

public class tfzl8f
extends ijsfy3 {
    private static final Color TEXT_WHITE;
    private static final Color TEXT_DIM;
    private static final Color AVATAR_COLOR;
    private static final float BLOCK_H = 30.0f;
    private static final float RADIUS = 10.0f;
    private static final float AVATAR_SIZE = 20.0f;
    private static final float AVATAR_BG_SIZE = 22.0f;
    private static final float AVATAR_RADIUS = 7.0f;
    private static final int FONT_SIZE = 14;

    public void renderStandalone(MatrixStack matrixStack, ShapeRenderer s7swsm2, float f, float f2, float f3) {
        if (f3 < 0.01f) {
            return;
        }
        float f4 = this.c();
        float f5 = this.d();
        Color color = this.a(pryrvd.a(pryrvd.PANEL_BG_TOP, 242), f3);
        Color color2 = this.a(pryrvd.a(pryrvd.PANEL_BG_BOT, 245), f3);
        s7swsm2.a(f, f2, f4, f5, RADIUS, color, color, color, color, matrixStack);
        s7swsm2.a(f, f2, 36.0f, f5, RADIUS, color2, color2, color2, color2, matrixStack);
        s7swsm2.a(f + 28.0f, f2, 8.0f, f5, 0.0f, color2, color2, color2, color2, matrixStack);
        this.a(matrixStack, s7swsm2, f, f2, this.a(), this.b(), f3);
    }

    private void drawPingIcon(ShapeRenderer s7swsm2, MatrixStack matrixStack, float f, float f2, Color color) {
        s7swsm2.a(f, f2 + 2.0f, 5.8f, 1.2f, 0.5f, color, color, color, color, matrixStack);
        s7swsm2.a(f + 0.8f, f2 - 0.8f, 4.5f, 1.2f, 0.5f, color, color, color, color, matrixStack);
        s7swsm2.a(f + 1.6f, f2 - 3.6f, 3.2f, 1.2f, 0.5f, color, color, color, color, matrixStack);
    }

    private void drawFpsIcon(ShapeRenderer s7swsm2, MatrixStack matrixStack, float f, float f2, Color color) {
        s7swsm2.a(f, f2 - 3.5f, 1.2f, 7.0f, 0.5f, color, color, color, color, matrixStack);
        s7swsm2.a(f + 3.0f, f2 - 2.2f, 1.2f, 4.4f, 0.5f, color, color, color, color, matrixStack);
        s7swsm2.a(f + 6.0f, f2 - 4.2f, 1.2f, 5.8f, 0.5f, color, color, color, color, matrixStack);
    }

    private void drawSeparator(ShapeRenderer s7swsm2, MatrixStack matrixStack, float f, float f2, Color color) {
        s7swsm2.a(f, f2 - 7.0f, 1.0f, 14.0f, 0.5f, color, color, color, color, matrixStack);
    }

    private int getFps() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient == null) {
            return 0;
        }
        return Math.max(0, minecraftClient.getCurrentFps());
    }

    private float drawPart(FontRenderer v6hnga2, String string, float f, float f2, Color color, float f3, MatrixStack matrixStack) {
        v6hnga2.a(string, f, (double)f2, this.a(color, f3), matrixStack);
        return f;
    }

    private int getPingMs() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient == null || minecraftClient.player == null) {
            return 0;
        }
        ClientPlayNetworkHandler clientPlayNetworkHandler = minecraftClient.getNetworkHandler();
        if (clientPlayNetworkHandler == null) {
            return 0;
        }
        PlayerListEntry playerListEntry = clientPlayNetworkHandler.getPlayerListEntry(minecraftClient.player.getUuid());
        if (playerListEntry == null) {
            return 0;
        }
        return playerListEntry.getLatency();
    }

    private float measureContentWidth() {
        FontRenderer font = ClientFonts.MEDIUM[14];
        float brand = font.a("XD");
        float fpsValue = font.a(String.valueOf(this.getFps()));
        float pingValue = font.a(String.valueOf(this.getPingMs()));
        // Left XD mark + XD label, FPS/PING metrics, and the player's skin head on the right.
        return 9.0f + 20.0f + 5.0f + brand + 12.0f
                + 12.0f + 4.0f + fpsValue + 3.0f + font.a("fps")
                + 9.0f + 1.0f + 9.0f + 4.0f + pingValue + 3.0f + font.a("ms")
                + 12.0f + 22.0f + 9.0f;
    }

    private void drawPlayerHead(ShapeRenderer renderer, MatrixStack matrices, float x, float y, float alpha) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.player == null) {
            return;
        }
        Identifier skin;
        try {
            skin = client.player.getSkinTextures().texture();
        } catch (Throwable ignored) {
            return;
        }
        if (skin == null) {
            return;
        }

        Color tint = this.a(Color.WHITE, alpha);
        // Base face (8,8)-(16,16) and the hair/hat overlay (40,8)-(48,16) from the 64x64 skin.
        renderer.a(skin, x, y, 22.0f, 22.0f, 5.0f,
                0.125f, 0.125f, 0.125f, 0.125f, tint, matrices);
        renderer.a(skin, x, y, 22.0f, 22.0f, 5.0f,
                0.625f, 0.125f, 0.125f, 0.125f, tint, matrices);
    }

    public tfzl8f() {
        this.g = 9.0f;
        this.h = 0.0f;
    }

    static {
        TEXT_WHITE = new Color(245, 240, 235, 255);
        TEXT_DIM = new Color(180, 150, 130, 220);
        AVATAR_COLOR = new Color(255, 255, 255, 255);
    }

    @Override
    public float b() {
        return BLOCK_H;
    }

    @Override
    public void a(MatrixStack matrixStack, ShapeRenderer renderer, float x, float y, float width, float height, float alpha) {
        if (alpha < 0.01f) {
            return;
        }

        FontRenderer font = ClientFonts.MEDIUM[14];
        float centerY = y + BLOCK_H / 2.0f;
        float textTop = centerY - 5.0f;
        Color panel = this.a(pryrvd.a(pryrvd.PANEL_BG_TOP, 242), alpha);
        Color accent = this.a(pryrvd.ACCENT, alpha);
        Color white = this.a(TEXT_WHITE, alpha);
        Color dim = this.a(TEXT_DIM, alpha);

        renderer.a(x, y, this.c(), BLOCK_H, RADIUS,
                panel, panel, panel, panel, matrixStack);

        float cursor = x + 9.0f;
        float logoY = centerY - 10.0f;
        HudIconRenderer.drawWatermarkIcon(renderer, matrixStack, cursor, logoY, 20.0f,
                this.a(ClientColor.currentColor() != null ? ClientColor.currentColor() : AVATAR_COLOR, alpha));
        cursor += 25.0f;

        font.a("XD", cursor, (double)textTop, white, matrixStack);
        cursor += font.a("XD") + 12.0f;

        this.drawFpsIcon(renderer, matrixStack, cursor, centerY, accent);
        cursor += 12.0f;
        String fps = String.valueOf(this.getFps());
        font.a(fps, cursor, (double)(centerY - 6.0f), white, matrixStack);
        cursor += font.a(fps) + 3.0f;
        font.a("fps", cursor, (double)(centerY - 4.0f), dim, matrixStack);
        cursor += font.a("fps") + 9.0f;

        this.drawSeparator(renderer, matrixStack, cursor, centerY, this.a(pryrvd.a(pryrvd.ACCENT, 70), alpha));
        cursor += 9.0f;
        this.drawPingIcon(renderer, matrixStack, cursor, centerY, accent);
        cursor += 10.0f;
        String ping = String.valueOf(this.getPingMs());
        font.a(ping, cursor, (double)(centerY - 6.0f), white, matrixStack);
        cursor += font.a(ping) + 3.0f;
        font.a("ms", cursor, (double)(centerY - 4.0f), dim, matrixStack);

        float headX = x + this.c() - 31.0f;
        drawPlayerHead(renderer, matrixStack, headX, centerY - 11.0f, alpha);
    }

    @Override
    public float a() {
        return this.measureContentWidth();
    }
}

