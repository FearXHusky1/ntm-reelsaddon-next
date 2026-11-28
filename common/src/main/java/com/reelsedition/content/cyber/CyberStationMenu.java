package com.reelsedition.content.cyber;

import com.reelsedition.ReelsMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class CyberStationMenu extends AbstractContainerMenu {

    public static final int GUI_WIDTH = 176;
    public static final int GUI_HEIGHT = 166;

    private final Container container;

    public CyberStationMenu(int id, Inventory playerInventory) {
        this(id, playerInventory, new SimpleContainer(CyberStationBlockEntity.SLOTS));
    }

    public CyberStationMenu(int id, Inventory playerInventory, Container container) {
        super(ReelsMenus.CYBER_STATION.get(), id);
        checkContainerSize(container, CyberStationBlockEntity.SLOTS);
        this.container = container;

        addSlot(new Slot(container, 0, 80, 35));
        addSlot(new Slot(container, 1, 44, 35));
        addSlot(new Slot(container, 2, 80, 11));
        addSlot(new Slot(container, 3, 116, 35));

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot == null || !slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        result = stack.copy();

        if (index < CyberStationBlockEntity.SLOTS) {
            if (!moveItemStackTo(stack, CyberStationBlockEntity.SLOTS, slots.size(), true))
                return ItemStack.EMPTY;
        } else {
            if (!moveItemStackTo(stack, 0, CyberStationBlockEntity.SLOTS, false))
                return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return result;
    }
}
