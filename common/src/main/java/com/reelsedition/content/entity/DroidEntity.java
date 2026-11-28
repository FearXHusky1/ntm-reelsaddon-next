package com.reelsedition.content.entity;

import com.hbm.util.MobUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

public class DroidEntity extends LaserMobEntity {

    private final ServerBossEvent bossEvent =
            new ServerBossEvent(
                    java.util.UUID.randomUUID(),
                    Component.literal("George Droid"),
                    BossEvent.BossBarColor.RED,
                    BossEvent.BossBarOverlay.PROGRESS);

    public DroidEntity(EntityType<? extends DroidEntity> type, Level level) {
        super(type, level);
        this.bossEvent.setDarkenScreen(false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 400D)
                .add(Attributes.MOVEMENT_SPEED, MobUtil.oldAiWalkSpeed(2.0D))
                .add(Attributes.FOLLOW_RANGE, 50D)
                .add(Attributes.ARMOR, 15D);
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossEvent.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
    }
}
