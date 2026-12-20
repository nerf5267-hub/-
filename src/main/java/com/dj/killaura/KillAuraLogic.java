package com.dj.killaura;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Hand;

public class KillAuraLogic {
    private static final double RANGE = 4.0;
    private static final int COOLDOWN_TICKS = 10;
    private static int cooldown = 0;

    public static void tick(MinecraftClient client) {
        if (cooldown > 0) { cooldown--; return; }

        Entity target = null;
        double bestDist = RANGE * RANGE;

        for (Entity e : client.world.getEntities()) {
            if (!(e instanceof MobEntity)) continue;
            if (!e.isAlive()) continue;
            double d = client.player.squaredDistanceTo(e);
            if (d <= bestDist) {
                bestDist = d;
                target = e;
            }
        }

        if (target != null) {
            client.interactionManager.attackEntity(client.player, target);
            client.player.swingHand(Hand.MAIN_HAND);
            cooldown = COOLDOWN_TICKS;
        }
    }
}
