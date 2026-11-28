package com.reelsedition.content.machine;

import com.reelsedition.ReelsMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class CrateAddonMenu extends AbstractContainerMenu {

    public static final int COLUMNS = 9;
    public static final int ROWS = 8;
    public static final int CRATE_X = 8;
    public static final int CRATE_Y = 18;
    public static final int PLAYER_INV_Y = CRATE_Y + ROWS * 18 + 14;
    public static final int HOTBAR_Y = PLAYER_INV_Y + 58;
    public static final int GUI_WIDTH = 176;
    public static final int GUI_HEIGHT = HOTBAR_Y + 24;

    private final Container container;

    public CrateAddonMenu(int id, Inventory playerInventory) {
        this(id, playerInventory, new SimpleContainer(CrateAddonBlockEntity.SLOTS));
    }

    public CrateAddonMenu(int id, Inventory playerInventory, Container container) {
        super(ReelsMenus.CRATE_ADDON.get(), id);
        checkContainerSize(container, CrateAddonBlockEntity.SLOTS);
        this.container = container;

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLUMNS; col++) {
                addSlot(
                        new Slot(
                                container,
                                col + row * COLUMNS,
                                CRATE_X + col * 18,
                                CRATE_Y + row * 18));
            }
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, PLAYER_INV_Y + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, HOTBAR_Y));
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

        int crateSlots = CrateAddonBlockEntity.SLOTS;
        if (index < crateSlots) {
            if (!moveItemStackTo(stack, crateSlots, slots.size(), true)) return ItemStack.EMPTY;
        } else {
            if (!moveItemStackTo(stack, 0, crateSlots, false)) return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return result;
    }
}
