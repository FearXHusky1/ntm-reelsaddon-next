package com.reelsedition.content.effects;

import com.hbm.registration.Registrar;
import com.hbm.registration.RegistryHandle;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public final class ReelsEffects {

    public static RegistryHandle<MobEffect> COMMUNISM;
    public static RegistryHandle<MobEffect> LOBOTOMISED;
    public static RegistryHandle<MobEffect> VACCINATED;

    private static Holder<MobEffect> communismHolder;
    private static Holder<MobEffect> lobotomisedHolder;
    private static Holder<MobEffect> vaccinatedHolder;

    private ReelsEffects() {}

    public static void register() {
        COMMUNISM = Registrar.registerMobEffect("reelsedition:communism", CommunismEffect::new);
        LOBOTOMISED =
                Registrar.registerMobEffect("reelsedition:lobotomised", LobotomisedEffect::new);
        VACCINATED = Registrar.registerMobEffect("reelsedition:vaccinated", VaccinatedEffect::new);
    }

    public static Holder<MobEffect> communism() {
        if (communismHolder == null) communismHolder = holder(COMMUNISM);
        return communismHolder;
    }

    public static Holder<MobEffect> lobotomised() {
        if (lobotomisedHolder == null) lobotomisedHolder = holder(LOBOTOMISED);
        return lobotomisedHolder;
    }

    public static Holder<MobEffect> vaccinated() {
        if (vaccinatedHolder == null) vaccinatedHolder = holder(VACCINATED);
        return vaccinatedHolder;
    }

    private static Holder<MobEffect> holder(RegistryHandle<MobEffect> handle) {
        return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(handle.get());
    }

    public static void applyPermanent(Holder<MobEffect> effect, LivingEntity entity) {
        entity.addEffect(new MobEffectInstance(effect, 32767, 0, false, false));
    }
}
