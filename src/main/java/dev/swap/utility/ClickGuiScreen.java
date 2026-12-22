package dev.swap.utility;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ClickGuiScreen extends Screen {
    public ClickGuiScreen() {
        super(Component.literal("SwapUtility"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
