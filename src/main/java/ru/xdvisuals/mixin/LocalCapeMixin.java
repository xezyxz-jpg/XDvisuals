package ru.xdvisuals.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public abstract class LocalCapeMixin {
    private static final Identifier XDvisuals$CAPE =
            Identifier.of("xdvisuals", "textures/cape/xdvisuals_cape.png");

    @Inject(method = "getSkinTextures", at = @At("RETURN"), cancellable = true)
    private void xdvisuals$useLocalCape(CallbackInfoReturnable<SkinTextures> cir) {
        MinecraftClient client = MinecraftClient.getInstance();
        if ((Object) this != client.player) {
            return;
        }

        SkinTextures skin = cir.getReturnValue();
        if (skin == null || XDvisuals$CAPE.equals(skin.capeTexture())) {
            return;
        }

        cir.setReturnValue(new SkinTextures(
                skin.texture(),
                skin.textureUrl(),
                XDvisuals$CAPE,
                skin.elytraTexture(),
                skin.model(),
                skin.secure()
        ));
    }
}
