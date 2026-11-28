package com.reelsedition.client;

import com.reelsedition.content.cyber.CyberStationMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.player.Inventory;

public class CyberStationScreen extends AbstractContainerScreen<CyberStationMenu> {

    private static final int PANEL = 0xFFC6C6C6;
    private static final int SLOT = 0xFF8B8B8B;
    private static final int LABEL = 0xFF404040;

    public CyberStationScreen(
            CyberStationMenu menu, Inventory playerInventory, Component title) {
        super(
                menu,
                playerInventory,
                title,
                CyberStationMenu.GUI_WIDTH,
                CyberStationMenu.GUI_HEIGHT);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.fill(0, 0, imageWidth, imageHeight, PANEL);
        for (net.minecraft.world.inventory.Slot slot : menu.slots) {
            int x = slot.x - 1;
            int y = slot.y - 1;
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
                menu.slots.get(4).y - 12,
                ARGB.opaque(LABEL),
                false);
    }
}
