package com.reelsedition;

import com.hbm.registration.Registrar;
import com.hbm.registration.RegistryHandle;
import net.minecraft.sounds.SoundEvent;

public final class ReelsSounds {

    public static RegistryHandle<SoundEvent> HH;
    public static RegistryHandle<SoundEvent> RUSIA;
    public static RegistryHandle<SoundEvent> HWAA;
    public static RegistryHandle<SoundEvent> HWAA_HIGH;
    public static RegistryHandle<SoundEvent> FENT_REACTOR;

    private ReelsSounds() {}

    public static void register() {
        HH = Registrar.registerSound(ReelsEdition.MOD_ID + ":hh");
        RUSIA = Registrar.registerSound(ReelsEdition.MOD_ID + ":rusia");
        HWAA = Registrar.registerSound(ReelsEdition.MOD_ID + ":hwaa");
        HWAA_HIGH = Registrar.registerSound(ReelsEdition.MOD_ID + ":hwaa_high");
        FENT_REACTOR = Registrar.registerSound(ReelsEdition.MOD_ID + ":fentreactor");
    }
}
