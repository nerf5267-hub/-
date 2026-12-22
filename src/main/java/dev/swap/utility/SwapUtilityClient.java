package dev.swap.utility;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

public final class SwapUtilityClient implements ClientModInitializer {
    public static boolean fullBrightEnabled = false;
    public static boolean xrayEnabled = false;
    public static boolean killAuraEnabled = false;
    public static boolean speedHackEnabled = false;
    public static SpeedMode speedMode = SpeedMode.NORMAL;

    private static final double KILL_AURA_RANGE = 4.2;
    private static int attackCooldownTicks = 0;
    private static boolean rightShiftWasDown = false;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
    }

    private void onClientTick(Minecraft client) {
        handleRightShiftMenu(client);

        if (client.player == null || client.level == null) {
            attackCooldownTicks = 0;
            return;
        }

        applySpeedHack(client.player);
        applyKillAura(client);
    }

    private void handleRightShiftMenu(Minecraft client) {
        if (client.getWindow() == null) {
            return;
        }
        long handle = client.getWindow().handle();
        boolean down = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
        if (down && !rightShiftWasDown && client.screen == null) {
            client.setScreen(new ClickGuiScreen());
        }
        rightShiftWasDown = down;
    }

    private void applySpeedHack(Player player) {
        if (!speedHackEnabled) {
            return;
        }
        Vec3 delta = player.getDeltaMovement();
        SpeedMode mode = speedMode != null ? speedMode : SpeedMode.NORMAL;
        double factor = mode.multiplier;
        double nx = delta.x * factor;
        double nz = delta.z * factor;

        if ("VERY_SLOW".equals(mode.name()) && (player.zza != 0.0f || player.xxa != 0.0f)) {
            nx = Math.max(-0.03, Math.min(0.03, nx));
            nz = Math.max(-0.03, Math.min(0.03, nz));
        }
        player.setDeltaMovement(nx, delta.y, nz);
    }

    private void applyKillAura(Minecraft client) {
        if (attackCooldownTicks > 0) {
            attackCooldownTicks--;
        }
        if (!killAuraEnabled || client.player == null || client.gameMode == null || client.level == null) {
            return;
        }
        if (attackCooldownTicks > 0 || client.player.getAttackStrengthScale(0.5f) < 0.95f) {
            return;
        }

        Player self = client.player;
        Mob target = null;
        double bestDistSq = KILL_AURA_RANGE * KILL_AURA_RANGE;

        for (Entity entity : client.level.entitiesForRendering()) {
            if (!(entity instanceof Mob mob) || entity == self || !mob.isAlive()) {
                continue;
            }
            double distSq = self.distanceToSqr(mob);
            if (distSq <= bestDistSq) {
                bestDistSq = distSq;
                target = mob;
            }
        }

        if (target != null) {
            client.gameMode.attack(self, target);
            attackCooldownTicks = 6;
        }
    }
}
