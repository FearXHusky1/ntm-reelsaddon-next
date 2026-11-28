package com.reelsedition;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;

public final class ReelsDamageTypes {

    public static final ResourceKey<DamageType> FENT_OVERDOSE = key("fent_overdose");
    public static final ResourceKey<DamageType> HEART_ATTACK = key("heart_attack");
    public static final ResourceKey<DamageType> SMITED_BY_NORWOOD = key("smited_by_norwood");

    private ReelsDamageTypes() {}

    private static ResourceKey<DamageType> key(String path) {
        return ResourceKey.create(
                Registries.DAMAGE_TYPE,
                Identifier.fromNamespaceAndPath(ReelsEdition.MOD_ID, path));
    }
}
