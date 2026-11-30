package xdvisuals.modules.visuals;

import com.mojang.blaze3d.systems.RenderSystem;
import xdvisuals.events.WorldRenderPostEvent;
import xdvisuals.module.ModuleInfo;
import xdvisuals.module.ModuleCategory;
import xdvisuals.module.XDvisualsModule;
import xdvisuals.settings.ModeSetting;
import xdvisuals.settings.NumberSetting;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

@ModuleInfo(a="Wings", b="3D-косметика: ангельские и драконьи крылья", c=ModuleCategory.COSMETICS)
public final class Wings extends XDvisualsModule {
    private final ModeSetting model = new ModeSetting("Модель", new String[]{"Ангельские крылья", "Драконьи крылья"}, 0);
    private final NumberSetting size = new NumberSetting("Размер", 0.85f, 0.45f, 1.35f, 0.05f);

    @EventHandler
    public void renderCosmetic(WorldRenderPostEvent event) {
        if (Wings.c.player == null || Wings.c.world == null || Wings.c.gameRenderer == null
            || Wings.c.options.getPerspective().isFirstPerson()) return;
        MatrixStack matrices = event.a();
        float tickDelta = event.b();
        Vec3d camera = event.camera().getPos();
        double x = MathHelper.lerp((double)tickDelta, Wings.c.player.prevX, Wings.c.player.getX()) - camera.x;
        double y = MathHelper.lerp((double)tickDelta, Wings.c.player.prevY, Wings.c.player.getY()) - camera.y;
        double z = MathHelper.lerp((double)tickDelta, Wings.c.player.prevZ, Wings.c.player.getZ()) - camera.z;
        float yaw = MathHelper.lerpAngleDegrees(tickDelta, Wings.c.player.prevBodyYaw, Wings.c.player.bodyYaw);
        matrices.push();
        matrices.translate(x, y + Wings.c.player.getHeight() * 0.72, z);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
        if (Wings.c.player.isSneaking()) {
            matrices.translate(0.0, -0.12, 0.13);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(18.0f));
        }
        matrices.translate(0.0, 0.0, -0.25);
        float scale = this.size.a() * 0.55f;
        matrices.scale(scale, scale, scale);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        try {
            GltfCosmeticModel.render(this.model.selectedValue().equals("Драконьи крылья") ? "dragon" : "angel", matrices);
        } finally {
            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            matrices.pop();
        }
    }
}
