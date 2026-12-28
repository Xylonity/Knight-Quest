package dev.xylonity.knightquest.common.event;

import dev.xylonity.knightquest.common.item.KQArmorItem;
import dev.xylonity.knightquest.common.item.KQFullSetChecker;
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
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static dev.xylonity.knightquest.common.item.KQArmorItem.effectAppliedByArmorMap;

public class KQArmorEvents {

    private static final MobEffectInstance HUSK_ARMOR = new MobEffectInstance (MobEffects.DAMAGE_RESISTANCE, -1, 1, false, false, true);
    private static final MobEffectInstance BAMBOO_BLUE = new MobEffectInstance (MobEffects.MOVEMENT_SPEED, -1, 1, false, false, true);
    private static final MobEffectInstance SILVERFISH_ARMOR = new MobEffectInstance (MobEffects.DIG_SPEED, -1, 0, false, false, true);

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
                if (livingEntity.getMainHandItem().getItem() == KnightQuestWeapons.KHOPESH && KnightQuestConfig.KHOPESH && livingEntity.getRandom().nextFloat() <= (float) KnightQuestConfig.CHANCE_BURN_KHOPESH) {
                    entity.setRemainingFireTicks((livingEntity.getRandom().nextInt(7) + 1) * 20);
                }
            }

            // Victim: Player (Source ~-> Attacker)

            if (entity instanceof Player player) {

                // EVOKERSET
                if (KnightQuestConfig.EVOKERSET)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.EVOKERSET)) {
                        RandomSource random = entity.level().getRandom();
                        if (source.getEntity() instanceof LivingEntity && random.nextFloat() < (float) KnightQuestConfig.EVOKER_DARKNESS_CHANCE)
                            entity.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 120, 0, false, false, true));
                    }

                // BLAZESET
                if (KnightQuestConfig.BLAZESET)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.BLAZESET)) {
                        RandomSource random = entity.level().getRandom();
                        if (source.getEntity() != null && random.nextFloat() < (float) KnightQuestConfig.BLAZE_FIRE_CHANCE)
                            source.getEntity().igniteForSeconds(Mth.nextInt(random, KnightQuestConfig.BLAZE_FIRE_DURATION_MIN, KnightQuestConfig.BLAZE_FIRE_DURATION_MAX));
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
                KQArmorItem.applyHornSetBonus(player, source);

                // BAMBOOSET
                if (player instanceof ServerPlayer serverPlayer)
                    KQArmorItem.applyBambooSetBonus(serverPlayer, source, amount);

                // ENDERMANSET
                if (KnightQuestConfig.ENDERMANSET)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.ENDERMANSET) && source.getEntity() != null) {

                        RandomSource random = entity.level().getRandom();
                        if (random.nextFloat() < 0.3) {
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
                        if (source.getEntity() != null && random.nextFloat() < (float) KnightQuestConfig.FORZESET_DEFLECT_CHANCE) {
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
                        if (random.nextFloat() < (float) KnightQuestConfig.SILVERSET_BURN_CHANCE) {
                            entity.igniteForTicks(random.nextIntBetweenInclusive(2, 8) * 20);
                        }
                    }

                // HOLLOWSET
                if (KnightQuestConfig.HOLLOWSET)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.HOLLOWSET) && source.getEntity() instanceof LivingEntity livingEntity) {
                        isProcessingDamage.set(true);
                        try {
                            player.heal(Math.min(amount * (float) KnightQuestConfig.HOLLOWSET_HEALING_MULTIPLIER, livingEntity.getHealth()));
                        } finally {
                            isProcessingDamage.set(false);
                        }
                    }

                // WITHERSET
                if (KnightQuestConfig.WITHERSET)
                    if (source.is(DamageTypes.ARROW) && KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.WITHERSET)) {
                        RandomSource random = entity.level().getRandom();
                        if (random.nextFloat() < (float) KnightQuestConfig.WITHERSET_WITHER_CHANCE)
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
                        arrow.setBaseDamage(arrow.getBaseDamage() * 2);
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

        private static final Map<UUID, Boolean> doubleJumpStates = new ConcurrentHashMap<>();

        private static void onClientTick(Minecraft client) {
            LocalPlayer player = client.player;
            if (player == null) return;

            CustomData customData = client.player.getMainHandItem().getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
            CompoundTag dataTag = customData.copyTag();

            if (KnightQuestConfig.TENGU_HELMET && player.getInventory().getArmor(3).getItem() == KnightQuestItems.TENGU_HELMET.get()
                    || (KnightQuestConfig.NAIL && player.getMainHandItem().getItem() == KnightQuestWeapons.NAIL && dataTag.getBoolean("Activated"))) {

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

                CustomData customData = player.getMainHandItem().getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
                CompoundTag dataTag = customData.copyTag();

                if (player.getMainHandItem().getItem() instanceof PaladinWeapon && KnightQuestConfig.PALADIN) {
                    if (player.tickCount % KnightQuestConfig.REGEN_TICKS_PALADIN == 0 && player.getHealth() < player.getMaxHealth() * (float) KnightQuestConfig.REGEN_MAX_PALADIN && dataTag.getBoolean("Activated"))
                        player.heal((float) KnightQuestConfig.REGEN_HP_PALADIN);
                }

                if (KnightQuestConfig.HUSKSET)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.HUSKSET) && (player.level().getBiome(player.blockPosition()).is(Biomes.DESERT)
                            || player.level().getBiome(player.blockPosition()).is(Biomes.BADLANDS)
                            || player.level().getBiome(player.blockPosition()).is(Biomes.BEACH))) {
                        if (!Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(player.getUUID(), k -> new ConcurrentHashMap<>()).getOrDefault(KQArmorMaterials.HUSKSET, false))) {
                            player.addEffect(new MobEffectInstance(HUSK_ARMOR));
                            effectAppliedByArmorMap.get(player.getUUID()).put(KQArmorMaterials.HUSKSET, true);
                        }
                    } else {
                        if (Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(player.getUUID(), k -> new ConcurrentHashMap<>()).getOrDefault(KQArmorMaterials.HUSKSET, false))) {
                            player.removeEffect(MobEffects.DAMAGE_RESISTANCE);
                            effectAppliedByArmorMap.get(player.getUUID()).put(KQArmorMaterials.HUSKSET, false);
                        }
                    }

                if (KnightQuestConfig.BAMBOOSET_BLUE)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.BAMBOOSET_BLUE) && (player.level().getBiome(player.blockPosition()).is(Biomes.JUNGLE)
                            || player.level().getBiome(player.blockPosition()).is(Biomes.BAMBOO_JUNGLE)
                            || player.level().getBiome(player.blockPosition()).is(Biomes.SPARSE_JUNGLE))) {
                        if (!Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(player.getUUID(), k -> new ConcurrentHashMap<>()).getOrDefault(KQArmorMaterials.BAMBOOSET_BLUE, false))) {
                            player.addEffect(new MobEffectInstance(BAMBOO_BLUE));
                            effectAppliedByArmorMap.get(player.getUUID()).put(KQArmorMaterials.BAMBOOSET_BLUE, true);
                        }
                    } else {
                        if (Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(player.getUUID(), k -> new ConcurrentHashMap<>()).getOrDefault(KQArmorMaterials.BAMBOOSET_BLUE, false))) {
                            player.removeEffect(MobEffects.MOVEMENT_SPEED);
                            effectAppliedByArmorMap.get(player.getUUID()).put(KQArmorMaterials.BAMBOOSET_BLUE, false);
                        }
                    }

                if (KnightQuestConfig.WARLORDSET)
                    if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.WARLORDSET)) {
                        for (Entity entity : player.level().getEntitiesOfClass(Player.class, player.getBoundingBox().inflate((float) KnightQuestConfig.WARLORD_SET_EFFECT_RADIUS))) {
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
                        if (!Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(player.getUUID(), k -> new ConcurrentHashMap<>()).getOrDefault(KQArmorMaterials.SILVERFISHSET, false))) {
                            player.addEffect(new MobEffectInstance(SILVERFISH_ARMOR));
                            effectAppliedByArmorMap.get(player.getUUID()).put(KQArmorMaterials.SILVERFISHSET, true);
                        }
                    } else {
                        if (Boolean.TRUE.equals(effectAppliedByArmorMap.computeIfAbsent(player.getUUID(), k -> new ConcurrentHashMap<>()).getOrDefault(KQArmorMaterials.SILVERFISHSET, false))) {
                            player.removeEffect(MobEffects.DIG_SPEED);
                            effectAppliedByArmorMap.get(player.getUUID()).put(KQArmorMaterials.SILVERFISHSET, false);
                        }
                    }

            }
        }

    }

}
