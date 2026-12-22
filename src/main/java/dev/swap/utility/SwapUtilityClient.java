package dev.swap.utility;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;

public class SwapUtilityClient implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("SwapUtility");
    private static KeyMapping openMenuKey;
    private static boolean prevRightShiftDown = false;

    @Override
    public void onInitializeClient() {
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.swaputility.menu",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
        LOGGER.info("SwapUtilityClient initialized");
    }

    private void onClientTick(Minecraft client) {
        if (client == null) {
            return;
        }

        boolean triggeredByMapping = false;
        while (openMenuKey.consumeClick()) {
            triggeredByMapping = true;
        }

        boolean rightShiftDown = isRightShiftDown(client);
        boolean triggeredByGlfw = rightShiftDown && !prevRightShiftDown;
        prevRightShiftDown = rightShiftDown;

        if (!triggeredByMapping && !triggeredByGlfw) {
            return;
        }

        LOGGER.info("Right Shift pressed (mapping={}, glfw={})", triggeredByMapping, triggeredByGlfw);

        if (client.screen != null) {
            return;
        }

        openClickGui(client);
    }

    private boolean isRightShiftDown(Minecraft client) {
        long handle = extractWindowHandle(client.getWindow());
        if (handle == 0L) {
            return false;
        }
        try {
            return GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
        } catch (Throwable t) {
            return false;
        }
    }

    private long extractWindowHandle(Object window) {
        if (window == null) {
            return 0L;
        }
        for (String name : new String[]{"handle", "getWindow", "getHandle", "window"}) {
            try {
                Method m = window.getClass().getMethod(name);
                Object val = m.invoke(window);
                if (val instanceof Long l && l != 0L) {
                    return l;
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }
        return 0L;
    }

    private void openClickGui(Minecraft client) {
        try {
            Class<?> guiClass = Class.forName("dev.swap.utility.ClickGuiScreen");
            Object screenObj = guiClass.getDeclaredConstructor().newInstance();
            if (screenObj instanceof Screen screen) {
                client.setScreen(screen);
                LOGGER.info("Opened ClickGuiScreen");
            }
        } catch (Throwable t) {
            LOGGER.error("Failed to open ClickGuiScreen", t);
        }
    }
}
