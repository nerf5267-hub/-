package com.dj.killaura;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Hand;

public class KillAuraLogic {
    private static final double RANGE = 4.0;   // радиус атаки
    private static final int COOLDOWN_TICKS = 10; // 0.5 сек
    private static int cooldown = 0;

    public static void tick(MinecraftClient client) {
        if (cooldown > 0) { cooldown--; return; }

        Entity target = null;
        double bestDist = RANGE * RANGE;

        for (Entity e : client.world.getEntities()) {
            if (!(e instanceof MobEntity)) continue;        // только мобы
            if (e == client.player) continue;
            if (!e.isAlive()) continue;

            double d = client.player.squaredDistanceTo(e);
            if (d <= bestDist) {
                bestDist = d;
                target = e;
            }
        }

        if (target != null) {
            // поворот камеры к цели
            client.player.lookAt(
                net.minecraft.entity.EntityAnchorArgumentType.EntityAnchor.EYES,
                target.getPos()
            );
            client.interactionManager.attackEntity(client.player, target);
            client.player.swingHand(Hand.MAIN_HAND);
            cooldown = COOLDOWN_TICKS;
        }
    }
}
