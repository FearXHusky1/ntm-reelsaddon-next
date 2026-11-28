package com.reelsedition;

import com.hbm.registration.Registrar;
import com.hbm.registration.RegistryHandle;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class ReelsCreativeTab {

    public static RegistryHandle<CreativeModeTab> MAIN;

    private ReelsCreativeTab() {}

    public static void register() {
        MAIN =
                Registrar.registerCreativeModeTab(
                        ReelsEdition.MOD_ID + ":main",
                        builder ->
                                builder.title(
                                                Component.translatable(
                                                        "itemGroup.reelsedition.main"))
                                        .icon(() -> new ItemStack(ReelsItems.PHONE.get()))
                                        .displayItems(
                                                (params, output) -> {
                                                    for (RegistryHandle<?> handle : ReelsItems.all()) {
                                                        output.accept(handle.asItem());
                                                    }
                                                    for (RegistryHandle<?> handle : ReelsBlocks.all()) {
                                                        output.accept(handle.asItem());
                                                    }
                                                    output.accept(ReelsFluids.FENT_BUCKET.asItem());
                                                }));
    }
}
