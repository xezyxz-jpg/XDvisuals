package ru.xdvisuals.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces the vanilla resource-loading splash with a minimal XDvisuals
 * branded loading screen. The moving segment is intentionally indeterminate:
 * it does not pretend to represent the resource reload percentage.
 */
@Mixin(SplashOverlay.class)
public abstract class SplashOverlayMixin {
    private static final long XDVISUALS_LOADING_STARTED = System.currentTimeMillis();

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void xdvisuals$renderLoadingScreen(DrawContext context, int mouseX, int mouseY,
                                                float delta, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        int width = client.getWindow().getScaledWidth();
        int height = client.getWindow().getScaledHeight();
        int centerX = width / 2;
        int centerY = height / 2;

        context.fill(0, 0, width, height, 0xFF080808);

        // Subtle centered frame and the familiar XD wordmark.
        context.fill(centerX - 92, centerY - 76, centerX + 92, centerY + 77, 0xFF111111);
        context.fill(centerX - 92, centerY - 76, centerX + 92, centerY - 74, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(client.textRenderer, Text.literal("XD"),
                centerX, centerY - 53, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(client.textRenderer, Text.literal("XDvisuals"),
                centerX, centerY - 24, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(client.textRenderer, Text.literal("ЗАПУСК КЛИЕНТА"),
                centerX, centerY + 2, 0xFFAAAAAA);

        int barWidth = 144;
        int barLeft = centerX - barWidth / 2;
        int barTop = centerY + 28;
        context.fill(barLeft, barTop, barLeft + barWidth, barTop + 4, 0xFF333333);

        long elapsed = Math.max(0L, System.currentTimeMillis() - XDVISUALS_LOADING_STARTED);
        float phase = (elapsed % 1500L) / 1500.0F;
        int segmentWidth = 42;
        int segmentLeft = barLeft - segmentWidth
                + Math.round((barWidth + segmentWidth) * phase);
        int visibleLeft = Math.max(barLeft, segmentLeft);
        int visibleRight = Math.min(barLeft + barWidth, segmentLeft + segmentWidth);
        if (visibleRight > visibleLeft) {
            context.fill(visibleLeft, barTop, visibleRight, barTop + 4, 0xFFFFFFFF);
        }

        context.drawCenteredTextWithShadow(client.textRenderer, Text.literal("Minecraft 1.21.4 • Fabric"),
                centerX, centerY + 48, 0xFF777777);
        ci.cancel();
    }
}
