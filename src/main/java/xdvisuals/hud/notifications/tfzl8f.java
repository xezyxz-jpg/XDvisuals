package xdvisuals.hud.notifications;

import xdvisuals.hud.core.HudIconRenderer;
import xdvisuals.render.icons.XDvisualsIcons;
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
    private static final float BLOCK_H = 32.0f;
    private static final float RADIUS = 12.0f;
    private static final float AVATAR_SIZE = 20.0f;
    private static final float AVATAR_BG_SIZE = 22.0f;
    private static final float AVATAR_RADIUS = 7.0f;
    private static final int FONT_SIZE = 14;

    public void renderStandalone(MatrixStack matrixStack, ShapeRenderer s7swsm2, float f, float f2, float f3) {
        if (f3 < 0.01f) {
            return;
        }
        float width = 166.0f;
        float height = 32.0f;
        Color background = this.a(new Color(34, 67, 94, 245), f3);
        Color outline = this.a(new Color(112, 158, 188, 95), f3);
        s7swsm2.a(f - 0.5f, f2 - 0.5f, width + 1.0f, height + 1.0f,
                12.0f, outline, outline, outline, outline, matrixStack);
        s7swsm2.a(f, f2, width, height, 12.0f,
                background, background, background, background, matrixStack);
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
        s7swsm2.a(f, f2 - 8.0f, 1.0f, 16.0f, 0.5f, color, color, color, color, matrixStack);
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
        // Fixed dimensions copied from the supplied in-game HUD reference.
        return 166.0f;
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
        return 32.0f;
    }

    @Override
    public void a(MatrixStack matrixStack, ShapeRenderer s7swsm2, float f, float f2, float f3, float f4, float f5) {
        if (f5 < 0.01f) return;

        FontRenderer font = ClientFonts.MEDIUM[14];
        float centerY = f2 + 16.0f;
        Color white = this.a(new Color(238, 244, 249, 255), f5);
        Color dim = this.a(new Color(184, 207, 220, 235), f5);
        Color accent = this.a(new Color(151, 92, 255, 255), f5);
        Color separator = this.a(new Color(135, 174, 196, 115), f5);

        // Logo: draw with normal UV orientation (the old helper flipped it horizontally).
        Identifier logo = XDvisualsIcons.get("logo");
        if (logo != null) {
            s7swsm2.a(logo, f + 9.0f, centerY - 5.0f, 10.0f, 10.0f, accent, matrixStack);
        }

        // Player head from the currently logged-in player's real skin texture.
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null) {
            Identifier skin = client.player.getSkinTextures().texture();
            s7swsm2.a(skin, f + 30.0f, centerY - 7.0f, 14.0f, 14.0f,
                    0.0f, 8.0f / 64.0f, 8.0f / 64.0f, 16.0f / 64.0f, 16.0f / 64.0f,
                    this.a(Color.WHITE, f5), matrixStack);
            s7swsm2.a(skin, f + 30.0f, centerY - 7.0f, 14.0f, 14.0f,
                    0.0f, 40.0f / 64.0f, 8.0f / 64.0f, 48.0f / 64.0f, 16.0f / 64.0f,
                    this.a(Color.WHITE, f5), matrixStack);
        }

        // Exact label and fixed positions from the reference.
        font.a("XD", f + 51.0f, (double)(centerY - 4.55f), white, matrixStack);

        this.drawPingIcon(s7swsm2, matrixStack, f + 76.0f, centerY, accent);
        font.a(String.valueOf(this.getPingMs()), f + 86.0f, (double)(centerY - 4.55f), white, matrixStack);
        font.a("ms", f + 99.0f, (double)(centerY - 4.55f), dim, matrixStack);

        this.drawSeparator(s7swsm2, matrixStack, f + 128.0f, centerY, separator);
        this.drawFpsIcon(s7swsm2, matrixStack, f + 137.0f, centerY, accent);
        font.a(String.valueOf(this.getFps()), f + 148.0f, (double)(centerY - 4.55f), white, matrixStack);
        font.a("fps", f + 161.0f, (double)(centerY - 4.55f), dim, matrixStack);
    }

    @Override
    public float a() {
        return this.measureContentWidth();
    }
}

