package com.reelsedition.content.entity;

import com.hbm.util.MobUtil;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

public class DresdenEntity extends LaserMobEntity {

    public DresdenEntity(EntityType<? extends DresdenEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20D)
                .add(Attributes.MOVEMENT_SPEED, MobUtil.oldAiWalkSpeed(2.0D))
                .add(Attributes.FOLLOW_RANGE, 50D)
                .add(Attributes.ARMOR, 5D);
    }
}
