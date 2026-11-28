package com.reelsedition.content.entity;

import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.lib.ModDamageTypes;

public final class ReelsLasers {

    public static final BulletConfig DROID_LASER =
            new BulletConfig()
                    .setBeam()
                    .setDamage(5.0F)
                    .setLife(4)
                    .setImpactsEntities(true)
                    .setupDamageClass(ModDamageTypes.LASER)
                    .setOnBeamImpact(BulletConfig.LAMBDA_STANDARD_BEAM_HIT);

    private ReelsLasers() {}
}
