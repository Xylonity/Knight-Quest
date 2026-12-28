package dev.xylonity.knightquest.common.item;

import dev.xylonity.knightquest.common.material.KQArmorMaterials;
import dev.xylonity.knightquest.config.KnightQuestConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BooleanSupplier;

public class KQArmorItem extends ArmorItem {

    /**
     * Dual ConcurrentHashMap that inherits old declared effects when a new set is equipped, preventing
     * incompatibility when either post-indirect or pre-direct status effects are applied.
     */

    public static final Map<UUID, Map<Holder<ArmorMaterial>, Boolean>> effectAppliedByArmorMap = new ConcurrentHashMap<>();

    private final String bonusTooltip;
    private final boolean hasTooltip;

    public KQArmorItem(Holder<ArmorMaterial> material, Type type, Properties settings, boolean hasTooltip) {
        super(material, type, settings);
        this.bonusTooltip = KQArmorMaterials.getKeyNameFromMaterial(material);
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
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltipComponents, @NotNull TooltipFlag tooltipFlag) {
        if (hasTooltip && isArmorSetConfigEnabled(bonusTooltip))
            if (!Objects.equals(bonusTooltip, "chainmail") && !Objects.equals(bonusTooltip, "tengu")) {
                if (KnightQuestConfig.REQUIRED_ARMOR_PIECES < 4) {
                    tooltipComponents.add(Component.translatable("tooltip.item.knightquest.set_bonus"));
                } else {
                    tooltipComponents.add(Component.translatable("tooltip.item.knightquest.full_set_bonus"));
                }

                tooltipComponents.add(Component.translatable("tooltip.item.knightquest." + bonusTooltip + "_helmet.bonus",
                        Component.literal("-" + (int) Math.floor((float) KnightQuestConfig.EVOKER_DARKNESS_CHANCE * 100) + "%").withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY),
                        Component.literal("-" + (int) Math.floor((float) KnightQuestConfig.BLAZE_FIRE_CHANCE * 100) + "%").withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY),
                        Component.literal("-" + ((int) Math.floor((float) KnightQuestConfig.DRAGONSET_DAMAGE_MULTIPLIER * 100 - 100)) + "%").withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY),
                        Component.literal(String.valueOf(KnightQuestConfig.SKULK_MAX_LIGHT_LEVEL)).withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY),
                        Component.literal("-" + (int) Math.floor((float) KnightQuestConfig.CHANCE_ENDERMANSET * 100) + "%").withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY),
                        Component.literal(String.valueOf(KnightQuestConfig.TELEPORT_RADIUS_ENDERMANSET)).withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY).withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY),
                        Component.literal("-" + (int) Math.floor((float) KnightQuestConfig.FORZESET_DEFLECT_CHANCE * 100) + "%").withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY),
                        Component.literal((100 - KnightQuestConfig.CREEPER_EXPLOSION_DAMAGE_MULTIPLIER * 100) + "%").withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY),
                        Component.literal("-" + (int) Math.floor((float) KnightQuestConfig.SILVERSET_BURN_CHANCE * 100) + "%").withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY),
                        Component.literal((int) Math.floor((float) KnightQuestConfig.HOLLOWSET_HEALING_MULTIPLIER * 100) + "%").withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY),
                        Component.literal("-" + (int) Math.floor((float) KnightQuestConfig.WITHERSET_WITHER_CHANCE * 100) + "%").withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY),
                        Component.literal(String.valueOf(Math.floor((float) KnightQuestConfig.ZOMBIESET_HEALING_AMOUNT))).withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY),
                        Component.literal(String.valueOf(KnightQuestConfig.ZOMBIESET_HEALING_TICKS / 20)).withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY),
                        Component.literal(String.valueOf(KnightQuestConfig.SILVERFISH_EFFECT_MAX_HEIGHT)).withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY)
                ));
            } else if (Objects.equals(bonusTooltip, "tengu")) {
                tooltipComponents.add(Component.translatable("tooltip.item.knightquest.full_helmet_bonus"));
                tooltipComponents.add(Component.translatable("tooltip.item.knightquest." + bonusTooltip + "_helmet.bonus"));
            }

        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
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
                if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.STRAWHATSET) && player.isUnderWater()) {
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

        boolean pushPlayers = KnightQuestConfig.ENABLE_BAMBOOSET_PUSH_PLAYERS;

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

        player.setAbsorptionAmount(Math.max(player.getAbsorptionAmount(), 8f));
    }

}