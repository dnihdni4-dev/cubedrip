package com.cubedrip.mixin;

import com.cubedrip.client.anim.EmoteManager;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Egész test ugrás / pörgés táncoknál. require = 0: ha nem találja, a mod akkor is működik. */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    @Inject(method = "setupTransforms(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/client/util/math/MatrixStack;FFFF)V",
            at = @At("TAIL"), require = 0)
    private void cubedrip$emoteRoot(LivingEntity entity, MatrixStack matrices, float animationProgress, float bodyYaw,
                                    float tickDelta, float scale, CallbackInfo ci) {
        if (entity instanceof PlayerEntity player) {
            EmoteManager.applyRoot(player, matrices, animationProgress);
        }
    }
}
