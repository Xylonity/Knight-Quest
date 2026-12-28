package dev.xylonity.knightquest.common.item;

import dev.xylonity.knightquest.KnightQuest;
import dev.xylonity.knightquest.common.item.weapons.*;
import dev.xylonity.knightquest.common.material.KQArmorMaterials;
import dev.xylonity.knightquest.config.KnightQuestConfig;
import dev.xylonity.knightquest.registry.KnightQuestItems;
import dev.xylonity.knightquest.registry.KnightQuestWeapons;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BooleanSupplier;

public class KQArmorItem extends ArmorItem {

    /**
     * Declaration of static effects for certain armors.
     */

    private static final MobEffectInstance SHIELD_ARMOR = new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, -1, 0, false, false, true);
    private static final MobEffectInstance BAT_ARMOR = new MobEffectInstance(MobEffects.NIGHT_VISION, -1, 0, false, false, true);
    private static final MobEffectInstance PATH_ARMOR = new MobEffectInstance(MobEffects.MOVEMENT_SPEED, -1, 1, false, true, true);
    private static final MobEffectInstance BOW_ARMOR = new MobEffectInstance(MobEffects.MOVEMENT_SPEED, -1, 1, false, false, true);
    private static final MobEffectInstance HORN_ARMOR = new MobEffectInstance(MobEffects.DAMAGE_BOOST, 400, 1, false, false, true);
    private static final MobEffectInstance SEA_ARMOR = new MobEffectInstance(MobEffects.DOLPHINS_GRACE, -1, 0, false, false, true);
    private static final MobEffectInstance PIRATE_ARMOR = new MobEffectInstance(MobEffects.LUCK, -1, 0, false, false, true);
    private static final MobEffectInstance SPIDER_ARMOR = new MobEffectInstance(MobEffects.JUMP, -1, 1, false, false, false);
    private static final MobEffectInstance PHANTOM_ARMOR =  new MobEffectInstance(MobEffects.MOVEMENT_SPEED, -1, 0, false, false, true);
    private static final MobEffectInstance NETHER_ARMOR =  new MobEffectInstance(MobEffects.FIRE_RESISTANCE, -1, 0, false, false, true);
    private static final MobEffectInstance HUSK_ARMOR =  new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, -1, 1, false, false, true);
    private static final MobEffectInstance BAMBOO_BLUE =  new MobEffectInstance(MobEffects.MOVEMENT_SPEED, -1, 1, false, false, true);
    private static final MobEffectInstance SILVERFISH_ARMOR =  new MobEffectInstance(MobEffects.DIG_SPEED, -1, 0, false, false, true);
    private static final MobEffectInstance SKULK_ARMOR =  new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, -1, 1, false, false, true);
    private static final MobEffectInstance STRAWHAT_ARMOR =  new MobEffectInstance(MobEffects.WATER_BREATHING, -1, 0, false, false, true);
    private final String bonusTooltip;
    private final boolean hasTooltip;

    /**
     * Dual Hashmap that inherits old declared effects when a new set is equipped, preventing
     * incompatibility when either post-indirect or pre-direct status effects are applied.
     */

    private static final Map<UUID, Map<KQArmorMaterials, Boolean>> effectAppliedByArmorMap = new ConcurrentHashMap<>();

    public KQArmorItem(KQArmorMaterials material, Type type, Properties settings, boolean hasTooltip) {
        super(material, type, settings);
        this.bonusTooltip = material.getKeyName();
        this.hasTooltip = hasTooltip;
    }

    /**
     * Enables or disables tooltips based on the "enable" boolean value in the configuration file
     */

    public enum ArmorSet {
        DEEPSLATE(() -> KnightQuestConfig.DEEPSLATESET),
        EVOKER(() -> KnightQuestConfig.EVOKERSET),
        SQUIRE(() -> KnightQuestConfig.SQUIRESET),
        BLAZE(() -> KnightQuestConfig.BLAZESET),
        DRAGON(() -> KnightQuestConfig.DRAGONSET),
        BAMBOO_GREEN(() -> KnightQuestConfig.BAMBOOSET_GREEN),
        SHINOBI(() -> KnightQuestConfig.SHINOBI),
        BAMBOO(() -> KnightQuestConfig.BAMBOOSET),
        PATH(() -> KnightQuestConfig.PATHSET),
        BOW(() -> KnightQuestConfig.BOWSET),
        BAT(() -> KnightQuestConfig.BATSET),
        SHIELD(() -> KnightQuestConfig.SHIELDSET),
        PHANTOM(() -> KnightQuestConfig.PHANTOMSET),
        HORN(() -> KnightQuestConfig.HORNSET),
        SEA(() -> KnightQuestConfig.SEASET),
        PIRATE(() -> KnightQuestConfig.PIRATESET),
        SPIDER(() -> KnightQuestConfig.SPIDERSET),
        NETHER(() -> KnightQuestConfig.NETHERSET),
        SKULK(() -> KnightQuestConfig.SKULK),
        STRAWHAT(() -> KnightQuestConfig.STRAWHATSET),
        ENDERMAN(() -> KnightQuestConfig.ENDERMANSET),
        VETERAN(() -> KnightQuestConfig.VETERANSET),
        FORZE(() -> KnightQuestConfig.FORZESET),
        CREEPER(() -> KnightQuestConfig.CREEPERSET),
        POLAR(() -> KnightQuestConfig.POLAR),
        SILVER(() -> KnightQuestConfig.SILVERSET),
        HOLLOW(() -> KnightQuestConfig.HOLLOWSET),
        WITHER(() -> KnightQuestConfig.WITHERSET),
        APPLE(() -> KnightQuestConfig.APPLE_SET),
        CONQUISTADOR(() -> KnightQuestConfig.CONQUISTADORSET),
        WITCH(() -> KnightQuestConfig.WITCH),
        TENGU(() -> KnightQuestConfig.TENGU_HELMET),
        HUSK(() -> KnightQuestConfig.HUSKSET),
        BAMBOO_BLUE(() -> KnightQuestConfig.BAMBOOSET_BLUE),
        WARLORD(() -> KnightQuestConfig.WARLORDSET),
        ZOMBIE(() -> KnightQuestConfig.ZOMBIESET),
        SILVERFISH(() -> KnightQuestConfig.SILVERFISHSET),
        SKELETON(() -> KnightQuestConfig.SKELETONSET);

        private final BooleanSupplier configValue;

        ArmorSet(BooleanSupplier configValue) {
            this.configValue = configValue;
        }

        public boolean isEnabled() {
            return this.configValue.getAsBoolean();
        }
    }

    private boolean isArmorSetConfigEnabled(String bonusTooltip) {
        try {
            ArmorSet armorSet = ArmorSet.valueOf(bonusTooltip.toUpperCase());
            return armorSet.isEnabled();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Adds `passive ability` tooltips to each KQArmorItem corresponding to each registered armor set. Uses the
     * same name as the material registered for each individual armor set, as they are essentially identical.
     */

    @Override
    public void appendHoverText(@NotNull ItemStack pStack, @Nullable Level pLevel, @NotNull List<Component> pTooltipComponents, @NotNull TooltipFlag pIsAdvanced) {
        if (hasTooltip && isArmorSetConfigEnabled(bonusTooltip))
            if (!Objects.equals(bonusTooltip, "chainmail") && !Objects.equals(bonusTooltip, "tengu")) {
                if (KnightQuestConfig.REQUIRED_ARMOR_PIECES < 4) {
                    pTooltipComponents.add(Component.translatable("tooltip.item.knightquest.set_bonus"));
                } else {
                    pTooltipComponents.add(Component.translatable("tooltip.item.knightquest.full_set_bonus"));
                }

                pTooltipComponents.add(Component.translatable("tooltip.item.knightquest." + bonusTooltip + "_helmet.bonus",
                        "§7§o-" + (int) Math.floor(KnightQuestConfig.EVOKER_DARKNESS_CHANCE * 100) + "%",
                        "§7§o-" + (int) Math.floor(KnightQuestConfig.BLAZE_FIRE_CHANCE * 100) + "%",
                        "§7§o-" + ((int) Math.floor(KnightQuestConfig.DRAGONSET_DAMAGE_MULTIPLIER * 100 - 100)) + "%",
                        "§7§o" + KnightQuestConfig.SKULK_MAX_LIGHT_LEVEL,
                        "§7§o-" + (int) Math.floor(KnightQuestConfig.CHANCE_ENDERMANSET * 100) + "%",
                        "§7§o" + KnightQuestConfig.TELEPORT_RADIUS_ENDERMANSET,
                        "§7§o-" + (int) Math.floor(KnightQuestConfig.FORZESET_DEFLECT_CHANCE * 100) + "%",
                        "§7§o" + (100 - KnightQuestConfig.CREEPER_EXPLOSION_DAMAGE_MULTIPLIER * 100) + "%",
                        "§7§o-" + (int) Math.floor(KnightQuestConfig.SILVERSET_BURN_CHANCE * 100) + "%",
                        "§7§o" + (int) Math.floor(KnightQuestConfig.HOLLOWSET_HEALING_MULTIPLIER * 100) + "%",
                        "§7§o-" + (int) Math.floor(KnightQuestConfig.WITHERSET_WITHER_CHANCE * 100) + "%",
                        "§7§o" + Math.floor(KnightQuestConfig.ZOMBIESET_HEALING_AMOUNT),
                        "§7§o" + KnightQuestConfig.ZOMBIESET_HEALING_TICKS / 20,
                        "§7§o" + KnightQuestConfig.SILVERFISH_EFFECT_MAX_HEIGHT));
            } else if (Objects.equals(bonusTooltip, "tengu")) {
                pTooltipComponents.add(Component.translatable("tooltip.item.knightquest.full_helmet_bonus"));
                pTooltipComponents.add(Component.translatable("tooltip.item.knightquest." + bonusTooltip + "_helmet.bonus"));
            }

        super.appendHoverText(pStack, pLevel, pTooltipComponents, pIsAdvanced);
    }

    /**
     * Ticks the inventory of each player.
     */

    @Override
    public void onInventoryTick(ItemStack stack, @NotNull Level level, Player player, int slotIndex, int selectedIndex) {
        if(!level.isClientSide()) {

            UUID playerUUID = player.getUUID();

            if (KnightQuestConfig.PATHSET)
                if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.PATHSET) && level.isDay()) {
                    if (!Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(playerUUID, k -> new ConcurrentHashMap<>()).getOrDefault(KQArmorMaterials.PATHSET, false))) {
                        player.addEffect(new MobEffectInstance(PATH_ARMOR));
                        effectAppliedByArmorMap.get(playerUUID).put(KQArmorMaterials.PATHSET, true);
                    }
                } else {
                    if (Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(playerUUID, k -> new ConcurrentHashMap<>()).getOrDefault(KQArmorMaterials.PATHSET, false))) {
                        player.removeEffect(MobEffects.MOVEMENT_SPEED);
                        effectAppliedByArmorMap.get(playerUUID).put(KQArmorMaterials.PATHSET, false);
                    }
                }

            if (KnightQuestConfig.BOWSET)
                if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.BOWSET) && player.getMainHandItem().getItem() instanceof ProjectileWeaponItem) {
                    if (!Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(playerUUID, k -> new ConcurrentHashMap<>()).getOrDefault(KQArmorMaterials.BOWSET, false))) {
                        player.addEffect(new MobEffectInstance(BOW_ARMOR));
                        effectAppliedByArmorMap.get(playerUUID).put(KQArmorMaterials.BOWSET, true);
                    }
                } else {
                    if (Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(playerUUID, k -> new ConcurrentHashMap<>()).getOrDefault(KQArmorMaterials.BOWSET, false))) {
                        player.removeEffect(MobEffects.MOVEMENT_SPEED);
                        effectAppliedByArmorMap.get(playerUUID).put(KQArmorMaterials.BOWSET, false);
                    }
                }

            if (KnightQuestConfig.BATSET)
                if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.BATSET) && level.isNight()) {
                    if (!Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(playerUUID, k -> new ConcurrentHashMap<>()).getOrDefault(KQArmorMaterials.BATSET, false))) {
                        player.addEffect(new MobEffectInstance(BAT_ARMOR));
                        effectAppliedByArmorMap.get(playerUUID).put(KQArmorMaterials.BATSET, true);
                    }
                } else {
                    if (Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(playerUUID, k -> new ConcurrentHashMap<>()).getOrDefault(KQArmorMaterials.BATSET, false))) {
                        player.removeEffect(MobEffects.NIGHT_VISION);
                        effectAppliedByArmorMap.get(playerUUID).put(KQArmorMaterials.BATSET, false);
                    }
                }

            if (KnightQuestConfig.SHIELDSET)
                if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.SHIELDSET)) {
                    if (!Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(playerUUID, k -> new ConcurrentHashMap<>()).getOrDefault(KQArmorMaterials.SHIELDSET, false))) {
                        player.addEffect(new MobEffectInstance(SHIELD_ARMOR));
                        effectAppliedByArmorMap.get(playerUUID).put(KQArmorMaterials.SHIELDSET, true);
                    }
                } else {
                    if (Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(playerUUID, k -> new ConcurrentHashMap<>()).getOrDefault(KQArmorMaterials.SHIELDSET, false))) {
                        player.removeEffect(MobEffects.DAMAGE_RESISTANCE);
                        effectAppliedByArmorMap.get(playerUUID).put(KQArmorMaterials.SHIELDSET, false);
                    }
                }

            if (KnightQuestConfig.PHANTOMSET)
                if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.PHANTOMSET) && level.isNight()) {
                    if (!Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(playerUUID, k -> new ConcurrentHashMap<>()).getOrDefault(KQArmorMaterials.PHANTOMSET, false))) {
                        player.addEffect(new MobEffectInstance(PHANTOM_ARMOR));
                        effectAppliedByArmorMap.get(playerUUID).put(KQArmorMaterials.PHANTOMSET, true);
                    }
                } else {
                    if (Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(playerUUID, k -> new ConcurrentHashMap<>()).getOrDefault(KQArmorMaterials.PHANTOMSET, false))) {
                        player.removeEffect(MobEffects.MOVEMENT_SPEED);
                        effectAppliedByArmorMap.get(playerUUID).put(KQArmorMaterials.PHANTOMSET, false);
                    }
                }

            if (KnightQuestConfig.SEASET)
                if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.SEASET) && player.isUnderWater()) {
                    if (!Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(playerUUID, k -> new ConcurrentHashMap<>()).getOrDefault(KQArmorMaterials.SEASET, false))) {
                        player.addEffect(new MobEffectInstance(SEA_ARMOR));
                        effectAppliedByArmorMap.get(playerUUID).put(KQArmorMaterials.SEASET, true);
                    }
                } else {
                    if (Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(playerUUID, k -> new ConcurrentHashMap<>()).getOrDefault(KQArmorMaterials.SEASET, false))) {
                        player.removeEffect(MobEffects.DOLPHINS_GRACE);
                        effectAppliedByArmorMap.get(playerUUID).put(KQArmorMaterials.SEASET, false);
                    }
                }

            if (KnightQuestConfig.PIRATESET)
                if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.PIRATESET)) {
                    if (!Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(playerUUID, k -> new ConcurrentHashMap<>()).getOrDefault(KQArmorMaterials.PIRATESET, false))) {
                        player.addEffect(new MobEffectInstance(PIRATE_ARMOR));
                        effectAppliedByArmorMap.get(playerUUID).put(KQArmorMaterials.PIRATESET, true);
                    }
                } else {
                    if (Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(playerUUID, k -> new ConcurrentHashMap<>()).getOrDefault(KQArmorMaterials.PIRATESET, false))) {
                        player.removeEffect(MobEffects.LUCK);
                        effectAppliedByArmorMap.get(playerUUID).put(KQArmorMaterials.PIRATESET, false);
                    }
                }

            if (KnightQuestConfig.SPIDERSET)
                if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.SPIDERSET) && player.isShiftKeyDown()) {
                    if (!Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(playerUUID, k -> new ConcurrentHashMap<>()).getOrDefault(KQArmorMaterials.SPIDERSET, false))) {
                        player.addEffect(new MobEffectInstance(SPIDER_ARMOR));
                        effectAppliedByArmorMap.get(playerUUID).put(KQArmorMaterials.SPIDERSET, true);
                    }
                } else {
                    if (Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(playerUUID, k -> new ConcurrentHashMap<>()).getOrDefault(KQArmorMaterials.SPIDERSET, false))) {
                        player.removeEffect(MobEffects.JUMP);
                        effectAppliedByArmorMap.get(playerUUID).put(KQArmorMaterials.SPIDERSET, false);
                    }
                }

            if (KnightQuestConfig.NETHERSET)
                if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.NETHERSET)) {
                    if (!Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(playerUUID, k -> new ConcurrentHashMap<>()).getOrDefault(KQArmorMaterials.NETHERSET, false))) {
                        player.addEffect(new MobEffectInstance(NETHER_ARMOR));
                        effectAppliedByArmorMap.get(playerUUID).put(KQArmorMaterials.NETHERSET, true);
                    }
                } else {
                    if (Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(playerUUID, k -> new ConcurrentHashMap<>()).getOrDefault(KQArmorMaterials.NETHERSET, false))) {
                        player.removeEffect(MobEffects.FIRE_RESISTANCE);
                        effectAppliedByArmorMap.get(playerUUID).put(KQArmorMaterials.NETHERSET, false);
                    }
                }

            if (KnightQuestConfig.SKULK)
                if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.SKULK) && player.level().getMaxLocalRawBrightness(player.blockPosition()) <= KnightQuestConfig.SKULK_MAX_LIGHT_LEVEL) {
                    if (!Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(playerUUID, k -> new ConcurrentHashMap<>()).getOrDefault(KQArmorMaterials.SKULK, false))) {
                        player.addEffect(new MobEffectInstance(SKULK_ARMOR));
                        effectAppliedByArmorMap.get(playerUUID).put(KQArmorMaterials.SKULK, true);
                    }
                } else {
                    if (Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(playerUUID, k -> new ConcurrentHashMap<>()).getOrDefault(KQArmorMaterials.SKULK, false))) {
                        player.removeEffect(MobEffects.DAMAGE_RESISTANCE);
                        effectAppliedByArmorMap.get(playerUUID).put(KQArmorMaterials.SKULK, false);
                    }
                }

            if (KnightQuestConfig.STRAWHATSET)
                if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.STRAWHATSET)) {
                    if (!Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(playerUUID, k -> new ConcurrentHashMap<>()).getOrDefault(KQArmorMaterials.STRAWHATSET, false))) {
                        player.addEffect(new MobEffectInstance(STRAWHAT_ARMOR));
                        effectAppliedByArmorMap.get(playerUUID).put(KQArmorMaterials.STRAWHATSET, true);
                    }
                } else {
                    if (Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(playerUUID, k -> new ConcurrentHashMap<>()).getOrDefault(KQArmorMaterials.STRAWHATSET, false))) {
                        player.removeEffect(MobEffects.WATER_BREATHING);
                        effectAppliedByArmorMap.get(playerUUID).put(KQArmorMaterials.STRAWHATSET, false);
                    }
                }

        }

        super.onInventoryTick(stack, level, player, slotIndex, selectedIndex);
    }

    public static void applyHornSetBonus(Player player, DamageSource source) {
        if (KnightQuestConfig.HORNSET && source.getEntity() instanceof Enemy && KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.HORNSET)) {
            player.addEffect(new MobEffectInstance(HORN_ARMOR));
        }

    }

    public static void applyBambooSetBonus(ServerPlayer player, DamageSource source, float amount) {
        if (!KnightQuestConfig.BAMBOOSET || !source.is(DamageTypes.FALL) || !KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.BAMBOOSET)) {
            return;
        }

        final int particleCount = 80;
        final double particleRadius = 1.2;

        for (int i = 0; i < particleCount; i++) {
            final double angleOffset = (2 * Math.PI / particleCount) * i;
            final double xParticleOffset = particleRadius * Math.cos(angleOffset);
            final double zParticleOffset = particleRadius * Math.sin(angleOffset);

            player.connection.send(new ClientboundLevelParticlesPacket(
                    ParticleTypes.CAMPFIRE_COSY_SMOKE, true, player.getX() + xParticleOffset, player.getY() + 0.1, player.getZ() + zParticleOffset,
                    0.2f, 0.05f, 0.2f, 0.0f, 1
            ));

        }

        boolean pushPlayers = KnightQuestConfig.BAMBOOSET_PUSH_PLAYERS;

        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(3.5),
                e -> e != player && e.isPushable() && (pushPlayers || !(e instanceof Player)))) {
            Vec3 direction = target.position().subtract(player.position()).normalize().scale(amount * 0.5);
            target.push(direction.x, direction.y + 0.5, direction.z);
            target.hurtMarked = true;
        }

    }

    /**
     * Every event related to armor sets.
     */

    @Mod.EventBusSubscriber(modid = KnightQuest.MOD_ID)
    public static class ArmorStatusManagerEvents {

        /**
         * Manages individual jump states for each player on the server, ensuring that there will
         * not be infinite jumps when there are more than two players present.
         */

        private static final Map<UUID, Boolean> doubleJumpStates = new HashMap<>();

        private static boolean isTeleportPositionValid(Level level, BlockPos pos) {
            return !level.getBlockState(pos.below()).isAir() && level.getBlockState(pos).isAir() && level.getBlockState(pos.above()).isAir();
        }

        @SubscribeEvent
        public static void onLivingHurt(LivingHurtEvent event) {

            // Kukri
            if (event.getSource().getEntity() instanceof LivingEntity livingEntity) {
                if (livingEntity.getMainHandItem().getItem() == KnightQuestWeapons.KUKRI.get() && KnightQuestConfig.KUKRI) {
                    event.getEntity().setTicksFrozen(event.getEntity().getTicksFrozen() + KnightQuestConfig.FREEZE_TICKS_KUKRI);
                }
            }

            if (event.getSource().getEntity() instanceof Player player && event.getEntity() != null) {

                ItemStack stack = player.getMainHandItem();

                // Uchigatana
                if (stack.getItem() instanceof UchigatanaWeapon && KnightQuestConfig.UCHIGATANA) {
                    if (stack.getOrCreateTag().getBoolean("ShouldDoActiveAttack")) {
                        stack.getOrCreateTag().putBoolean("ShouldDoActiveAttack", false);
                        event.setAmount((float) (event.getAmount() + event.getAmount() * KnightQuestConfig.EXTRA_DAMAGE_UCHIGATANA));
                        event.getEntity().addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 1, false, false));
                    }
                    if (event.getEntity().getHealth() < KnightQuestConfig.ENEMY_HEALTH_PASSIVE_UCHIGATANA * event.getEntity().getMaxHealth()) {
                        event.setAmount((float) (event.getAmount() + event.getAmount() * KnightQuestConfig.EXTRA_DAMAGE_PASSIVE_UCHIGATANA));
                    }
                }

                // Cleaver
                if (stack.getItem() instanceof CleaverWeapon && KnightQuestConfig.CLEAVER) {
                    if (event.getEntity().getHealth() > KnightQuestConfig.ENEMY_HEALTH_PASSIVE_CLEAVER * event.getEntity().getMaxHealth()) {
                        event.setAmount((float) (event.getAmount() + event.getAmount() * KnightQuestConfig.EXTRA_DAMAGE_PASSIVE_CLEAVER));
                    }
                }
            }

            // Khopesh
            if (event.getEntity() instanceof Player player) {
                ItemStack stack = player.getMainHandItem();
                Entity attacker = event.getSource().getEntity();
                // Thorns damage is never reflected back, so two players reflecting each other can't loop
                if (stack.getItem() instanceof KhopeshWeapon && attacker != null && attacker != player && !event.getSource().is(DamageTypes.THORNS) && KnightQuestConfig.KHOPESH) {
                    if (player.level().getGameTime() - stack.getOrCreateTag().getLong("KhopeshActive") < KnightQuestConfig.REFLECTION_TIME_KHOPESH) {
                        attacker.hurt(player.damageSources().thorns(player), event.getAmount() * 0.5F);
                    }
                }
            }

            // Khopesh
            if (event.getSource().getEntity() instanceof LivingEntity livingEntity) {
                if (livingEntity.getMainHandItem().getItem() == KnightQuestWeapons.KHOPESH.get() && KnightQuestConfig.KHOPESH && livingEntity.getRandom().nextFloat() <= KnightQuestConfig.CHANCE_BURN_KHOPESH) {
                    event.getEntity().setSecondsOnFire(livingEntity.getRandom().nextInt(7) + 1);
                }
            }

            // Victim: Player (Source ~-> Attacker)

            if (event.getEntity() instanceof Player player) {

                if (KnightQuestConfig.DEEPSLATESET)
                    if (event.getSource().is(DamageTypes.FALL) && KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.DEEPSLATESET)) {
                        float originalDamage = event.getAmount();
                        float reducedDamage = (float) (originalDamage * KnightQuestConfig.DEEPSLATE_FALL_DAMAGE_MULTIPLIER);
                        event.setAmount(reducedDamage);
                    }

                if (KnightQuestConfig.EVOKERSET)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.EVOKERSET)) {
                        Random random = new Random();
                        if (event.getSource().getEntity() != null && event.getSource().getEntity() instanceof LivingEntity entity && random.nextFloat() < (float) KnightQuestConfig.EVOKER_DARKNESS_CHANCE)
                            entity.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 120, 0, false, false, true));
                    }

                if (KnightQuestConfig.SQUIRESET)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.SQUIRESET)) {
                        event.setAmount((float) (event.getAmount() * KnightQuestConfig.SQUIRE_DAMAGE_RECEIVED_MULTIPLIER));
                    }

                if (KnightQuestConfig.BLAZESET)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.BLAZESET)) {
                        Random random = new Random();
                        if (event.getSource().getEntity() != null && random.nextFloat() < (float) KnightQuestConfig.BLAZE_FIRE_CHANCE)
                            event.getSource().getEntity().setSecondsOnFire(Mth.nextInt(player.getRandom(), KnightQuestConfig.BLAZE_FIRE_DURATION_MIN, KnightQuestConfig.BLAZE_FIRE_DURATION_MAX));
                    }

                if (KnightQuestConfig.DRAGONSET)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.DRAGONSET))
                        if (event.getSource().is(DamageTypes.DRAGON_BREATH))
                            event.setAmount(0);

                if (KnightQuestConfig.BAMBOOSET_GREEN)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.BAMBOOSET_GREEN))
                        if (player.hasEffect(MobEffects.POISON) && (event.getSource().is(DamageTypes.MAGIC) || event.getSource().is(DamageTypes.INDIRECT_MAGIC))) {
                            event.setAmount(0);
                            player.removeEffect(MobEffects.POISON);
                        }

                if (KnightQuestConfig.SHINOBI)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.SHINOBI) && event.getSource().getEntity() != null) {
                        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 1, false, false, true));
                    }

                applyHornSetBonus(player, event.getSource());

                if (player instanceof ServerPlayer serverPlayer)
                    applyBambooSetBonus(serverPlayer, event.getSource(), event.getAmount());

                if (KnightQuestConfig.ENDERMANSET)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.ENDERMANSET) && event.getSource().getEntity() != null) {

                        Random random = new Random();
                        if (random.nextFloat() < KnightQuestConfig.CHANCE_ENDERMANSET) {
                            int radius = KnightQuestConfig.TELEPORT_RADIUS_ENDERMANSET;
                            BlockPos playerPos = player.blockPosition();
                            List<BlockPos> validPositions = new ArrayList<>();

                            for (int x = -radius; x <= radius; x++) {
                                for (int y = -radius; y <= radius; y++) {
                                    for (int z = -radius; z <= radius; z++) {
                                        BlockPos targetPos = new BlockPos(playerPos.getX() + x, playerPos.getY() + y, playerPos.getZ() + z);

                                        if (isTeleportPositionValid(player.level(), targetPos)) {
                                            validPositions.add(targetPos);
                                        }
                                    }
                                }
                            }

                            if (!validPositions.isEmpty()) {
                                BlockPos randomPos = validPositions.get(random.nextInt(validPositions.size()));
                                event.setAmount(0);

                                player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
                                player.teleportTo(randomPos.getX(), randomPos.getY(), randomPos.getZ());
                            }

                        }
                    }

                if (KnightQuestConfig.VETERANSET)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.VETERANSET) && player.getHealth() < player.getMaxHealth() * 0.5) {
                        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 0, false, false, true));
                        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 1, false, false, true));
                    }

                if (KnightQuestConfig.FORZESET)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.FORZESET)) {
                        Random random = new Random();
                        if (event.getSource().getEntity() != null && random.nextFloat() < KnightQuestConfig.FORZESET_DEFLECT_CHANCE)
                            event.getSource().getEntity().hurt(event.getSource(), event.getAmount() * (float) KnightQuestConfig.FORZESET_DEFLECT_DAMAGE);
                    }

                if (KnightQuestConfig.CREEPERSET)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.CREEPERSET)) {
                        if (event.getSource().getEntity() != null && (event.getSource().is(DamageTypes.EXPLOSION) || event.getSource().is(DamageTypes.PLAYER_EXPLOSION)))
                            event.setAmount((float) (event.getAmount() * KnightQuestConfig.CREEPER_EXPLOSION_DAMAGE_MULTIPLIER));
                    }

                if (KnightQuestConfig.POLAR)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.POLAR)) {
                        if (event.getSource().getEntity() != null && (event.getSource().is(DamageTypes.FREEZE)))
                            event.setAmount(0);
                    }

            }

            // Attacker: Player

            if (event.getSource().getEntity() instanceof Player player && event.getEntity() != null) {

                if (KnightQuestConfig.SILVERSET)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.SILVERSET) && player.level().isNight()) {
                        Random random = new Random();
                        if (random.nextFloat() < KnightQuestConfig.SILVERSET_BURN_CHANCE) {
                            event.getEntity().setSecondsOnFire(random.nextInt(2, 8));
                        }
                    }

                if (KnightQuestConfig.HOLLOWSET)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.HOLLOWSET))
                        player.heal(Math.min((float) (event.getAmount() * KnightQuestConfig.HOLLOWSET_HEALING_MULTIPLIER), event.getEntity().getHealth()));

                if (KnightQuestConfig.DRAGONSET)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.DRAGONSET))
                        event.setAmount((float) (event.getAmount() * KnightQuestConfig.DRAGONSET_DAMAGE_MULTIPLIER));

                if (KnightQuestConfig.WITHERSET)
                    if (event.getSource().is(DamageTypes.ARROW) && KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.WITHERSET)) {
                        Random random = new Random();
                        if (event.getSource().getEntity() != null && random.nextFloat() < KnightQuestConfig.WITHERSET_WITHER_CHANCE)
                            event.getEntity().addEffect(new MobEffectInstance(MobEffects.WITHER, 120, 0, false, false, false));
                    }
            }
        }

        @SubscribeEvent
        public static void onLivingUpdate(LivingEntityUseItemEvent.Finish event) {
            if (event.getEntity() instanceof Player player)
                if (KnightQuestConfig.APPLE_SET)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.APPLE_SET))
                        if (event.getItem().getItem().equals(Items.GOLDEN_APPLE)) {
                            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1, false, true, true));
                            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 4800, 1, false, true, true));
                            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 2400, 0, false, true, true));
                        }
        }

        @SubscribeEvent
        public static void onLivingDead(LivingDeathEvent event) {
            if (event.getEntity() != null && event.getSource().getEntity() instanceof Player player) {
                if (KnightQuestConfig.CONQUISTADORSET)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.CONQUISTADORSET)) {
                        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 1, false, true, true));
                    }

                if (KnightQuestConfig.WITCH)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.WITCH)) {
                        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 0, false, true, true));
                    }
            }
        }

        @SubscribeEvent
        public static void onLivingTick(LivingEvent.LivingTickEvent event) {
            if (event.getEntity() instanceof Player player) {

                ItemStack helmet = player.getInventory().getArmor(3);
                ItemStack stack = player.getMainHandItem();

                if ((KnightQuestConfig.TENGU_HELMET && helmet.getItem().equals(KnightQuestItems.TENGU_HELMET.get()))
                        || (KnightQuestConfig.NAIL && stack.getItem() instanceof NailWeapon && stack.getOrCreateTag().getBoolean("Activated"))) {
                    boolean canDoubleJump = doubleJumpStates.getOrDefault(player.getUUID(), true);

                    if (!player.onGround() && player.getDeltaMovement().y < 0 && canDoubleJump) {
                        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> handleClientSideDoubleJump(player));
                    }

                    if (player.onGround())
                        doubleJumpStates.put(player.getUUID(), true);
                }

                if (stack.getItem() instanceof PaladinWeapon && KnightQuestConfig.PALADIN) {
                    if (player.tickCount % KnightQuestConfig.REGEN_TICKS_PALADIN == 0 && player.getHealth() < player.getMaxHealth() * KnightQuestConfig.REGEN_MAX_PALADIN && stack.getOrCreateTag().getBoolean("Activated"))
                        player.heal(KnightQuestConfig.REGEN_HP_PALADIN);
                }

                if (KnightQuestConfig.HUSKSET)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.HUSKSET) && (player.level().getBiome(new BlockPos((int) player.getX(), (int) player.getY(), (int) player.getZ())).is(Biomes.DESERT)
                            || player.level().getBiome(new BlockPos((int) player.getX(), (int) player.getY(), (int) player.getZ())).is(Biomes.BADLANDS)
                                || player.level().getBiome(new BlockPos((int) player.getX(), (int) player.getY(), (int) player.getZ())).is(Biomes.BEACH))) {
                        if (!Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(player.getUUID(), k -> new HashMap<>()).getOrDefault(KQArmorMaterials.HUSKSET, false))) {
                            player.addEffect(new MobEffectInstance(HUSK_ARMOR));
                            effectAppliedByArmorMap.get(player.getUUID()).put(KQArmorMaterials.HUSKSET, true);
                        }
                    } else {
                        if (Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(player.getUUID(), k -> new HashMap<>()).getOrDefault(KQArmorMaterials.HUSKSET, false))) {
                            player.removeEffect(MobEffects.DAMAGE_RESISTANCE);
                            effectAppliedByArmorMap.get(player.getUUID()).put(KQArmorMaterials.HUSKSET, false);
                        }
                    }

                if (KnightQuestConfig.BAMBOOSET_BLUE)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.BAMBOOSET_BLUE) && (player.level().getBiome(new BlockPos((int) player.getX(), (int) player.getY(), (int) player.getZ())).is(Biomes.JUNGLE)
                            || player.level().getBiome(new BlockPos((int) player.getX(), (int) player.getY(), (int) player.getZ())).is(Biomes.BAMBOO_JUNGLE)
                                || player.level().getBiome(new BlockPos((int) player.getX(), (int) player.getY(), (int) player.getZ())).is(Biomes.SPARSE_JUNGLE))) {
                        if (!Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(player.getUUID(), k -> new HashMap<>()).getOrDefault(KQArmorMaterials.BAMBOOSET_BLUE, false))) {
                            player.addEffect(new MobEffectInstance(BAMBOO_BLUE));
                            effectAppliedByArmorMap.get(player.getUUID()).put(KQArmorMaterials.BAMBOOSET_BLUE, true);
                        }
                    } else {
                        if (Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(player.getUUID(), k -> new HashMap<>()).getOrDefault(KQArmorMaterials.BAMBOOSET_BLUE, false))) {
                            player.removeEffect(MobEffects.MOVEMENT_SPEED);
                            effectAppliedByArmorMap.get(player.getUUID()).put(KQArmorMaterials.BAMBOOSET_BLUE, false);
                        }
                    }

                if (KnightQuestConfig.WARLORDSET)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.WARLORDSET)) {
                        for (Entity entity : player.level().getEntitiesOfClass(Player.class, player.getBoundingBox().inflate(KnightQuestConfig.WARLORD_SET_EFFECT_RADIUS))) {
                            if (KnightQuestConfig.SHOULD_WARLORD_SET_EFFECT_APPLY_TO_ITSELF) {
                                if (entity instanceof Player nearbyPlayer) {
                                    nearbyPlayer.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 0, false, false, true));
                                }
                            } else {
                                if (entity instanceof Player nearbyPlayer && entity != player) {
                                    nearbyPlayer.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 0, false, false, true));
                                }
                            }
                        }
                    }

                if (KnightQuestConfig.ZOMBIESET)
                    if (!player.level().isClientSide) {
                        if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.ZOMBIESET) && player.level().isNight()) {
                            if (player.tickCount % KnightQuestConfig.ZOMBIESET_HEALING_TICKS == 0) {
                                player.heal((float) KnightQuestConfig.ZOMBIESET_HEALING_AMOUNT);
                            }
                        }
                    }

                if (KnightQuestConfig.POLAR)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.POLAR) && player.getTicksFrozen() > 0)
                        player.setTicksFrozen(0);

                if (KnightQuestConfig.SILVERFISHSET)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.SILVERFISHSET) && player.getY() < KnightQuestConfig.SILVERFISH_EFFECT_MAX_HEIGHT) {
                        if (!Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(player.getUUID(), k -> new HashMap<>()).getOrDefault(KQArmorMaterials.SILVERFISHSET, false))) {
                            player.addEffect(new MobEffectInstance(SILVERFISH_ARMOR));
                            effectAppliedByArmorMap.get(player.getUUID()).put(KQArmorMaterials.SILVERFISHSET, true);
                        }
                    } else {
                        if (Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(player.getUUID(), k -> new HashMap<>()).getOrDefault(KQArmorMaterials.SILVERFISHSET, false))) {
                            player.removeEffect(MobEffects.DIG_SPEED);
                            effectAppliedByArmorMap.get(player.getUUID()).put(KQArmorMaterials.SILVERFISHSET, false);
                        }
                    }
            }

        }

        @SubscribeEvent
        public static void onArrowHit(EntityJoinLevelEvent event) {
            if (event.getEntity() instanceof AbstractArrow arrow) {
                if (KnightQuestConfig.SKELETONSET)
                    if (arrow.getOwner() instanceof Player player && KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.SKELETONSET)) {
                        arrow.setPierceLevel((byte) 5);
                    }
            }
        }

        @OnlyIn(Dist.CLIENT)
        private static void handleClientSideDoubleJump(Player player) {
            if (Minecraft.getInstance().options.keyJump.isDown()) {
                boolean canDoubleJump = doubleJumpStates.getOrDefault(player.getUUID(), true);

                if (canDoubleJump) {
                    doubleJumpStates.put(player.getUUID(), false);

                    for (int i = 0; i < 360; i += 60) {
                        double angleRadians = Math.toRadians(i);

                        double particleX = player.getX() + 0.4 * Math.cos(angleRadians);
                        double particleZ = player.getZ() + 0.4 * Math.sin(angleRadians);

                        player.level().addParticle(ParticleTypes.CLOUD, particleX, player.getY(), particleZ, 0d, 0.35d, 0d);
                    }

                    player.jumpFromGround();
                }
            }
        }

    }

}