package com.reelsedition;

import com.hbm.blocks.fluid.ClassicFluid;
import com.hbm.blocks.fluid.ClassicFluidBlock;
import com.hbm.inventory.fluid.NTMFluids;
import com.hbm.registration.Reg;
import com.hbm.registration.RegistryHandle;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class ReelsFluids {

    public static final String[] NAMES = {
        "fent_radioactive",
        "fent_schrabatic",
        "bug_paste",
        "stem_cells",
        "piperidone",
        "propionyl_chloride",
        "fentanyl_crude",

        "crude_piperidone",
        "crude_propionyl_chloride"
    };

    public static RegistryHandle<Item> FENT_BUCKET;
    public static ClassicFluid.Pair FENT_FLUID;
    public static Reg.Handle<FentFluidBlock> FENT_BLOCK;

    private ReelsFluids() {}

    public static void register() {
        for (String name : NAMES) {
            NTMFluids.register(ReelsEdition.MOD_ID, name, "WATER");
        }

        FENT_FLUID =
                Reg.in(ReelsEdition.MOD_ID)
                        .classicFluid(
                                "fent",
                        new ClassicFluid.Spec(
                                ClassicFluid.Physics.NONE,
                                4,
                                10,
                                1800,
                                true,
                                net.minecraft.resources.Identifier.fromNamespaceAndPath(
                                        ReelsEdition.MOD_ID, "block/fluid/fent"),
                                () -> FENT_BLOCK.get(),
                                () -> new ItemStack(FENT_BUCKET.get())));
        FENT_BLOCK =
                Reg.in(ReelsEdition.MOD_ID)
                        .block(
                                "fent_fluid_block",
                                props -> new FentFluidBlock(FENT_FLUID.source().get(), props),
                                () -> fluidProps(MapColor.COLOR_GREEN));
        FENT_BUCKET =
                Reg.in(ReelsEdition.MOD_ID)
                        .item(
                                "fent_bucket",
                                props ->
                                        new net.minecraft.world.item.BucketItem(
                                                FENT_FLUID.source().get(), props),
                                () -> new net.minecraft.world.item.Item.Properties().stacksTo(1));
    }

    private static BlockBehaviour.Properties fluidProps(MapColor color) {
        return BlockBehaviour.Properties.of()
                .mapColor(color)
                .replaceable()
                .noCollision()
                .strength(0.0F, 300.0F)
                .pushReaction(com.reelsedition.compat.VersionCompat.fluidPushReaction())
                .noLootTable()
                .liquid()
                .sound(SoundType.EMPTY);
    }

    public static class FentFluidBlock extends ClassicFluidBlock {
        public FentFluidBlock(ClassicFluid fluid, BlockBehaviour.Properties props) {
            super(fluid, props);
        }
    }
}
