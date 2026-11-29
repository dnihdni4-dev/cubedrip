package com.cubedrip.client.render;

import com.cubedrip.Loadout;
import com.cubedrip.client.ClientCosmetics;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;

/** Sapka a fejre, kiegészítő a hátra, ruha a testre/lábakra - a modell részeit követve (tánc közben is). */
public class CosmeticFeatureRenderer
        extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {

    private final AnimCtx ctx = new AnimCtx();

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
        if (l.hat().isEmpty() && l.back().isEmpty() && l.clothes().isEmpty()) return;

        PlayerEntityModel<AbstractClientPlayerEntity> model = getContextModel();
        float pd = MinecraftClient.getInstance().isPaused() ? 0f : tickDelta;
        ctx.set(animationProgress, Math.min(1f, limbDistance), limbAngle, 0, 0, 0,
                (float) Math.toDegrees(model.head.pitch), player.isInSneakingPose());
        CosmeticPhysics.fill(player, pd, ctx);
        VertexConsumer vc = vertexConsumers.getBuffer(VoxelModel.LAYER);

        VoxelModel[] clothes = CosmeticModels.clothes(l.clothes());
        if (clothes != null) {
            ModelPart[] bones = {model.head, model.body, model.rightArm, model.leftArm, model.rightLeg, model.leftLeg};
            for (int i = 0; i < bones.length; i++) {
                if (clothes[i] == null) continue;
                draw(matrices, bones[i], clothes[i], vc, light);
            }
        }
        VoxelModel back = CosmeticModels.get(l.back());
        if (back != null) draw(matrices, model.body, back, vc, light);
        VoxelModel hat = CosmeticModels.get(l.hat());
        if (hat != null) draw(matrices, model.head, hat, vc, light);
    }

    private void draw(MatrixStack matrices, ModelPart bone, VoxelModel m, VertexConsumer vc, int light) {
        matrices.push();
        bone.rotate(matrices);
        m.render(matrices, vc, light, ctx);
        matrices.pop();
    }
}
