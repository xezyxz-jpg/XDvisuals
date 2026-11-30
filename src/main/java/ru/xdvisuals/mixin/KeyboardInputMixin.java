package ru.xdvisuals.mixin;

import xdvisuals.events.MovementInputEvent;
import xdvisuals.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import xdvisuals.events.EventDispatcher;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.client.option.GameOptions;
import net.minecraft.util.PlayerInput;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={KeyboardInput.class})
public class KeyboardInputMixin
extends Input {
    @Shadow
    @Final
    private GameOptions settings;

    @Inject(method={"tick"}, at={@At(value="HEAD")}, cancellable=true)
    private void onTick(CallbackInfo callbackInfo) {
        boolean inventoryMove = MinecraftClient.getInstance().currentScreen instanceof HandledScreen
            && ModuleManager.INVENTORY_MOVE.k();
        boolean forward = inventoryMove ? isPhysicallyPressed(this.settings.forwardKey) : this.settings.forwardKey.isPressed();
        boolean backward = inventoryMove ? isPhysicallyPressed(this.settings.backKey) : this.settings.backKey.isPressed();
        boolean left = inventoryMove ? isPhysicallyPressed(this.settings.leftKey) : this.settings.leftKey.isPressed();
        boolean right = inventoryMove ? isPhysicallyPressed(this.settings.rightKey) : this.settings.rightKey.isPressed();
        boolean jump = inventoryMove ? isPhysicallyPressed(this.settings.jumpKey) : this.settings.jumpKey.isPressed();
        boolean sneak = inventoryMove ? isPhysicallyPressed(this.settings.sneakKey) : this.settings.sneakKey.isPressed();
        boolean sprint = inventoryMove ? isPhysicallyPressed(this.settings.sprintKey) : this.settings.sprintKey.isPressed();
        this.playerInput = new PlayerInput(forward, backward, left, right, jump, sneak, sprint);
        this.movementForward = KeyboardInputMixin.getMovementMultiplier(this.playerInput.forward(), this.playerInput.backward());
        this.movementSideways = KeyboardInputMixin.getMovementMultiplier(this.playerInput.left(), this.playerInput.right());
        MovementInputEvent movementInputEvent = new MovementInputEvent(this.movementForward, this.movementSideways, this.playerInput.jump(), this.playerInput.sneak(), 0.3f);
        EventDispatcher.EVENT_BUS.post((Object)movementInputEvent);
        if (movementInputEvent.c()) {
            this.movementForward = 0.0f;
            this.movementSideways = 0.0f;
            this.playerInput = new PlayerInput(false, false, false, false, false, false, this.playerInput.sprint());
        } else {
            this.movementForward = movementInputEvent.d();
            this.movementSideways = movementInputEvent.e();
            this.playerInput = new PlayerInput(movementInputEvent.d() > 0.0f, movementInputEvent.d() < 0.0f, movementInputEvent.e() > 0.0f, movementInputEvent.e() < 0.0f, movementInputEvent.f(), movementInputEvent.g(), this.playerInput.sprint());
        }
        callbackInfo.cancel();
    }

    @Unique
    private static boolean isPhysicallyPressed(KeyBinding binding) {
        int keyCode = InputUtil.fromTranslationKey(binding.getBoundKeyTranslationKey()).getCode();
        if (keyCode < 0) return false;
        long window = MinecraftClient.getInstance().getWindow().getHandle();
        return GLFW.glfwGetKey(window, keyCode) == GLFW.GLFW_PRESS;
    }

    @Unique
    private static float getMovementMultiplier(boolean z, boolean z2) {
        if (z == z2) {
            return 0.0f;
        }
        return z ? 1.0f : -1.0f;
    }
}

