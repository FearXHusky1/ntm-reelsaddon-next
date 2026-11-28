package com.reelsedition;

import com.hbm.registration.Reg;
import com.hbm.registration.RegistryHandle;
import com.reelsedition.content.effects.PlayerMarks;
import com.reelsedition.content.effects.ReelsEffects;
import com.reelsedition.content.raid.RaidManager;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

public final class ReelsItems {

    public static RegistryHandle<Item> PHONE;
    public static RegistryHandle<Item> FENT_POWDER;
    public static RegistryHandle<Item> FENT_BRICK;
    public static RegistryHandle<Item> WHITE_CREATURE;
    public static RegistryHandle<Item> FENTRIFUGE_ELEMENT;
    public static RegistryHandle<Item> BUG;
    public static RegistryHandle<Item> BUG_WAFER;
    public static RegistryHandle<Item> ZION_CIRCUIT;
    public static RegistryHandle<Item> FLYOD_CIRCUIT;
    public static RegistryHandle<Item> FENT_LACED_COPPER_WIRE;
    public static RegistryHandle<Item> ORBITOCLAST;
    public static RegistryHandle<Item> EUPHEMIUM_ORBITOCLAST;
    public static RegistryHandle<Item> VACCINE;
    public static RegistryHandle<Item> BLUE_PILL;
    public static RegistryHandle<Item> MIXTAPE;
    public static RegistryHandle<Item> HH;

    public static final ResourceKey<JukeboxSong> HH_SONG =
            ResourceKey.create(
                    Registries.JUKEBOX_SONG,
                    Identifier.fromNamespaceAndPath(ReelsEdition.MOD_ID, "hh"));

    private ReelsItems() {}

    public static void register() {
        Reg.Namespace reels = Reg.in(ReelsEdition.MOD_ID);

        PHONE = reels.item("phone", Item::new, () -> new Item.Properties().stacksTo(1));

        FENT_POWDER =
                reels.item(
                        "fent_powder",
                        props ->
                                new ReelsFoodItem(
                                        props,
                                        (player, stack) ->
                                                player.hurtServer(
                                                        (ServerLevel) player.level(),
                                                        player.level()
                                                                .damageSources()
                                                                .source(
                                                                        ReelsDamageTypes
                                                                                .FENT_OVERDOSE),
                                                        1_000_000F)),
                        Item.Properties::new);

        FENT_BRICK =
                reels.item(
                        "fent_brick",
                        FentBrickItem::new,
                        () -> new Item.Properties().stacksTo(16));

        WHITE_CREATURE =
                reels.item(
                        "white_creature",
                        props ->
                                new DrinkItem(
                                        props,
                                        (player, stack) -> {
                                            ServerLevel level = (ServerLevel) player.level();
                                            if (player.getRandom().nextInt(10) == 0) {
                                                player.hurtServer(
                                                        level,
                                                        level.damageSources()
                                                                .source(
                                                                        ReelsDamageTypes
                                                                                .HEART_ATTACK),
                                                        1_000_000F);
                                                return;
                                            }
                                            player.addEffect(
                                                    new MobEffectInstance(
                                                            MobEffects.RESISTANCE, 3600, 2));
                                            player.addEffect(
                                                    new MobEffectInstance(
                                                            MobEffects.SPEED, 3600, 9));
                                            player.addEffect(
                                                    new MobEffectInstance(
                                                            MobEffects.STRENGTH, 3600, 1));
                                            level.playSound(
                                                    null,
                                                    player.getX(),
                                                    player.getY(),
                                                    player.getZ(),
                                                    SoundEvents.GENERIC_DRINK,
                                                    SoundSource.PLAYERS,
                                                    0.5F,
                                                    1F);
                                        }),
                        () -> new Item.Properties().stacksTo(16));

        FENTRIFUGE_ELEMENT =
                reels.item(
                        "fentrifuge_element", Item::new, () -> new Item.Properties().stacksTo(1));

        BUG =
                reels.item(
                        "bug",
                        props ->
                                new ReelsFoodItem(
                                        props, (player, stack) -> player.getFoodData().eat(1, 4F)),
                        Item.Properties::new);

        BUG_WAFER =
                reels.item(
                        "bug_wafer",
                        props ->
                                new ReelsFoodItem(
                                        props, (player, stack) -> player.getFoodData().eat(1, 9F)),
                        Item.Properties::new);

        ZION_CIRCUIT =
                reels.item(
                        "ziontech_circuit",
                        props ->
                                new LoreItem(
                                        props,
                                        "tooltip.reelsedition.ziontech_circuit.1",
                                        "tooltip.reelsedition.ziontech_circuit.2") {
                                    @Override
                                    public void appendHoverText(
                                            ItemStack stack,
                                            TooltipContext context,
                                            TooltipDisplay display,
                                            Consumer<Component> adder,
                                            TooltipFlag flag) {
                                        super.appendHoverText(stack, context, display, adder, flag);
                                        adder.accept(
                                                Component.translatable(
                                                                "tooltip.reelsedition.ziontech_circuit.preinstalled")
                                                        .withStyle(ChatFormatting.UNDERLINE));
                                    }
                                },
                        Item.Properties::new);

        FLYOD_CIRCUIT =
                reels.item(
                        "floydtech_circuit",
                        props ->
                                new LoreItem(
                                        props,
                                        "tooltip.reelsedition.floydtech_circuit.1",
                                        "tooltip.reelsedition.floydtech_circuit.2",
                                        "tooltip.reelsedition.floydtech_circuit.3",
                                        "tooltip.reelsedition.floydtech_circuit.4"),
                        Item.Properties::new);

        FENT_LACED_COPPER_WIRE =
                reels.item(
                        "fent_laced_copper_wire",
                        props -> new LoreItem(props, "tooltip.reelsedition.fent_laced_copper_wire"),
                        Item.Properties::new);

        ORBITOCLAST =
                reels.item(
                        "orbitoclast",
                        props -> new OrbitoclastItem(props, false),
                        () -> new Item.Properties().stacksTo(1));

        EUPHEMIUM_ORBITOCLAST =
                reels.item(
                        "euphemium_orbitoclast",
                        props -> new OrbitoclastItem(props, true),
                        () -> new Item.Properties().stacksTo(1));

        VACCINE =
                reels.item("vaccine", VaccineItem::new, () -> new Item.Properties().stacksTo(16));

        BLUE_PILL =
                reels.item(
                        "blue_pill",
                        props ->
                                new ReelsFoodItem(
                                        props,
                                        (player, stack) ->
                                                player.addEffect(
                                                        new MobEffectInstance(
                                                                ReelsEffects.communism(),
                                                                20 * 60,
                                                                0,
                                                                false,
                                                                false))),
                        () -> new Item.Properties().stacksTo(16));

        MIXTAPE =
                reels.item(
                        "mixtape",
                        props -> new MixtapeItem(props),
                        () -> new Item.Properties().stacksTo(1));

        HH =
                reels.item(
                        "hh",
                        Item::new,
                        () -> new Item.Properties().stacksTo(1).jukeboxPlayable(HH_SONG));
    }

    public static List<RegistryHandle<?>> all() {
        return List.of(
                PHONE,
                FENT_POWDER,
                FENT_BRICK,
                WHITE_CREATURE,
                FENTRIFUGE_ELEMENT,
                BUG,
                BUG_WAFER,
                ZION_CIRCUIT,
                FLYOD_CIRCUIT,
                FENT_LACED_COPPER_WIRE,
                ORBITOCLAST,
                EUPHEMIUM_ORBITOCLAST,
                VACCINE,
                BLUE_PILL,
                MIXTAPE,
                HH);
    }

    public static class DrinkItem extends Item {

        private final BiConsumer<Player, ItemStack> eaten;

        public DrinkItem(Properties properties, BiConsumer<Player, ItemStack> eaten) {
            super(
                    properties.component(
                            net.minecraft.core.component.DataComponents.CONSUMABLE,
                            net.minecraft.world.item.component.Consumables.defaultDrink()
                                    .build()));
            this.eaten = eaten;
        }

        @Override
        public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
            if (entity instanceof Player player && level instanceof ServerLevel) {
                eaten.accept(player, stack);
                if (!player.getAbilities().instabuild) stack.shrink(1);
            }
            return stack;
        }
    }

    public static class ReelsFoodItem extends Item {

        private final BiConsumer<Player, ItemStack> eaten;

        public ReelsFoodItem(Properties properties, BiConsumer<Player, ItemStack> eaten) {
            super(
                    properties.food(
                            new net.minecraft.world.food.FoodProperties.Builder()
                                    .nutrition(0)
                                    .saturationModifier(0F)
                                    .alwaysEdible()
                                    .build()));
            this.eaten = eaten;
        }

        @Override
        public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
            if (entity instanceof Player player && level instanceof ServerLevel) {
                eaten.accept(player, stack);
                if (!player.getAbilities().instabuild) stack.shrink(1);
            }
            return stack;
        }
    }

    public static class LoreItem extends Item {

        private final String[] keys;

        public LoreItem(Properties properties, String... keys) {
            super(properties);
            this.keys = keys;
        }

        @Override
        public void appendHoverText(
                ItemStack stack,
                TooltipContext context,
                TooltipDisplay display,
                Consumer<Component> adder,
                TooltipFlag flag) {
            for (String key : keys) {
                adder.accept(Component.translatable(key).withStyle(ChatFormatting.GRAY));
            }
        }
    }

    public static final int TICKS_10_MIN = 20 * 60 * 10;

    public static class OrbitoclastItem extends Item {

        private final boolean euphemium;

        public OrbitoclastItem(Properties properties, boolean euphemium) {
            super(properties);
            this.euphemium = euphemium;
        }

        private void lobotomise(LivingEntity target, ItemStack stack) {
            Level level = target.level();
            if (level.isClientSide()) return;
            if (euphemium && target instanceof Player player) {
                PlayerMarks.markEuphemiumLobotomy(player);
            } else {
                target.addEffect(
                        new MobEffectInstance(
                                ReelsEffects.lobotomised(),
                                euphemium ? 32767 : TICKS_10_MIN,
                                0,
                                false,
                                false));
            }
            bloodEffect(target);
            stack.shrink(1);
        }

        @Override
        public InteractionResult use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!level.isClientSide()) {
                if (!euphemium) PlayerMarks.grantTimedLobotomy(player);
                lobotomise(player, stack);
            }
            return InteractionResult.SUCCESS;
        }

        @Override
        public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            lobotomise(target, stack);
        }

        @Override
        public void appendHoverText(
                ItemStack stack,
                TooltipContext context,
                TooltipDisplay display,
                Consumer<Component> adder,
                TooltipFlag flag) {
            adder.accept(
                    Component.translatable(
                                    euphemium
                                            ? "tooltip.reelsedition.euphemium_orbitoclast"
                                            : "tooltip.reelsedition.orbitoclast")
                            .withStyle(ChatFormatting.GRAY));
            adder.accept(
                    Component.translatable(
                                    euphemium
                                            ? "tooltip.reelsedition.euphemium_orbitoclast.2"
                                            : "tooltip.reelsedition.orbitoclast.2")
                            .withStyle(euphemium ? ChatFormatting.RED : ChatFormatting.GRAY));
        }

        private static void bloodEffect(LivingEntity entity) {
            Level level = entity.level();
            if (!(level instanceof ServerLevel serverLevel)) return;
            level.playSound(
                    null,
                    entity.getX(),
                    entity.getY(),
                    entity.getZ(),
                    SoundEvents.PLAYER_HURT,
                    SoundSource.PLAYERS,
                    1.0F,
                    1.0F);
            serverLevel.sendParticles(
                    ParticleTypes.CRIT,
                    entity.getX(),
                    entity.getY() + entity.getBbHeight() * 0.6,
                    entity.getZ(),
                    30,
                    0.4,
                    0.4,
                    0.4,
                    0.0);
        }
    }

    public static class VaccineItem extends Item {

        public VaccineItem(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResult use(Level level, Player player, InteractionHand hand) {
            if (!(level instanceof ServerLevel)) return InteractionResult.SUCCESS;
            ItemStack stack = player.getItemInHand(hand);
            PlayerMarks.markVaccinated(player);
            level.playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundEvents.BOTTLE_EMPTY,
                    SoundSource.PLAYERS,
                    1F,
                    1F);
            if (!player.getAbilities().instabuild) stack.shrink(1);
            return InteractionResult.CONSUME;
        }

        @Override
        public void appendHoverText(
                ItemStack stack,
                TooltipContext context,
                TooltipDisplay display,
                Consumer<Component> adder,
                TooltipFlag flag) {
            adder.accept(
                    Component.translatable("tooltip.reelsedition.vaccine")
                            .withStyle(ChatFormatting.GRAY));
        }
    }

    public static class FentBrickItem extends Item {

        public FentBrickItem(Properties properties) {
            super(properties);
        }

        @Override
        public InteractionResult use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            level.playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundEvents.SNOWBALL_THROW,
                    SoundSource.NEUTRAL,
                    0.5F,
                    0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
            if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;

            com.reelsedition.content.entity.FentBrickProjectile brick =
                    new com.reelsedition.content.entity.FentBrickProjectile(
                            com.reelsedition.content.entity.ReelsEntities.FENT_BRICK_PROJECTILE.get(),
                            server);
            brick.setOwner(player);
            brick.setPos(player.getX(), player.getEyeY() - 0.1, player.getZ());
            brick.shootFromRotation(player, player.getXRot(), player.getYRot(), 0F, 1.3F, 0.4F);
            server.addFreshEntity(brick);
            stack.consume(1, player);
            return InteractionResult.SUCCESS;
        }
    }

    public static class MixtapeItem extends LoreItem {

        public MixtapeItem(Properties properties) {
            super(properties, "tooltip.reelsedition.mixtape");
        }

        @Override
        public InteractionResult use(Level level, Player player, InteractionHand hand) {
            if (!(level instanceof ServerLevel serverLevel)) return InteractionResult.SUCCESS;
            ItemStack stack = player.getItemInHand(hand);
            RaidManager.start(serverLevel, player);
            if (!player.getAbilities().instabuild) stack.shrink(1);
            return InteractionResult.CONSUME;
        }
    }

    public static class ReactorBlockItem extends net.minecraft.world.item.BlockItem {

        public ReactorBlockItem(net.minecraft.world.level.block.Block block, Properties properties) {
            super(block, properties);
        }

        @Override
        public void appendHoverText(
                ItemStack stack,
                TooltipContext context,
                TooltipDisplay display,
                Consumer<Component> adder,
                TooltipFlag flag) {
            adder.accept(
                    Component.translatable("tooltip.reelsedition.fent_reactor.1")
                            .withStyle(ChatFormatting.GRAY));
            adder.accept(
                    Component.translatable("tooltip.reelsedition.fent_reactor.2")
                            .withStyle(ChatFormatting.GRAY));
        }
    }
}
