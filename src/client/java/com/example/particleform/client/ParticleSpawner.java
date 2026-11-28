package com.example.particleform.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.random.Random;
import org.joml.Vector3f;

public final class ParticleSpawner {
    // Orange / brown palette like the video.
    private static final Vector3f[] PALETTE = {
            new Vector3f(0.95f, 0.45f, 0.10f),
            new Vector3f(0.85f, 0.30f, 0.05f),
            new Vector3f(0.98f, 0.62f, 0.30f),
            new Vector3f(0.55f, 0.25f, 0.12f),
            new Vector3f(0.80f, 0.50f, 0.35f)
    };

    private ParticleSpawner() {}

    public static void tick(MinecraftClient mc) {
        ClientWorld world = mc.world;
        PlayerEntity p = mc.player;
        if (world == null || p == null) return;
        if (p.isSpectator()) return;

        switch (FormState.form) {
            case HUMAN -> {}
            case SWARM -> swarm(world, p);
            case CUBE -> cube(world, p);
            case DISGUISED -> disguised(world, p);
        }
    }

    private static DustParticleEffect dust(Random r) {
        return new DustParticleEffect(PALETTE[r.nextInt(PALETTE.length)], 0.7f + r.nextFloat() * 0.5f);
    }

    /** Cloud of particles drifting inside the player's body volume. */
    private static void swarm(ClientWorld world, PlayerEntity p) {
        Random r = world.random;
        double h = p.getHeight();
        double t = p.age * 0.15;
        for (int i = 0; i < 14; i++) {
            double y = r.nextDouble() * h;
            double angle = r.nextDouble() * Math.PI * 2 + t;
            // Wider around the chest, narrower at the head.
            double rad = (0.15 + r.nextDouble() * 0.30) * (y > h * 0.75 ? 0.7 : 1.0);
            double x = p.getX() + Math.cos(angle) * rad;
            double z = p.getZ() + Math.sin(angle) * rad;
            world.addParticle(dust(r), x, p.getY() + y, z,
                    (r.nextDouble() - 0.5) * 0.01, (r.nextDouble() - 0.5) * 0.01, (r.nextDouble() - 0.5) * 0.01);
        }
    }

    /** Particles packed on the surface of a cube sitting on the player's feet. */
    private static void cube(ClientWorld world, PlayerEntity p) {
        Random r = world.random;
        double half = 0.4;
        double cy = p.getY() + half;
        for (int i = 0; i < 26; i++) {
            double[] v = {r.nextDouble() * 2 - 1, r.nextDouble() * 2 - 1, r.nextDouble() * 2 - 1};
            int face = r.nextInt(3);
            v[face] = r.nextBoolean() ? 1 : -1;
            world.addParticle(dust(r),
                    p.getX() + v[0] * half, cy + v[1] * half, p.getZ() + v[2] * half, 0, 0, 0);
        }
    }

    /** Fills a 1x1x1 cube with particles using the picked block's own texture. */
    private static void disguised(ClientWorld world, PlayerEntity p) {
        if (FormState.disguise == null) return;
        Random r = world.random;
        BlockStateParticleEffect effect = new BlockStateParticleEffect(ParticleTypes.BLOCK, FormState.disguise);
        for (int i = 0; i < 40; i++) {
            double x = p.getX() + (r.nextDouble() - 0.5) * 0.95;
            double y = p.getY() + r.nextDouble() * 0.95;
            double z = p.getZ() + (r.nextDouble() - 0.5) * 0.95;
            world.addParticle(effect, x, y, z, 0, 0, 0);
        }
    }
}
