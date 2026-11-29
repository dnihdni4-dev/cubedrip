package com.cubedrip.client.render;

import com.cubedrip.client.ClientCosmetics;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;

/** Részecske aurák - teljesen kliens oldalon, mindenki látja, akinél fent van a mod. */
public final class Auras {

    public static void tick(MinecraftClient mc) {
        ClientWorld world = mc.world;
        if (world == null || mc.isPaused()) return;
        Random r = world.random;
        for (AbstractClientPlayerEntity p : world.getPlayers()) {
            if (p.isInvisible() || p.isSpectator()) continue;
            String aura = ClientCosmetics.of(p).aura();
            if (aura.isEmpty()) continue;
            boolean self = p == mc.player && mc.options.getPerspective() == Perspective.FIRST_PERSON;
            if (self && r.nextInt(3) != 0) continue; // első személyben kevesebb, hogy ne zavarjon
            spawn(world, p, aura, r);
        }
    }

    private static void spawn(ClientWorld w, AbstractClientPlayerEntity p, String aura, Random r) {
        double x = p.getX(), y = p.getY(), z = p.getZ();
        int age = p.age;
        switch (aura) {
            case "snowfall" -> {
                if (age % 2 == 0)
                    w.addParticle(ParticleTypes.SNOWFLAKE, x + off(r, 0.6), y + 2.5, z + off(r, 0.6), 0, -0.03, 0);
            }
            case "hearts" -> {
                if (age % 9 == 0)
                    w.addParticle(ParticleTypes.HEART, x + off(r, 0.5), y + 1.9 + r.nextDouble() * 0.3, z + off(r, 0.5), 0, 0.02, 0);
            }
            case "flame_ring" -> {
                for (int i = 0; i < 2; i++) {
                    double a = age * 0.25 + i * Math.PI;
                    w.addParticle(ParticleTypes.FLAME, x + Math.cos(a) * 0.7, y + 0.1, z + Math.sin(a) * 0.7, 0, 0.01, 0);
                }
            }
            case "enchanted" -> {
                if (age % 2 == 0) {
                    double a = r.nextDouble() * Math.PI * 2;
                    w.addParticle(ParticleTypes.ENCHANT, x + Math.cos(a) * 1.2, y + 1.6 + r.nextDouble(), z + Math.sin(a) * 1.2,
                            -Math.cos(a) * 0.6, -0.4, -Math.sin(a) * 0.6);
                }
            }
            case "music" -> {
                if (age % 8 == 0)
                    w.addParticle(ParticleTypes.NOTE, x + off(r, 0.5), y + 2.1, z + off(r, 0.5), r.nextInt(25) / 24.0, 0, 0);
            }
            case "cherry" -> {
                if (age % 3 == 0)
                    w.addParticle(ParticleTypes.CHERRY_LEAVES, x + off(r, 1.0), y + 2.4, z + off(r, 1.0), 0, 0, 0);
            }
            case "soul_fire" -> {
                if (age % 2 == 0)
                    w.addParticle(ParticleTypes.SOUL_FIRE_FLAME, x + off(r, 0.4), y + 0.05, z + off(r, 0.4), 0, 0.04, 0);
            }
            case "stardust" -> {
                double a = age * 0.18;
                double h = 1.0 + MathHelper.sin(age * 0.07f) * 0.6;
                w.addParticle(ParticleTypes.END_ROD, x + Math.cos(a) * 0.8, y + h, z + Math.sin(a) * 0.8, 0, 0, 0);
            }
            case "totem" -> {
                if (age % 3 == 0)
                    w.addParticle(ParticleTypes.TOTEM_OF_UNDYING, x + off(r, 0.5), y + 0.2, z + off(r, 0.5),
                            off(r, 0.1), 0.15, off(r, 0.1));
            }
            default -> {
            }
        }
    }

    private static double off(Random r, double range) {
        return (r.nextDouble() - 0.5) * 2 * range;
    }

    private Auras() {}
}
