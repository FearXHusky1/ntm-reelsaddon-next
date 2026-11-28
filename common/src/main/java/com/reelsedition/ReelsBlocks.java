package com.reelsedition;

import com.hbm.blockentity.BlockEntityTicks;
import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.multiblock.CellBuckets;
import com.hbm.blocks.multiblock.MultiblockCellBlock;
import com.hbm.registration.Reg;
import com.hbm.registration.RegistryHandle;
import com.reelsedition.content.cyber.CyberStationBlock;
import com.reelsedition.content.cyber.CyberStationBlockEntity;
import com.reelsedition.content.machine.CrateAddonBlock;
import com.reelsedition.content.machine.CrateAddonBlockEntity;
import com.reelsedition.content.machine.FentReactorBlock;
import com.reelsedition.content.machine.FentReactorBlockEntity;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class ReelsBlocks {

    public static Reg.Handle<FentReactorBlock> FENT_REACTOR;
    public static Reg.BeHandle<FentReactorBlockEntity> FENT_REACTOR_BE;

    public static Reg.Handle<MultiblockCellBlock> FENT_REACTOR_CASING;

    public static Reg.Handle<CrateAddonBlock> CRATE_ADDON;
    public static Reg.BeHandle<CrateAddonBlockEntity> CRATE_ADDON_BE;

    public static Reg.Handle<CyberStationBlock> CYBER_STATION;
    public static Reg.BeHandle<CyberStationBlockEntity> CYBER_STATION_BE;

    private static final CellBuckets.Plain FENT_CELL_KEY =
            CellBuckets.Plain.of(4F, 8F, MapColor.METAL)
                    .traits(MultiblockCellBlock.SOUND_METAL, false);

    private ReelsBlocks() {}

    public static void register() {
        Reg.Namespace reels = Reg.in(ReelsEdition.MOD_ID);

        FENT_REACTOR =
                reels.blockItem(
                        "fent_reactor",
                        FentReactorBlock::new,
                        () ->
                                BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.METAL)
                                        .strength(4F, 8F)
                                        .sound(SoundType.METAL)
                                        .requiresCorrectToolForDrops()
                                        .noOcclusion(),
                        ReelsItems.ReactorBlockItem::new);
        FENT_REACTOR_CASING =
                ModBlocks.addonPlainCell(
                        reels, "fent_reactor_casing", FENT_CELL_KEY);
        FENT_REACTOR_BE =
                reels.be("fent_reactor", FentReactorBlockEntity::new, FENT_REACTOR)
                        .ticksAt(BlockEntityTicks.SERVER);

        CRATE_ADDON =
                reels.blockItem(
                        "crate_addon",
                        CrateAddonBlock::new,
                        () ->
                                BlockBehaviour.Properties.of()
                                        .strength(4F, 8F)
                                        .sound(SoundType.METAL)
                                        .requiresCorrectToolForDrops());
        CRATE_ADDON_BE = reels.be("crate_addon", CrateAddonBlockEntity::new, CRATE_ADDON);

        CYBER_STATION =
                reels.blockItem(
                        "cyber_station",
                        CyberStationBlock::new,
                        () ->
                                BlockBehaviour.Properties.of()
                                        .strength(5F, 10F)
                                        .sound(SoundType.METAL)
                                        .requiresCorrectToolForDrops());
        CYBER_STATION_BE = reels.be("cyber_station", CyberStationBlockEntity::new, CYBER_STATION);
    }

    public static RegistryHandle<?>[] all() {
        return new RegistryHandle<?>[] {FENT_REACTOR, CRATE_ADDON, CYBER_STATION};
    }
}
