package com.cubedrip.client.render;

import com.cubedrip.Loadout;
import com.cubedrip.client.ClientCosmetics;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;

/** Sapka a fejre, kiegészítő a hátra - a modell részeit követve (tánc közben is). */
public class CosmeticFeatureRenderer
        extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {

    public CosmeticFeatureRenderer(
            FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                       AbstractClientPlayerEntity player, float limbAngle, float limbDistance, float tickDelta,
                       float animationProgress, float headYaw, float headPitch) {
        if (player.isInvisible()) return;
        Loadout l = ClientCosmetics.of(player);
        if (l.hat().isEmpty() && l.back().isEmpty()) return;
        VertexConsumer vc = vertexConsumers.getBuffer(VoxelModel.LAYER);

        VoxelModel hat = CosmeticModels.get(l.hat());
        if (hat != null) {
            matrices.push();
            getContextModel().head.rotate(matrices);
            hat.render(matrices, vc, light, animationProgress, limbDistance);
            matrices.pop();
        }

        VoxelModel back = CosmeticModels.get(l.back());
        if (back != null) {
            matrices.push();
            getContextModel().body.rotate(matrices);
            back.render(matrices, vc, light, animationProgress, limbDistance);
            matrices.pop();
        }
    }
}
