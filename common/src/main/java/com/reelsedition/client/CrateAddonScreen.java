package com.reelsedition.client;

import com.reelsedition.content.machine.CrateAddonMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.player.Inventory;

public class CrateAddonScreen extends AbstractContainerScreen<CrateAddonMenu> {

    private static final int PANEL = 0xFFC6C6C6;
    private static final int SLOT = 0xFF8B8B8B;
    private static final int LABEL = 0xFF404040;

    public CrateAddonScreen(
            CrateAddonMenu menu, Inventory playerInventory, Component title) {
        super(
                menu,
                playerInventory,
                title,
                CrateAddonMenu.GUI_WIDTH,
                CrateAddonMenu.GUI_HEIGHT);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.fill(0, 0, imageWidth, imageHeight, PANEL);
        for (int row = 0; row < CrateAddonMenu.ROWS; row++) {
            for (int col = 0; col < CrateAddonMenu.COLUMNS; col++) {
                int x = CrateAddonMenu.CRATE_X + col * 18;
                int y = CrateAddonMenu.CRATE_Y + row * 18;
                graphics.fill(x - 1, y - 1, x + 17, y + 17, SLOT);
            }
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                int x = 7 + col * 18;
                int y = CrateAddonMenu.PLAYER_INV_Y + row * 18 - 1;
                graphics.fill(x, y, x + 18, y + 18, SLOT);
            }
        }
        for (int col = 0; col < 9; col++) {
            int x = 7 + col * 18;
            int y = CrateAddonMenu.HOTBAR_Y - 1;
            graphics.fill(x, y, x + 18, y + 18, SLOT);
        }

        graphics.text(
                font,
                title,
                (imageWidth - font.width(title)) / 2,
                6,
                ARGB.opaque(LABEL),
                false);
        graphics.text(
                font,
                playerInventoryTitle,
                8,
                CrateAddonMenu.PLAYER_INV_Y - 12,
                ARGB.opaque(LABEL),
                false);
    }
}
