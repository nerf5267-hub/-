package dev.swap.utility;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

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
        boolean down = isRightShiftDown(client);
        if (down && !rightShiftWasDown && !hasOpenScreen(client)) {
            openScreen(client, new ClickGuiScreen());
        }
        rightShiftWasDown = down;
    }

    private boolean hasOpenScreen(Minecraft client) {
        try {
            Field field = client.getClass().getField("screen");
            return field.get(client) != null;
        } catch (ReflectiveOperationException ignored) {
            try {
                Field field = client.getClass().getDeclaredField("screen");
                field.setAccessible(true);
                return field.get(client) != null;
            } catch (ReflectiveOperationException ignoredInner) {
                return false;
            }
        }
    }

    private boolean isRightShiftDown(Minecraft client) {
        try {
            Object window = client.getWindow();
            if (window == null) {
                return false;
            }
            long handle = extractWindowHandle(window);
            if (handle == 0L) {
                return false;
            }
            Class<?> glfwClass = Class.forName("org.lwjgl.glfw.GLFW");
            Method glfwGetKey = glfwClass.getMethod("glfwGetKey", long.class, int.class);
            int keyRightShift = glfwClass.getField("GLFW_KEY_RIGHT_SHIFT").getInt(null);
            int glfwPress = glfwClass.getField("GLFW_PRESS").getInt(null);
            Object state = glfwGetKey.invoke(null, handle, keyRightShift);
            return state instanceof Integer code && code == glfwPress;
        } catch (ReflectiveOperationException ignored) {
            return false;
        }
    }

    private long extractWindowHandle(Object window) throws ReflectiveOperationException {
        for (String name : new String[] {"handle", "getWindow"}) {
            try {
                Method m = window.getClass().getMethod(name);
                Object val = m.invoke(window);
                if (val instanceof Long l) {
                    return l;
                }
            } catch (NoSuchMethodException ignored) {
            }
        }
        return 0L;
    }

    private void openScreen(Minecraft client, Screen screen) {
        try {
            Method m = client.getClass().getMethod("setScreen", Screen.class);
            m.invoke(client, screen);
        } catch (ReflectiveOperationException ignored) {
        }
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
