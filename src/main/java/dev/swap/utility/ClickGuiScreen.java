package dev.swap.utility;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ClickGuiScreen extends Screen {
    private Button killAuraButton;
    private Button speedHackButton;
    private Button speedModeButton;

    public ClickGuiScreen() {
        super(Component.literal("SwapUtility"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int startY = this.height / 2 - 48;
        int w = 240;
        int h = 24;

        killAuraButton = Button.builder(killAuraLabel(), btn -> {
            SwapUtilityClient.killAuraEnabled = !SwapUtilityClient.killAuraEnabled;
            btn.setMessage(killAuraLabel());
        }).bounds(centerX - w / 2, startY, w, h).build();

        speedHackButton = Button.builder(speedHackLabel(), btn -> {
            SwapUtilityClient.speedHackEnabled = !SwapUtilityClient.speedHackEnabled;
            btn.setMessage(speedHackLabel());
        }).bounds(centerX - w / 2, startY + 32, w, h).build();

        speedModeButton = Button.builder(speedModeLabel(), btn -> {
            SpeedMode current = SwapUtilityClient.speedMode != null ? SwapUtilityClient.speedMode : SpeedMode.NORMAL;
            SwapUtilityClient.speedMode = current.next();
            btn.setMessage(speedModeLabel());
        }).bounds(centerX - w / 2, startY + 64, w, h).build();

        this.addRenderableWidget(killAuraButton);
        this.addRenderableWidget(speedHackButton);
        this.addRenderableWidget(speedModeButton);
    }

    private Component killAuraLabel() {
        return Component.literal("KillAura: " + (SwapUtilityClient.killAuraEnabled ? "ON" : "OFF"));
    }

    private Component speedHackLabel() {
        return Component.literal("SpeedHack: " + (SwapUtilityClient.speedHackEnabled ? "ON" : "OFF"));
    }

    private Component speedModeLabel() {
        SpeedMode mode = SwapUtilityClient.speedMode != null ? SwapUtilityClient.speedMode : SpeedMode.NORMAL;
        return Component.literal("Режим: " + mode.label);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
