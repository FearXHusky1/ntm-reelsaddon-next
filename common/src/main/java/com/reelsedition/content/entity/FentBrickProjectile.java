package com.reelsedition.content.entity;

import com.reelsedition.ReelsDamageTypes;
import com.reelsedition.ReelsItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;

public class FentBrickProjectile extends ThrowableProjectile implements ItemSupplier {

    public static final double CLOUD_RADIUS = 3.5D;
    public static final int NAUSEA_TICKS = 20 * 15;

    public FentBrickProjectile(EntityType<? extends FentBrickProjectile> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    public ItemStack getItem() {
        return new ItemStack(ReelsItems.FENT_BRICK.get());
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!(level() instanceof ServerLevel server)) return;
        burst(server);
        discard();
    }

    private void burst(ServerLevel server) {
        double x = getX();
        double y = getY();
        double z = getZ();

        server.sendParticles(ParticleTypes.CLOUD, x, y + 0.15, z, 90, 0.35, 0.2, 0.35, 0.12);
        server.sendParticles(ParticleTypes.POOF, x, y + 0.15, z, 30, 0.3, 0.15, 0.3, 0.06);
        server.playSound(
                null, x, y, z, SoundEvents.GRAVEL_BREAK, SoundSource.NEUTRAL, 1.0F, 0.7F);

        AABB cloud = new AABB(x - CLOUD_RADIUS, y - CLOUD_RADIUS, z - CLOUD_RADIUS,
                x + CLOUD_RADIUS, y + CLOUD_RADIUS, z + CLOUD_RADIUS);
        for (LivingEntity target : server.getEntitiesOfClass(LivingEntity.class, cloud)) {
            target.addEffect(
                    new MobEffectInstance(MobEffects.NAUSEA, NAUSEA_TICKS, 0, false, true));

            target.hurtServer(
                    server,
                    server.damageSources().source(ReelsDamageTypes.FENT_OVERDOSE),
                    target.getMaxHealth() / 2F);
        }
    }
}
