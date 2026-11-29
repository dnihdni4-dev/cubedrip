package com.cubedrip.client.anim;

import com.cubedrip.net.CosmeticNetworking.EmoteC2S;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Ki mit táncol éppen + a minta rárakása a játékos modellre. */
public final class EmoteManager {

    private static final float BLEND_IN = 4f, BLEND_OUT = 5f;
    private static final float DEG = (float) (Math.PI / 180.0);

    private static final class State {
        final Emote emote;
        final float start;
        float stop = -1;

        State(Emote emote, float start) {
            this.emote = emote;
            this.start = start;
        }
    }

    private static final Map<UUID, State> STATES = new ConcurrentHashMap<>();
    private static Perspective savedPerspective = null;
    private static final float[] SAMPLE = new float[Emote.CHANNELS];

    // ------------------------------------------------------------ indítás / megállítás

    /** Saját tánc: helyben elindul + elküldjük a szervernek, kamera átvált elölnézetbe. */
    public static void playLocal(String id) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || Emotes.get(id) == null) return;
        play(mc.player, id);
        if (savedPerspective == null) {
            savedPerspective = mc.options.getPerspective();
            mc.options.setPerspective(Perspective.THIRD_PERSON_FRONT);
        }
        if (ClientPlayNetworking.canSend(EmoteC2S.ID)) ClientPlayNetworking.send(new EmoteC2S(id));
    }

    public static void stopLocal() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        State s = STATES.get(mc.player.getUuid());
        if (s == null || s.stop >= 0) return;
        stop(mc.player);
        if (ClientPlayNetworking.canSend(EmoteC2S.ID)) ClientPlayNetworking.send(new EmoteC2S(""));
    }

    public static void play(PlayerEntity player, String id) {
        Emote e = Emotes.get(id);
        if (e == null) return;
        STATES.put(player.getUuid(), new State(e, player.age));
    }

    public static void stop(PlayerEntity player) {
        State s = STATES.get(player.getUuid());
        if (s != null && s.stop < 0) s.stop = player.age;
    }

    public static boolean isDancing(PlayerEntity player) {
        State s = STATES.get(player.getUuid());
        return s != null && s.stop < 0;
    }

    public static String current(PlayerEntity player) {
        State s = STATES.get(player.getUuid());
        return s == null || s.stop >= 0 ? null : s.emote.id;
    }

    public static void clear() {
        STATES.clear();
        restorePerspective();
    }

    // ------------------------------------------------------------ tick

    public static void tick(MinecraftClient mc) {
        if (mc.world == null) return;
        STATES.entrySet().removeIf(entry -> {
            PlayerEntity p = mc.world.getPlayerByUuid(entry.getKey());
            if (p == null) return true;
            State s = entry.getValue();
            float now = p.age;
            if (s.stop >= 0 && now - s.stop > BLEND_OUT) return true;
            return !s.emote.loop && now - s.start > s.emote.length;
        });

        if (mc.player != null) {
            State mine = STATES.get(mc.player.getUuid());
            // mozgás / ugrás / guggolás megszakítja a táncot
            if (mine != null && mine.stop < 0 && mc.currentScreen == null) {
                var in = mc.player.input;
                if (in != null && (Math.abs(in.movementForward) > 0.01f || Math.abs(in.movementSideways) > 0.01f
                        || in.jumping || in.sneaking)) {
                    stopLocal();
                }
            }
            if (mine == null && savedPerspective != null) restorePerspective();
        }
    }

    private static void restorePerspective() {
        if (savedPerspective != null) {
            MinecraftClient.getInstance().options.setPerspective(savedPerspective);
            savedPerspective = null;
        }
    }

    // ------------------------------------------------------------ mintavétel

    /** @return súly (0 = nincs tánc), és SAMPLE kitöltve */
    private static float sample(PlayerEntity player, float animationProgress) {
        State s = STATES.get(player.getUuid());
        if (s == null) return 0f;
        float t = animationProgress - s.start;
        if (t < 0) t = 0;
        float w = smooth(t / BLEND_IN);
        if (!s.emote.loop) w = Math.min(w, smooth((s.emote.length - t) / BLEND_OUT));
        if (s.stop >= 0) w = Math.min(w, smooth(1f - (animationProgress - s.stop) / BLEND_OUT));
        if (w <= 0.0001f) return 0f;
        s.emote.sample(t, SAMPLE);
        SAMPLE[Emote.ROOT_YAW] = MathHelper.wrapDegrees(SAMPLE[Emote.ROOT_YAW]);
        return w;
    }

    private static float smooth(float x) {
        x = MathHelper.clamp(x, 0f, 1f);
        return x * x * (3f - 2f * x);
    }

    /** PlayerEntityModel.setAngles végén hívódik. */
    public static void applyToModel(PlayerEntityModel<?> model, PlayerEntity player, float animationProgress) {
        if (animationProgress <= 0f) return; // első személyű kar rajzolás - nem bántjuk
        float w = sample(player, animationProgress);
        if (w <= 0f) return;

        blend(model.head, Emote.HEAD, w);
        blend(model.body, Emote.BODY, w);
        blend(model.rightArm, Emote.RIGHT_ARM, w);
        blend(model.leftArm, Emote.LEFT_ARM, w);
        blend(model.rightLeg, Emote.RIGHT_LEG, w);
        blend(model.leftLeg, Emote.LEFT_LEG, w);

        // test csavarás -> a vállak is fordulnak vele
        float by = SAMPLE[Emote.BODY + 1] * DEG * w;
        if (Math.abs(by) > 0.0001f) {
            float c = MathHelper.cos(by), sn = MathHelper.sin(by);
            model.rightArm.pivotX = -5f * c;
            model.rightArm.pivotZ = 5f * sn;
            model.leftArm.pivotX = 5f * c;
            model.leftArm.pivotZ = -5f * sn;
        }

        model.hat.copyTransform(model.head);
        model.jacket.copyTransform(model.body);
        model.rightSleeve.copyTransform(model.rightArm);
        model.leftSleeve.copyTransform(model.leftArm);
        model.rightPants.copyTransform(model.rightLeg);
        model.leftPants.copyTransform(model.leftLeg);
    }

    private static void blend(ModelPart part, int ch, float w) {
        part.pitch = MathHelper.lerp(w, part.pitch, SAMPLE[ch] * DEG);
        part.yaw = MathHelper.lerp(w, part.yaw, SAMPLE[ch + 1] * DEG);
        part.roll = MathHelper.lerp(w, part.roll, SAMPLE[ch + 2] * DEG);
    }

    /** LivingEntityRenderer.setupTransforms végén: ugrás / pörgés az egész testen. */
    public static void applyRoot(PlayerEntity player, MatrixStack matrices, float animationProgress) {
        float w = sample(player, animationProgress);
        if (w <= 0f) return;
        float y = SAMPLE[Emote.ROOT_Y] * w;
        float yaw = SAMPLE[Emote.ROOT_YAW] * w;
        if (y != 0f) matrices.translate(0f, y / 16f, 0f);
        if (yaw != 0f) matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
    }

    private EmoteManager() {}
}
