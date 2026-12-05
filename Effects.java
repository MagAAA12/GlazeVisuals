package com.example.visual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

public class Effects {
    private static boolean wasOnGround = true;
    private static double lastX;
    private static double lastZ;

    public static void tick(MinecraftClient mc) {
        ClientPlayerEntity player = mc.player;
        ClientWorld world = mc.world;
        if (player == null || world == null || mc.isPaused()) return;
        Config cfg = Config.get();

        // Кольцо при прыжке: оторвались от земли и летим вверх
        boolean onGround = player.isOnGround();
        if (cfg.jumpCircle && wasOnGround && !onGround && player.getVelocity().y > 0) {
            ring(world, new DustParticleEffect(cfg.rgb(), 1.0f),
                    player.getX(), player.getY() + 0.05, player.getZ(), 0.9, 40);
        }
        wasOnGround = onGround;

        double dx = player.getX() - lastX;
        double dz = player.getZ() - lastZ;
        lastX = player.getX();
        lastZ = player.getZ();
        if (cfg.trail && dx * dx + dz * dz > 0.005) {
            world.addParticleClient(new DustParticleEffect(cfg.rgb(), 0.8f),
                    player.getX(), player.getY() + 0.1, player.getZ(), 0, 0, 0);
        }

        // Шляпа из частиц, видна только от третьего лица (F5)
        if (cfg.chinaHat && !mc.options.getPerspective().isFirstPerson() && player.age % 3 == 0) {
            DustParticleEffect dust = new DustParticleEffect(cfg.rgb(), 0.35f);
            double top = player.getY() + player.getHeight() + 0.05;
            for (int i = 0; i < 4; i++) {
                ring(world, dust, player.getX(), top + i * 0.08, player.getZ(), 0.55 - i * 0.16, 24 - i * 6);
            }
        }
    }

    public static void hit(Entity target) {
        ClientWorld world = MinecraftClient.getInstance().world;
        if (world == null) return;
        DustParticleEffect dust = new DustParticleEffect(Config.get().rgb(), 1.0f);
        double y = target.getY() + target.getHeight() / 2;
        for (int i = 0; i < 20; i++) {
            double vx = Math.random() - 0.5;
            double vy = Math.random() - 0.3;
            double vz = Math.random() - 0.5;
            world.addParticleClient(dust, target.getX() + vx, y + vy, target.getZ() + vz, 0, 0, 0);
            if (i % 2 == 0) {
                world.addParticleClient(ParticleTypes.CRIT, target.getX(), y, target.getZ(), vx, vy, vz);
            }
        }
    }

    private static void ring(ClientWorld world, ParticleEffect effect,
                             double x, double y, double z, double radius, int points) {
        for (int i = 0; i < points; i++) {
            double angle = Math.PI * 2 * i / points;
            world.addParticleClient(effect,
                    x + Math.cos(angle) * radius, y, z + Math.sin(angle) * radius, 0, 0, 0);
        }
    }
}
