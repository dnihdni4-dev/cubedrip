package com.cubedrip.mixin;

import com.cubedrip.client.render.SwordSkins;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Kardkinézet: ha a játékos kardot fog és van skinje, a saját modellünket adjuk vissza. */
@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {

    @Inject(method = "getModel", at = @At("HEAD"), cancellable = true, require = 0)
    private void cubedrip$swordSkin(ItemStack stack, @Nullable World world, @Nullable LivingEntity entity, int seed,
                                    CallbackInfoReturnable<BakedModel> cir) {
        BakedModel skin = SwordSkins.modelFor(stack, entity);
        if (skin != null) cir.setReturnValue(skin);
    }
}
