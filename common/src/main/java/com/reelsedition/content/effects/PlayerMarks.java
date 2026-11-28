package com.reelsedition.content.effects;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.reelsedition.ReelsEdition;
import com.reelsedition.ReelsItems;
import com.reelsedition.platform.ReelsAttachments;
import java.util.function.Supplier;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class PlayerMarks {

    private static final MapCodec<Boolean> FLAG = Codec.BOOL.fieldOf("value");
    private static final MapCodec<Long> UNTIL = Codec.LONG.fieldOf("until");

    public static final Object LOBOTOMY_UNTIL =
            ReelsAttachments.register(id("lobotomy_until"), () -> 0L, UNTIL, true);
    public static final Object VACCINATED =
            ReelsAttachments.register(id("vaccinated"), () -> false, FLAG, true);
    public static final Object EUPHEMIUM_LOBOTOMY =
            ReelsAttachments.register(id("euphemium_lobotomy"), () -> false, FLAG, true);

    private static final TagKey<Item> MEAT = tag("meat");

    private PlayerMarks() {}

    public static void init() {
        if (VACCINATED == null || EUPHEMIUM_LOBOTOMY == null || LOBOTOMY_UNTIL == null) {
            throw new IllegalStateException("attachment keys failed to register");
        }
    }

    public static int grantTimedLobotomy(Player player) {
        int duration = ReelsItems.TICKS_10_MIN;
        ReelsAttachments.set(player, LOBOTOMY_UNTIL, player.level().getGameTime() + duration);
        player.addEffect(
                new MobEffectInstance(ReelsEffects.lobotomised(), duration, 0, false, false));
        return duration;
    }

    public static int lobotomyTicksLeft(Player player) {
        Long until = ReelsAttachments.get(player, LOBOTOMY_UNTIL);
        long left = (until == null ? 0L : until) - player.level().getGameTime();
        return (int) Math.max(0L, left);
    }

    public static void markVaccinated(Player player) {
        ReelsAttachments.set(player, VACCINATED, true);
        ReelsEffects.applyPermanent(ReelsEffects.vaccinated(), player);
    }

    public static boolean isVaccinated(Player player) {
        return Boolean.TRUE.equals(ReelsAttachments.get(player, VACCINATED));
    }

    public static void markEuphemiumLobotomy(Player player) {
        ReelsAttachments.set(player, EUPHEMIUM_LOBOTOMY, true);
        ReelsEffects.applyPermanent(ReelsEffects.lobotomised(), player);
    }

    public static boolean isEuphemiumLobotomised(Player player) {
        return Boolean.TRUE.equals(ReelsAttachments.get(player, EUPHEMIUM_LOBOTOMY));
    }

    public static void keepMarksApplied(Player player) {
        if (isVaccinated(player) && !player.hasEffect(ReelsEffects.vaccinated())) {
            ReelsEffects.applyPermanent(ReelsEffects.vaccinated(), player);
        }
        if (isEuphemiumLobotomised(player) && !player.hasEffect(ReelsEffects.lobotomised())) {
            ReelsEffects.applyPermanent(ReelsEffects.lobotomised(), player);
        }

        if (!isEuphemiumLobotomised(player)) keepTimedLobotomy(player);
    }

    static void keepTimedLobotomy(Player player) {
        int left = lobotomyTicksLeft(player);
        MobEffectInstance current = player.getEffect(ReelsEffects.lobotomised());
        if (left <= 0) {
            if (current != null) player.removeEffect(ReelsEffects.lobotomised());
            return;
        }

        if (current == null || current.getDuration() < Math.min(left, 100)) {
            player.addEffect(
                    new MobEffectInstance(ReelsEffects.lobotomised(), left, 0, false, false));
        }
    }

    public static boolean blocksFood(ItemStack stack) {
        return stack.is(MEAT) || stack.is(ItemTags.FISHES);
    }

    public static boolean onUseItemStart(Player player, ItemStack stack) {
        if (!player.hasEffect(ReelsEffects.vaccinated())) return false;
        if (!blocksFood(stack)) return false;
        if (player.level() instanceof ServerLevel level) {
            level.playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundEvents.PLAYER_BURP,
                    SoundSource.PLAYERS,
                    0.4F,
                    1.4F);
            player.sendSystemMessage(
                    net.minecraft.network.chat.Component.translatable(
                                    "message.reelsedition.allergic")
                            .withStyle(net.minecraft.ChatFormatting.RED));
        }
        return true;
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ReelsEdition.MOD_ID, path);
    }

    private static TagKey<Item> tag(String path) {
        return TagKey.create(
                net.minecraft.core.registries.Registries.ITEM,
                Identifier.fromNamespaceAndPath(ReelsEdition.MOD_ID, path));
    }
}
