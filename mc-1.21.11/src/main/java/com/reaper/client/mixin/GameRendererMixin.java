package com.reaper.client.mixin;

import com.reaper.client.mc.Hooks;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Lets the Zoom module change the field of view. Everything else about the camera is left alone.
 *
 * <p>Minecraft 1.21.11 computes the field of view in {@code GameRenderer.getFov(Camera, float, boolean)}; 26.1 moved it to
 * {@code Camera.calculateFov(float)}, which is why this class is not the same as the one of the 26.1 build.</p>
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @ModifyReturnValue(method = "getFov(Lnet/minecraft/client/Camera;FZ)F", at = @At("RETURN"))
    private float reaper$fov(float original) {
        return Hooks.modifyFov(original);
    }
}
