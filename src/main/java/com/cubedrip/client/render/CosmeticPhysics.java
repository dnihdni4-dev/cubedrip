package com.cubedrip.client.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Egyszerű rugós "másodlagos mozgás" minden játékosra: ha elindulsz, megállsz, fordulsz vagy ugrasz,
 * a sapkák lógó részei, a pomponok, a palást és a szárnyak késleltetve, rugózva követik.
 */
public final class CosmeticPhysics {

    private static final class Spring {
        float swing, swingV, roll, rollV, bounce, bounceV;
        float pSwing, pRoll, pBounce;
        float lastYaw;
        boolean init;
    }

    private static final Map<UUID, Spring> SPRINGS = new ConcurrentHashMap<>();

    public static void tick(MinecraftClient mc) {
        if (mc.world == null || mc.isPaused()) return;
        SPRINGS.keySet().removeIf(id -> mc.world.getPlayerByUuid(id) == null);
        for (PlayerEntity p : mc.world.getPlayers()) {
            Spring s = SPRINGS.computeIfAbsent(p.getUuid(), k -> new Spring());
            s.pSwing = s.swing;
            s.pRoll = s.roll;
            s.pBounce = s.bounce;

            float yaw = p.bodyYaw;
            if (!s.init) {
                s.lastYaw = yaw;
                s.init = true;
            }
            float yawDelta = MathHelper.wrapDegrees(yaw - s.lastYaw);
            s.lastYaw = yaw;

            Vec3d v = p.getPos().subtract(p.prevX, p.prevY, p.prevZ);
            double rad = Math.toRadians(yaw);
            double fwd = -Math.sin(rad) * v.x + Math.cos(rad) * v.z;
            double side = Math.cos(rad) * v.x + Math.sin(rad) * v.z;

            float targetSwing = MathHelper.clamp((float) (fwd * 190.0), -25f, 65f);
            float targetRoll = MathHelper.clamp((float) (-side * 140.0) - yawDelta * 1.6f, -45f, 45f);
            float targetBounce = MathHelper.clamp((float) (-v.y * 120.0), -40f, 50f);

            s.swingV += (targetSwing - s.swing) * 0.22f - s.swingV * 0.30f;
            s.swing += s.swingV;
            s.rollV += (targetRoll - s.roll) * 0.20f - s.rollV * 0.28f;
            s.roll += s.rollV;
            s.bounceV += (targetBounce - s.bounce) * 0.25f - s.bounceV * 0.32f;
            s.bounce += s.bounceV;
        }
    }

    /** Kitölti a ctx fizika mezőit (tickDelta-val simítva). */
    public static void fill(PlayerEntity p, float tickDelta, AnimCtx ctx) {
        Spring s = SPRINGS.get(p.getUuid());
        if (s == null) {
            ctx.swing = ctx.roll = ctx.bounce = 0;
            return;
        }
        ctx.swing = MathHelper.lerp(tickDelta, s.pSwing, s.swing);
        ctx.roll = MathHelper.lerp(tickDelta, s.pRoll, s.roll);
        ctx.bounce = MathHelper.lerp(tickDelta, s.pBounce, s.bounce);
    }

    public static void clear() {
        SPRINGS.clear();
    }

    private CosmeticPhysics() {}
}
