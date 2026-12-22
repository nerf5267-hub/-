package dev.swap.utility;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ClickGuiScreen extends Screen {
    private static final int PANEL_W = 290;
    private static final int PANEL_H = 190;

    private int left;
    private int top;

    public ClickGuiScreen() {
        super(Component.literal("SwapUtility"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.left = (this.width - PANEL_W) / 2;
        this.top = (this.height - PANEL_H) / 2;

        graphics.fill(left, top, left + PANEL_W, top + PANEL_H, 0xE012141A);
        graphics.renderOutline(left, top, PANEL_W, PANEL_H, 0xFF55FFFF);

        graphics.drawString(this.font, "SwapUtility [Right Shift]", left + 12, top + 10, 0xFF55FFFF, true);

        drawRow(graphics, left + 12, top + 34, "1. KillAura (выбор/вкл)", SwapUtilityClient.killAuraEnabled);
        drawRow(graphics, left + 12, top + 56, "2. FullBright", SwapUtilityClient.fullBrightEnabled);
        drawRow(graphics, left + 12, top + 78, "3. X-Ray", SwapUtilityClient.xrayEnabled);
        drawRow(graphics, left + 12, top + 100, "4. SpeedHack (выбор/вкл)", SwapUtilityClient.speedHackEnabled);

        SpeedMode mode = SwapUtilityClient.speedMode != null ? SwapUtilityClient.speedMode : SpeedMode.NORMAL;
        graphics.drawString(this.font, "5. Режим SpeedHack:", left + 12, top + 126, 0xFFFFAA55, true);
        graphics.drawString(this.font, mode.label, left + 132, top + 126, 0xFFFFFFFF, true);

        graphics.drawString(
            this.font,
            "Клик или 1-4: вкл/выкл | 5: режим | Esc: закрыть",
            left + 12,
            top + PANEL_H - 20,
            0xFFAAAAAA,
            false
        );

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void drawRow(GuiGraphics graphics, int x, int y, String name, boolean enabled) {
        graphics.drawString(this.font, name, x, y, 0xFFFFFFFF, true);
        graphics.drawString(
            this.font,
            enabled ? "[ON]" : "[OFF]",
            x + 215,
            y,
            enabled ? 0xFF55FF55 : 0xFFFF5555,
            true
        );
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            if (hitRow(mouseX, mouseY, top + 34)) {
                SwapUtilityClient.killAuraEnabled = !SwapUtilityClient.killAuraEnabled;
                return true;
            }
            if (hitRow(mouseX, mouseY, top + 56)) {
                SwapUtilityClient.fullBrightEnabled = !SwapUtilityClient.fullBrightEnabled;
                return true;
            }
            if (hitRow(mouseX, mouseY, top + 78)) {
                toggleXray();
                return true;
            }
            if (hitRow(mouseX, mouseY, top + 100)) {
                SwapUtilityClient.speedHackEnabled = !SwapUtilityClient.speedHackEnabled;
                return true;
            }
            if (hitRow(mouseX, mouseY, top + 126)) {
                cycleSpeedMode();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean hitRow(double mouseX, double mouseY, int rowY) {
        return mouseX >= left + 8 && mouseX <= left + PANEL_W - 8 && mouseY >= rowY - 3 && mouseY <= rowY + 14;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        switch (keyCode) {
            case 49 -> { // 1
                SwapUtilityClient.killAuraEnabled = !SwapUtilityClient.killAuraEnabled;
                return true;
            }
            case 50 -> { // 2
                SwapUtilityClient.fullBrightEnabled = !SwapUtilityClient.fullBrightEnabled;
                return true;
            }
            case 51 -> { // 3
                toggleXray();
                return true;
            }
            case 52 -> { // 4
                SwapUtilityClient.speedHackEnabled = !SwapUtilityClient.speedHackEnabled;
                return true;
            }
            case 53 -> { // 5
                cycleSpeedMode();
                return true;
            }
            default -> {
                return super.keyPressed(keyCode, scanCode, modifiers);
            }
        }
    }

    private void toggleXray() {
        SwapUtilityClient.xrayEnabled = !SwapUtilityClient.xrayEnabled;
        if (this.minecraft != null && this.minecraft.levelRenderer != null) {
            this.minecraft.levelRenderer.allChanged();
        }
    }

    private void cycleSpeedMode() {
        if (SwapUtilityClient.speedMode != null) {
            SwapUtilityClient.speedMode = SwapUtilityClient.speedMode.next();
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
