package com.reelsedition.content.machine;

import com.hbm.blocks.machine.MachineBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class CrateAddonBlock extends MachineBlock implements EntityBlock {

    public CrateAddonBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CrateAddonBlockEntity(pos, state);
    }
}
