package com.reelsedition.compat;

import net.minecraft.world.level.material.PushReaction;

public final class VersionCompat {

    private VersionCompat() {}

    public static PushReaction fluidPushReaction() {
        return PushReaction.IGNORE_ENTITY;
    }
}
