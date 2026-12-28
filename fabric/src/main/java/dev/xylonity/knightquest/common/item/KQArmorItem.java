package dev.xylonity.knightquest.common.item;

import dev.xylonity.knightquest.common.item.weapons.PaladinWeapon;
import dev.xylonity.knightquest.common.material.KQArmorMaterials;
import dev.xylonity.knightquest.config.KnightQuestConfig;
import dev.xylonity.knightquest.registry.KnightQuestItems;
import dev.xylonity.knightquest.registry.KnightQuestWeapons;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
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
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BooleanSupplier;

public class KQArmorItem extends ArmorItem {

    /**
     * Dual Hashmap that inherits old declared effects when a new set is equipped, preventing
     * incompatibility when either post-indirect or pre-direct status effects are applied.
     */

    private static final Map<UUID, Map<KQArmorMaterials, Boolean>> effectAppliedByArmorMap = new ConcurrentHashMap<>();

    private final String bonusTooltip;
    private final boolean hasTooltip;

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
     * Declaration of static effects for certain armors.
     */

    private static final MobEffectInstance SHIELD_ARMOR = new MobEffectInstance (MobEffects.DAMAGE_RESISTANCE, -1, 0, false, false, true);
    private static final MobEffectInstance BAT_ARMOR = new MobEffectInstance (MobEffects.NIGHT_VISION, -1, 0, false, false, true);
    private static final MobEffectInstance PATH_ARMOR = new MobEffectInstance (MobEffects.MOVEMENT_SPEED, -1, 1, false, true, true);
    private static final MobEffectInstance BOW_ARMOR = new MobEffectInstance (MobEffects.MOVEMENT_SPEED, -1, 1, false, false, true);
    private static final MobEffectInstance HORN_ARMOR = new MobEffectInstance (MobEffects.DAMAGE_BOOST, 400, 1, false, false, true);
    private static final MobEffectInstance SEA_ARMOR = new MobEffectInstance (MobEffects.DOLPHINS_GRACE, -1, 0, false, false, true);
    private static final MobEffectInstance PIRATE_ARMOR = new MobEffectInstance (MobEffects.LUCK, -1, 0, false, false, true);
    private static final MobEffectInstance SPIDER_ARMOR = new MobEffectInstance (MobEffects.JUMP, -1, 1, false, false, false);
    private static final MobEffectInstance PHANTOM_ARMOR =  new MobEffectInstance (MobEffects.MOVEMENT_SPEED, -1, 0, false, false, true);
    private static final MobEffectInstance NETHER_ARMOR =  new MobEffectInstance (MobEffects.FIRE_RESISTANCE, -1, 0, false, false, true);
    private static final MobEffectInstance HUSK_ARMOR =  new MobEffectInstance (MobEffects.DAMAGE_RESISTANCE, -1, 1, false, false, true);
    private static final MobEffectInstance BAMBOO_BLUE =  new MobEffectInstance (MobEffects.MOVEMENT_SPEED, -1, 1, false, false, true);
    private static final MobEffectInstance SILVERFISH_ARMOR =  new MobEffectInstance (MobEffects.DIG_SPEED, -1, 0, false, false, true);
    private static final MobEffectInstance SKULK_ARMOR =  new MobEffectInstance (MobEffects.DAMAGE_RESISTANCE, -1, 1, false, false, true);
    private static final MobEffectInstance STRAWHAT_ARMOR =  new MobEffectInstance (MobEffects.WATER_BREATHING, -1, 0, false, false, true);

    /**
     * Ticks the inventory of each player.
     */

    @Override
    public void inventoryTick(@NotNull ItemStack stack, Level level, @NotNull Entity entity, int slotId, boolean isSelected) {
        if(!level.isClientSide() && entity instanceof Player player) {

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

        super.inventoryTick(stack, level, entity, slotId, isSelected);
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

    public static void applyAppleSetBonus(Player player, ItemStack eaten) {
        if (player.level().isClientSide() || !KnightQuestConfig.APPLE_SET || !eaten.is(Items.GOLDEN_APPLE) || !KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.APPLE_SET)) {
            return;
        }

        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1, false, true, true));
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 4800, 1, false, true, true));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 2400, 0, false, true, true));
    }

    private static boolean isTeleportPositionValid(Level level, BlockPos pos) {
        return !level.getBlockState(pos.below()).isAir() && level.getBlockState(pos).isAir() && level.getBlockState(pos.above()).isAir();
    }

    public static class OnHurtPlayerHandler implements ServerLivingEntityEvents.AllowDamage {

        private static final ThreadLocal<Boolean> isProcessingDamage = ThreadLocal.withInitial(() -> false);

        @Override
        public boolean allowDamage(LivingEntity entity, DamageSource source, float amount) {

            if (isProcessingDamage.get()) {
                return true;
            }

            // Kukri
            if (source.getEntity() instanceof LivingEntity livingEntity) {
                if (livingEntity.getMainHandItem().getItem() == KnightQuestWeapons.KUKRI && KnightQuestConfig.KUKRI) {
                    entity.setTicksFrozen(entity.getTicksFrozen() + KnightQuestConfig.FREEZE_TICKS_KUKRI);
                }
            }

            // Khopesh
            if (source.getEntity() instanceof LivingEntity livingEntity) {
                if (livingEntity.getMainHandItem().getItem() == KnightQuestWeapons.KHOPESH && KnightQuestConfig.KHOPESH && livingEntity.getRandom().nextFloat() <= KnightQuestConfig.CHANCE_BURN_KHOPESH) {
                    entity.setSecondsOnFire(livingEntity.getRandom().nextInt(7) + 1);
                }
            }

            // Victim: Player (Source ~-> Attacker)

            if (entity instanceof Player player) {

                // EVOKERSET
                if (KnightQuestConfig.EVOKERSET)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.EVOKERSET)) {
                        RandomSource random = entity.level().getRandom();
                        if (source.getEntity() instanceof LivingEntity && random.nextFloat() < KnightQuestConfig.EVOKER_DARKNESS_CHANCE)
                            entity.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 120, 0, false, false, true));
                    }

                // DRAGONSET
                if (KnightQuestConfig.DRAGONSET)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.DRAGONSET))
                        if (source.is(DamageTypes.DRAGON_BREATH))
                            return false;

                // BAMBOOSET_GREEN
                if (KnightQuestConfig.BAMBOOSET_GREEN)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.BAMBOOSET_GREEN))
                        if (player.hasEffect(MobEffects.POISON) && (source.is(DamageTypes.MAGIC) || source.is(DamageTypes.INDIRECT_MAGIC))) {
                            player.removeEffect(MobEffects.POISON);
                            return false;
                        }

                // SHINOBI
                if (KnightQuestConfig.SHINOBI)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.SHINOBI) && source.getEntity() != null) {
                        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 1, false, false, true));
                    }

                // HORNSET
                applyHornSetBonus(player, source);

                // BAMBOOSET
                if (player instanceof ServerPlayer serverPlayer)
                    applyBambooSetBonus(serverPlayer, source, amount);

                // ENDERMANSET
                if (KnightQuestConfig.ENDERMANSET)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.ENDERMANSET) && source.getEntity() != null) {

                        RandomSource random = entity.level().getRandom();
                        if (random.nextFloat() < KnightQuestConfig.CHANCE_ENDERMANSET) {
                            int radius = KnightQuestConfig.TELEPORT_RADIUS_ENDERMANSET;
                            BlockPos playerPos = player.blockPosition();
                            List<BlockPos> validPositions = new ArrayList<>();

                            for (int x = -radius; x <= radius; x++) {
                                for (int y = -radius; y <= radius; y++) {
                                    for (int z = -radius; z <= radius; z++) {
                                        BlockPos targetPos = playerPos.offset(x, y, z);

                                        if (isTeleportPositionValid(player.level(), targetPos)) {
                                            validPositions.add(targetPos);
                                        }
                                    }
                                }
                            }

                            if (!validPositions.isEmpty()) {
                                BlockPos randomPos = validPositions.get(random.nextInt(validPositions.size()));

                                player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
                                player.teleportTo(randomPos.getX(), randomPos.getY(), randomPos.getZ());

                                return false;
                            }

                        }
                    }

                // VETERANSET
                if (KnightQuestConfig.VETERANSET)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.VETERANSET) && player.getHealth() < player.getMaxHealth() * 0.5) {
                        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 0, false, false, true));
                        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 1, false, false, true));
                    }

                // FORZESET
                if (KnightQuestConfig.FORZESET)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.FORZESET)) {
                        RandomSource random = entity.level().getRandom();
                        if (source.getEntity() != null && random.nextFloat() < KnightQuestConfig.FORZESET_DEFLECT_CHANCE) {
                            isProcessingDamage.set(true);
                            try {
                                source.getEntity().hurt(source, amount * (float) KnightQuestConfig.FORZESET_DEFLECT_DAMAGE);
                            } finally {
                                isProcessingDamage.set(false);
                            }
                        }
                    }

                // POLAR
                if (KnightQuestConfig.POLAR)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.POLAR)) {
                        if (source.getEntity() != null && (source.is(DamageTypes.FREEZE)))
                            return false;
                    }

            }

            // Attacker: Player

            if (source.getEntity() instanceof Player player) {

                // SILVERSET
                if (KnightQuestConfig.SILVERSET)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.SILVERSET) && player.level().isNight()) {
                        RandomSource random = entity.level().getRandom();
                        if (random.nextFloat() < KnightQuestConfig.SILVERSET_BURN_CHANCE) {
                            entity.setSecondsOnFire(random.nextIntBetweenInclusive(2, 8));
                        }
                    }

                // HOLLOWSET
                if (KnightQuestConfig.HOLLOWSET)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.HOLLOWSET) && source.getEntity() instanceof LivingEntity livingEntity) {
                        isProcessingDamage.set(true);
                        try {
                            player.heal(Math.min((float) (amount * KnightQuestConfig.HOLLOWSET_HEALING_MULTIPLIER), livingEntity.getHealth()));
                        } finally {
                            isProcessingDamage.set(false);
                        }
                    }

                // WITHERSET
                if (KnightQuestConfig.WITHERSET)
                    if (source.is(DamageTypes.ARROW) && KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.WITHERSET)) {
                        RandomSource random = entity.level().getRandom();
                        if (random.nextFloat() < KnightQuestConfig.WITHERSET_WITHER_CHANCE)
                            entity.addEffect(new MobEffectInstance(MobEffects.WITHER, 120, 0, false, false, false));
                    }
            }

            return true;

        }
    }

    public static class OnEntityJoinWorldEvent implements ServerEntityEvents.Load {

        @Override
        public void onLoad(Entity entity, ServerLevel world) {
            if (KnightQuestConfig.SKELETONSET)
                if (entity instanceof AbstractArrow arrow)
                    if (arrow.getOwner() instanceof Player player && KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.SKELETONSET))
                        arrow.setPierceLevel((byte) 5);
        }

    }

    public static class OnEntityDeathWorldEvent implements ServerLivingEntityEvents.AfterDeath {

        @Override
        public void afterDeath(LivingEntity entity, DamageSource damageSource) {
            if (entity != null && damageSource.getEntity() instanceof Player player) {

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

    }

    @Environment(EnvType.CLIENT)
    public static class ClientEventHandlers {

        public static void registerClientEvents() {
            ClientTickEvents.END_CLIENT_TICK.register(ClientEventHandlers::onClientTick);
        }

        /**
         * Manages individual jump states for each player on the server, ensuring that there will
         * not be infinite jumps when there are more than two players present.
         */

        private static final Map<UUID, Boolean> doubleJumpStates = new HashMap<>();

        private static void onClientTick(Minecraft client) {
            LocalPlayer player = client.player;
            if (player == null) return;

            ItemStack stack = player.getMainHandItem();

            if (KnightQuestConfig.TENGU_HELMET && player.getInventory().getArmor(3).getItem() == KnightQuestItems.TENGU_HELMET.get()
                || (KnightQuestConfig.NAIL && stack.getItem() == KnightQuestWeapons.NAIL && stack.getOrCreateTag().getBoolean("Activated"))) {

                boolean canDoubleJump = doubleJumpStates.getOrDefault(player.getUUID(), true);

                if (!player.onGround() && player.getDeltaMovement().y < 0 && canDoubleJump) {
                    if (client.options.keyJump.isDown()) {
                        handleClientSideDoubleJump(player);
                    }
                }

                if (player.onGround()) {
                    doubleJumpStates.put(player.getUUID(), true);
                }
            }
        }

        private static void handleClientSideDoubleJump(LocalPlayer player) {
            UUID playerUUID = player.getUUID();
            boolean canDoubleJump = doubleJumpStates.getOrDefault(playerUUID, true);

            if (canDoubleJump) {
                doubleJumpStates.put(playerUUID, false);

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

    public static class OnEntityTickEvent implements ServerTickEvents.EndTick {

        @Override
        public void onEndTick(MinecraftServer server) {

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {

                ItemStack stack = player.getMainHandItem();

                if (stack.getItem() instanceof PaladinWeapon && KnightQuestConfig.PALADIN) {
                    if (player.tickCount % KnightQuestConfig.REGEN_TICKS_PALADIN == 0 && player.getHealth() < player.getMaxHealth() * KnightQuestConfig.REGEN_MAX_PALADIN && stack.getOrCreateTag().getBoolean("Activated"))
                        player.heal(KnightQuestConfig.REGEN_HP_PALADIN);
                }

                if (KnightQuestConfig.HUSKSET)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.HUSKSET) && (player.level().getBiome(player.blockPosition()).is(Biomes.DESERT)
                            || player.level().getBiome(player.blockPosition()).is(Biomes.BADLANDS)
                            || player.level().getBiome(player.blockPosition()).is(Biomes.BEACH))) {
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
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.BAMBOOSET_BLUE) && (player.level().getBiome(player.blockPosition()).is(Biomes.JUNGLE)
                            || player.level().getBiome(player.blockPosition()).is(Biomes.BAMBOO_JUNGLE)
                            || player.level().getBiome(player.blockPosition()).is(Biomes.SPARSE_JUNGLE))) {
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

                if (!player.level().isClientSide()) {

                    if (KnightQuestConfig.ZOMBIESET)
                        if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.ZOMBIESET) && player.level().isNight()) {
                            if (player.tickCount % KnightQuestConfig.ZOMBIESET_HEALING_TICKS == 0) {
                                player.heal((float) KnightQuestConfig.ZOMBIESET_HEALING_AMOUNT);
                            }
                        }

                }

                if (KnightQuestConfig.POLAR)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.POLAR)) {
                        player.setTicksFrozen(0);
                    }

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

    }

}