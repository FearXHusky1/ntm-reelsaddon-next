package com.reelsedition.platform;

import com.hbm.extprop.ModEntityData;
import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.attachment.AttachmentType;

public final class ReelsAttachments {

    private ReelsAttachments() {}

    public static <T> Object register(
            Identifier id, Supplier<T> defaultValue, MapCodec<T> codec, boolean synced) {
        return ModEntityData.addonKey(id, defaultValue, codec, synced);
    }

    public static <T> void set(Entity entity, Object key, T value) {
        ModEntityData.set(entity, cast(key), value);
    }

    public static <T> T get(Entity entity, Object key) {
        return ModEntityData.getOrNull(entity, cast(key));
    }

    @SuppressWarnings("unchecked")
    private static <T> Supplier<AttachmentType<T>> cast(Object key) {
        return (Supplier<AttachmentType<T>>) key;
    }
}
