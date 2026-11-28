package com.reelsedition.compat;

import com.hbm.world.bulk.BulkBindings;
import com.reelsedition.content.machine.FentReactorBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class ReelsBulkBindings implements BulkBindings {

    @Override
    public Class<?>[] types() {
        return new Class<?>[] {FentReactorBlock.class};
    }

    @Override
    public boolean relevant(int kind, BlockState state) {
        return false;
    }
}
