package com.reelsedition.content.entity;

import com.hbm.util.MobUtil;
import java.util.EnumSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class FauciEntity extends Monster {

    public FauciEntity(EntityType<? extends FauciEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20D)
                .add(Attributes.MOVEMENT_SPEED, MobUtil.oldAiWalkSpeed(0.3D))
                .add(Attributes.FOLLOW_RANGE, 32D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new VaccineAttackGoal(this, 1.0D, 40, 15.0F));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 25.0F));
        this.goalSelector.addGoal(3, new RandomStrollGoal(this, 0.5D));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(
                2,
                new net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal<>(
                        this, Player.class, true));
    }

    public static class VaccineAttackGoal extends Goal {

        private final FauciEntity attacker;
        private final double moveSpeed;
        private final int maxCooldown;
        private final float attackRange;
        private @Nullable LivingEntity target;
        private int attackCooldown;

        public VaccineAttackGoal(
                FauciEntity attacker, double moveSpeed, int maxCooldown, float attackRange) {
            this.attacker = attacker;
            this.moveSpeed = moveSpeed;
            this.maxCooldown = maxCooldown;
            this.attackRange = attackRange;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity candidate = attacker.getTarget();
            if (candidate == null || !candidate.isAlive()) return false;
            this.target = candidate;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return this.target != null
                    && this.target.isAlive()
                    && this.attacker.getTarget() == this.target;
        }

        @Override
        public void stop() {
            this.target = null;
            this.attackCooldown = 0;
        }

        @Override
        public void tick() {
            LivingEntity target = this.target;
            if (target == null) return;
            double distSq = attacker.distanceToSqr(target);
            boolean canSee = attacker.getSensing().hasLineOfSight(target);
            if (!canSee) {
                attacker.getNavigation().moveTo(target, moveSpeed);
            } else {
                attacker.getNavigation().stop();
            }
            attacker.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (this.attackCooldown > 0) this.attackCooldown--;
            if (canSee
                    && distSq <= (double) (attackRange * attackRange)
                    && this.attackCooldown <= 0) {
                this.attackCooldown = this.maxCooldown;
                launch();
            }
        }

        private void launch() {
            if (!(attacker.level() instanceof ServerLevel level)) return;
            LivingEntity target = this.target;
            if (target == null) return;
            VaccineProjectile dart = new VaccineProjectile(ReelsEntities.VACCINE_PROJECTILE.get(), level);
            dart.setOwner(attacker);
            Vec3 eye = attacker.getEyePosition();
            dart.setPos(eye.x, eye.y - 0.1, eye.z);
            Vec3 delta = target.getEyePosition().subtract(eye);
            dart.shoot(delta.x, delta.y, delta.z, 1.5F, 4.0F);
            level.addFreshEntity(dart);
            level.playSound(
                    null,
                    attacker.getX(),
                    attacker.getY(),
                    attacker.getZ(),
                    SoundEvents.ARROW_SHOOT,
                    SoundSource.HOSTILE,
                    1.0F,
                    1.0F);
        }
    }
}
