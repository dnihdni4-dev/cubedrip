package com.cubedrip.client.render;

import net.minecraft.util.math.MathHelper;

/** Minden, amiből egy kozmetikum animációja dolgozhat. */
public final class AnimCtx {
    /** idő tickben (törtrésszel) */
    public float time;
    /** járás erőssége 0..1 és fázisa */
    public float limb, limbAngle;
    /** rugós fizika kimenete fokban: + swing = hátra/fel lendül (előre haladáskor), roll = oldalra */
    public float swing, roll;
    /** függőleges lendület (ugrás/esés) fokban */
    public float bounce;
    /** fej dőlése fokban (+ = lefelé néz) - a lógó részek ezt részben kompenzálják */
    public float headPitch;
    public boolean sneaking;

    public static final AnimCtx STILL = new AnimCtx();

    public AnimCtx set(float time, float limb, float limbAngle, float swing, float roll, float bounce,
                       float headPitch, boolean sneaking) {
        this.time = time;
        this.limb = limb;
        this.limbAngle = limbAngle;
        this.swing = swing;
        this.roll = roll;
        this.bounce = bounce;
        this.headPitch = headPitch;
        this.sneaking = sneaking;
        return this;
    }

    /** lépésenkénti rugózás (-1..1), mint a karok lengése */
    public float step() {
        return MathHelper.sin(limbAngle * 0.6662f * 2f) * limb;
    }

    public float sin(double speed) {
        return MathHelper.sin(time * (float) speed);
    }

    public float cos(double speed) {
        return MathHelper.cos(time * (float) speed);
    }

    /** ritka, rövid rándulás (pl. cicafül) - 0 vagy 1 körüli érték */
    public float twitch(double period) {
        float t = (float) (time % period);
        return t < 3f ? MathHelper.sin(t / 3f * (float) Math.PI) : 0f;
    }
}
