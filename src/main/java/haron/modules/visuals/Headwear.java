package haron.modules.visuals;

import com.mojang.blaze3d.systems.RenderSystem;
import haron.events.WorldRenderPostEvent;
import haron.module.ModuleCategory;
import haron.module.ModuleInfo;
import haron.module.ModuleManager;
import haron.module.HaronModule;
import haron.settings.ModeSetting;
import haron.settings.NumberSetting;
import java.awt.Color;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

@ModuleInfo(a="Шапки", b="Корона, кепка и кошачьи ушки", c=ModuleCategory.COSMETICS)
public final class Headwear extends HaronModule {
    private static final int SEGMENTS = 24;
    private final ModeSetting style = new ModeSetting("Вид", new String[]{"Корона", "Кепка", "Кошачьи ушки"}, "Корона");
    private final NumberSetting size = new NumberSetting("Размер", 1.0f, 0.6f, 1.5f, 0.05f);

    private static void vertex(BufferBuilder buffer, Matrix4f matrix, float x, float y, float z, Color color) {
        buffer.vertex(matrix, x, y, z).color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
    }

    private void drawCrown(MatrixStack matrices) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        Color gold = new Color(255, 190, 55, 245);
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);
        float radius = 0.29f;
        for (int i = 0; i < SEGMENTS; i++) {
            double a0 = Math.PI * 2.0 * i / SEGMENTS;
            double a1 = Math.PI * 2.0 * (i + 1) / SEGMENTS;
            float x0 = (float)Math.cos(a0) * radius;
            float z0 = (float)Math.sin(a0) * radius;
            float x1 = (float)Math.cos(a1) * radius;
            float z1 = (float)Math.sin(a1) * radius;
            float y0 = (i % 3 == 0) ? 0.29f : 0.13f;
            float y1 = ((i + 1) % 3 == 0) ? 0.29f : 0.13f;
            vertex(buffer, matrix, x0, 0.0f, z0, gold);
            vertex(buffer, matrix, x0, 0.12f, z0, gold);
            vertex(buffer, matrix, x1, y1, z1, gold);
            vertex(buffer, matrix, x0, 0.0f, z0, gold);
            vertex(buffer, matrix, x1, y1, z1, gold);
            vertex(buffer, matrix, x1, 0.0f, z1, gold);
            vertex(buffer, matrix, x0, 0.12f, z0, gold);
            vertex(buffer, matrix, x0, y0, z0, gold);
            vertex(buffer, matrix, x1, y1, z1, gold);
        }
        BufferRenderer.drawWithGlobalProgram((BuiltBuffer)buffer.end());
    }

    private void drawCap(MatrixStack matrices, Color color) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);
        for (int stack = 0; stack < 6; stack++) {
            double t0 = (Math.PI * 0.5) * stack / 6.0;
            double t1 = (Math.PI * 0.5) * (stack + 1) / 6.0;
            float r0 = (float)Math.cos(t0) * 0.27f;
            float r1 = (float)Math.cos(t1) * 0.27f;
            float y0 = 0.02f + (float)Math.sin(t0) * 0.18f;
            float y1 = 0.02f + (float)Math.sin(t1) * 0.18f;
            for (int segment = 0; segment < SEGMENTS; segment++) {
                double a0 = Math.PI * 2.0 * segment / SEGMENTS;
                double a1 = Math.PI * 2.0 * (segment + 1) / SEGMENTS;
                vertex(buffer, matrix, (float)Math.cos(a0) * r0, y0, (float)Math.sin(a0) * r0, color);
                vertex(buffer, matrix, (float)Math.cos(a0) * r1, y1, (float)Math.sin(a0) * r1, color);
                vertex(buffer, matrix, (float)Math.cos(a1) * r1, y1, (float)Math.sin(a1) * r1, color);
                vertex(buffer, matrix, (float)Math.cos(a0) * r0, y0, (float)Math.sin(a0) * r0, color);
                vertex(buffer, matrix, (float)Math.cos(a1) * r1, y1, (float)Math.sin(a1) * r1, color);
                vertex(buffer, matrix, (float)Math.cos(a1) * r0, y0, (float)Math.sin(a1) * r0, color);
            }
        }
        Color visor = color.darker();
        vertex(buffer, matrix, -0.19f, 0.06f, -0.17f, visor);
        vertex(buffer, matrix, 0.19f, 0.06f, -0.17f, visor);
        vertex(buffer, matrix, 0.0f, 0.025f, -0.43f, visor);
        BufferRenderer.drawWithGlobalProgram((BuiltBuffer)buffer.end());
    }

    private void drawCatEars(MatrixStack matrices, Color color) {
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);
        Color inner = new Color(255, 145, 180, 240);
        vertex(buffer, matrix, -0.24f, 0.02f, 0.0f, color);
        vertex(buffer, matrix, -0.03f, 0.02f, 0.0f, color);
        vertex(buffer, matrix, -0.19f, 0.34f, 0.0f, color);
        vertex(buffer, matrix, 0.03f, 0.02f, 0.0f, color);
        vertex(buffer, matrix, 0.24f, 0.02f, 0.0f, color);
        vertex(buffer, matrix, 0.19f, 0.34f, 0.0f, color);
        vertex(buffer, matrix, -0.17f, 0.08f, -0.005f, inner);
        vertex(buffer, matrix, -0.08f, 0.08f, -0.005f, inner);
        vertex(buffer, matrix, -0.16f, 0.25f, -0.005f, inner);
        vertex(buffer, matrix, 0.08f, 0.08f, -0.005f, inner);
        vertex(buffer, matrix, 0.17f, 0.08f, -0.005f, inner);
        vertex(buffer, matrix, 0.16f, 0.25f, -0.005f, inner);
        BufferRenderer.drawWithGlobalProgram((BuiltBuffer)buffer.end());
    }

    @EventHandler
    private void render(WorldRenderPostEvent event) {
        if (Headwear.c.player == null || Headwear.c.world == null || Headwear.c.gameRenderer == null) {
            return;
        }
        MatrixStack matrices = event.a();
        float tickDelta = event.b();
        Vec3d camera = Headwear.c.gameRenderer.getCamera().getPos();
        Color clientColor = ModuleManager.CLIENT_COLOR.n();
        matrices.push();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.setShader((ShaderProgramKey)ShaderProgramKeys.POSITION_COLOR);
        try {
            for (AbstractClientPlayerEntity player : Headwear.c.world.getPlayers()) {
                if (player.isInvisible() || (player == Headwear.c.player && Headwear.c.options.getPerspective().isFirstPerson())) {
                    continue;
                }
                double x = MathHelper.lerp((double)tickDelta, (double)player.prevX, (double)player.getX()) - camera.x;
                double y = MathHelper.lerp((double)tickDelta, (double)player.prevY, (double)player.getY()) - camera.y + player.getHeight() + 0.035;
                double z = MathHelper.lerp((double)tickDelta, (double)player.prevZ, (double)player.getZ()) - camera.z;
                float yaw = MathHelper.lerpAngleDegrees((float)tickDelta, (float)player.prevBodyYaw, (float)player.bodyYaw);
                matrices.push();
                matrices.translate(x, y, z);
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
                float scale = this.size.a();
                matrices.scale(scale, scale, scale);
                String selected = this.style.d();
                if ("Кепка".equals(selected)) {
                    this.drawCap(matrices, clientColor);
                } else if ("Кошачьи ушки".equals(selected)) {
                    this.drawCatEars(matrices, clientColor);
                } else {
                    this.drawCrown(matrices);
                }
                matrices.pop();
            }
        } finally {
            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            matrices.pop();
        }
    }
}
