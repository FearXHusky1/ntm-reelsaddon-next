package com.reelsedition.fabric;

import com.reelsedition.content.entity.ReelsEntities;
import java.util.Set;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;

public final class ReelsFabricBiomes {

    private static final Set<ResourceKey<Biome>> CRATERS =
            Set.of(
                    biome("crater"),
                    biome("crater_inner"),
                    biome("crater_outer"));

    private ReelsFabricBiomes() {}

    public static void register() {
        BiomeModifications.addSpawn(
                context -> CRATERS.contains(context.getBiomeKey()),
                MobCategory.MONSTER,
                ReelsEntities.DROID.get(),
                1,
                1,
                1);
        BiomeModifications.addSpawn(
                context -> CRATERS.contains(context.getBiomeKey()),
                MobCategory.MONSTER,
                ReelsEntities.YN.get(),
                1,
                1,
                1);
    }

    private static ResourceKey<Biome> biome(String path) {
        return ResourceKey.create(
                Registries.BIOME, Identifier.fromNamespaceAndPath("hbm", path));
    }
}
