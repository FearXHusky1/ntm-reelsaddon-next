package com.reelsedition.content.entity;

import com.hbm.registration.Reg;
import com.hbm.registration.Registrar;
import com.reelsedition.ReelsEdition;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;

public final class ReelsEntities {

    public static Reg.EntityHandle<DroidEntity> DROID;
    public static Reg.EntityHandle<YnEntity> YN;
    public static Reg.EntityHandle<DresdenEntity> DRESDEN;
    public static Reg.EntityHandle<FauciEntity> FAUCI;
    public static Reg.EntityHandle<VaccineProjectile> VACCINE_PROJECTILE;
    public static Reg.EntityHandle<FentBrickProjectile> FENT_BRICK_PROJECTILE;

    private ReelsEntities() {}

    public static void register() {
        DROID =
                mob(
                        "droid",
                        DroidEntity::new,
                        DroidEntity::createAttributes,
                        0.6F,
                        1.8F,
                        true);
        YN =
                mob("yn", YnEntity::new, YnEntity::createAttributes, 0.6F, 1.8F, true);
        DRESDEN =
                mob(
                        "dresden",
                        DresdenEntity::new,
                        DresdenEntity::createAttributes,
                        0.6F,
                        1.8F,
                        false);
        FAUCI =
                mob("fauci", FauciEntity::new, FauciEntity::createAttributes, 0.6F, 1.8F, false);

        Reg.Namespace reels = Reg.in(ReelsEdition.MOD_ID);

        VACCINE_PROJECTILE =
                reels.entity(
                        "vaccine_dart",
                        () ->
                                EntityType.Builder.<VaccineProjectile>of(
                                                VaccineProjectile::new, MobCategory.MISC)
                                        .sized(0.25F, 0.25F)
                                        .clientTrackingRange(4)
                                        .updateInterval(10)
                                        .build(key("vaccine_dart")));

        FENT_BRICK_PROJECTILE =
                reels.entity(
                        "fent_brick",
                        () ->
                                EntityType.Builder.<FentBrickProjectile>of(
                                                FentBrickProjectile::new, MobCategory.MISC)
                                        .sized(0.25F, 0.25F)
                                        .clientTrackingRange(4)
                                        .updateInterval(10)
                                        .build(key("fent_brick")));
    }

    private static <T extends net.minecraft.world.entity.Mob> Reg.EntityHandle<T> mob(
            String name,
            EntityType.EntityFactory<T> factory,
            java.util.function.Supplier<
                            net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder>
                    attributes,
            float width,
            float height,
            boolean craterSpawn) {
        Reg.EntityHandle<T> handle =
                Reg.in(ReelsEdition.MOD_ID).entity(
                        name,
                        () ->
                                EntityType.Builder.of(factory, MobCategory.MONSTER)
                                        .notInPeaceful()
                                        .sized(width, height)
                                        .clientTrackingRange(80 / 16)
                                        .updateInterval(3)
                                        .build(key(name)));
        Registrar.registerLivingAttributes(handle, attributes);
        if (craterSpawn) {
            Registrar.registerSpawnPlacement(
                    handle,
                    SpawnPlacementTypes.ON_GROUND,
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    (type, level, reason, pos, random) ->
                            Monster.checkMonsterSpawnRules(type, level, reason, pos, random));
        }
        return handle;
    }

    private static ResourceKey<EntityType<?>> key(String path) {
        return ResourceKey.create(
                Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(ReelsEdition.MOD_ID, path));
    }
}
