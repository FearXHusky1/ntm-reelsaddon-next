package com.reelsedition.content.machine;

import com.hbm.blockentity.MachineBlockEntity;
import com.reelsedition.ReelsBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;

public class CrateAddonBlockEntity extends MachineBlockEntity implements MenuProvider {

    public static final int SLOTS = 72;

    public CrateAddonBlockEntity(BlockPos pos, BlockState state) {
        super(ReelsBlocks.CRATE_ADDON_BE.get(), pos, state, SLOTS);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.reelsedition.crate_addon");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new CrateAddonMenu(id, inventory, this);
    }
}
