package com.reelsedition.content.machine;

import com.hbm.blocks.TickingEntityBlock;
import com.hbm.blocks.multiblock.MultiblockCellBlock;
import com.hbm.blocks.multiblock.MultiblockCoreBlock;
import com.hbm.blocks.multiblock.MultiblockLayout;
import com.hbm.blocks.multiblock.MultiblockMaskTable;
import com.hbm.capability.CapabilityBlock;
import com.hbm.capability.MachineCaps;
import com.hbm.interfaces.LookOverlay;
import com.hbm.interfaces.LookOverlayProvider;
import com.reelsedition.ReelsBlocks;
import com.reelsedition.ReelsItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

public class FentReactorBlock extends MultiblockCoreBlock
        implements EntityBlock, TickingEntityBlock, LookOverlayProvider, CapabilityBlock {

    public static final int RADIUS = 1;

    public static final int HEIGHT = 3;

    public FentReactorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MachineCaps caps() {

        return MachineCaps.of(ReelsBlocks.FENT_REACTOR_BE)
                .powerOut()
                .itemsAtCells()
                .fluidIn()
                .fluidOut();
    }

    @Override
    public int cellSound() {
        return MultiblockCellBlock.SOUND_METAL;
    }

    @Override
    protected MultiblockLayout runtimeLayout(int declaredCaps) {
        MultiblockMaskTable.Builder table =
                MultiblockMaskTable.builder().cell(0, 0, 0, MASK_ALL, ROLE_ALL);
        long[] offsets = new long[HEIGHT * (2 * RADIUS + 1) * (2 * RADIUS + 1) - 1];
        int at = 0;
        for (int y = 0; y < HEIGHT; y++) {
            for (int z = -RADIUS; z <= RADIUS; z++) {
                for (int x = -RADIUS; x <= RADIUS; x++) {
                    if (x == 0 && y == 0 && z == 0) continue;
                    table.cell(x, y, z, MASK_ALL, ROLE_ALL);
                    offsets[at++] = BlockPos.asLong(x, y, z);
                }
            }
        }

        int[] dimensions = new int[] {HEIGHT - 1, 0, RADIUS, RADIUS, RADIUS, RADIUS};
        int[] preview = new int[] {HEIGHT - 1, 0, RADIUS, RADIUS, RADIUS, RADIUS, 0, 0, 0};
        return MultiblockLayout.uniform(
                declaredCaps,
                table.build(),
                offsets,
                new MultiblockLayout.Placement(dimensions, 0, 0, preview, new double[0]));
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FentReactorBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useItemOnAtCore(
            ItemStack stack,
            BlockState coreState,
            Level level,
            BlockPos core,
            Player player,
            InteractionHand hand,
            BlockHitResult hit) {
        if (!(level.getBlockEntity(core) instanceof FentReactorBlockEntity reactor))
            return InteractionResult.PASS;
        if (!stack.is(ReelsItems.FENT_POWDER.get())) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        ItemStack slot = reactor.getItem(FentReactorBlockEntity.SLOT_FUEL);
        if (slot.isEmpty()) {
            reactor.setItem(FentReactorBlockEntity.SLOT_FUEL, stack.split(1));
        } else if (slot.is(ReelsItems.FENT_POWDER.get()) && slot.getCount() < 64) {
            slot.grow(1);
            stack.shrink(1);
        } else {
            return InteractionResult.PASS;
        }
        reactor.setChanged();
        return InteractionResult.CONSUME;
    }

    @Override
    public void buildLookOverlay(Level level, BlockPos pos, LookOverlay card) {
        if (!(level.getBlockEntity(pos) instanceof FentReactorBlockEntity reactor)) return;

        int fuel = reactor.syncedFuel;
        int seconds =
                (reactor.burnTime + fuel * FentReactorBlockEntity.MAX_BURN_TIME) / 20;
        card.title(Component.translatable("block.reelsedition.fent_reactor"));
        if (reactor.burnTime > 0) {

            long hePerSecond = reactor.hePerSecond;
            String rate =
                    hePerSecond >= 1_000_000
                            ? String.format("%.1fM HE/s", hePerSecond / 1_000_000.0)
                            : String.format("%.0fk HE/s", hePerSecond / 1000.0);
            card.row(
                    Component.translatable("overlay.reelsedition.burn_rate", seconds, rate)
                            .withStyle(ChatFormatting.GREEN));
        } else {
            card.row(
                    Component.translatable("overlay.reelsedition.burn", seconds)
                            .withStyle(ChatFormatting.GREEN));
        }
        card.row(
                Component.translatable("overlay.reelsedition.fuel", fuel)
                        .withStyle(ChatFormatting.GREEN));
        card.row(
                Component.translatable(
                                "overlay.reelsedition.coolant",
                                reactor.coolant.getFill(),
                                reactor.hotCoolant.getFill())
                        .withStyle(ChatFormatting.AQUA));
    }
}
