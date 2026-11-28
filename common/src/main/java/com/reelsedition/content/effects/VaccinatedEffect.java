package com.reelsedition.content.effects;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

public class VaccinatedEffect extends MobEffect {

    public VaccinatedEffect() {
        super(MobEffectCategory.NEUTRAL, 0xF2F2F2);
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        MobEffectInstance instance = entity.getEffect(ReelsEffects.vaccinated());
        if (instance != null && amplifier < 2 && instance.getDuration() < 300) {
            entity.addEffect(new MobEffectInstance(ReelsEffects.vaccinated(), 32767, 0, false, false));
        }
        if (amplifier >= 4) {
            entity.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 4, false, false));
            entity.addEffect(new MobEffectInstance(MobEffects.HUNGER, 60, 4, false, false));
        }
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int tickCount, int amplifier) {
        return amplifier >= 2 ? tickCount % 5 == 0 : tickCount % 200 == 0;
    }
}
