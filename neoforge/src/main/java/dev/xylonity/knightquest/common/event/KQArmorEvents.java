package dev.xylonity.knightquest.common.event;

import dev.xylonity.knightquest.KnightQuest;
import dev.xylonity.knightquest.common.item.KQArmorItem;
import dev.xylonity.knightquest.common.item.weapons.*;
import dev.xylonity.knightquest.common.material.KQArmorMaterials;
import dev.xylonity.knightquest.config.KnightQuestConfig;
import dev.xylonity.knightquest.registry.KnightQuestItems;
import dev.xylonity.knightquest.registry.KnightQuestWeapons;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static dev.xylonity.knightquest.common.item.KQArmorItem.effectAppliedByArmorMap;
import static dev.xylonity.knightquest.common.item.KQFullSetChecker.hasFullSetOn;

public class KQArmorEvents {

    /**
     * Manages individual jump states for each player on the server, ensuring that there will
     * not be infinite jumps when there are more than two players present.
     */

    private static final Map<UUID, Boolean> doubleJumpStates = new ConcurrentHashMap<>();

    private static final MobEffectInstance HUSK_ARMOR = new MobEffectInstance (MobEffects.DAMAGE_RESISTANCE, -1, 1, false, false, true);
    private static final MobEffectInstance BAMBOO_BLUE = new MobEffectInstance (MobEffects.MOVEMENT_SPEED, -1, 1, false, false, true);
    private static final MobEffectInstance SILVERFISH_ARMOR = new MobEffectInstance (MobEffects.DIG_SPEED, -1, 0, false, false, true);

    private static boolean isTeleportPositionValid(Level level, BlockPos pos) {
        return !level.getBlockState(pos.below()).isAir() && level.getBlockState(pos).isAir() && level.getBlockState(pos.above()).isAir();
    }

    @EventBusSubscriber(modid = KnightQuest.MOD_ID)
    public static class ArmorStatusManagerEvents {

        @SubscribeEvent
        public static void onLivingHurt(LivingIncomingDamageEvent event) {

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

                    CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
                    CompoundTag dataTag = customData.copyTag();

                    if (dataTag.getBoolean("ShouldDoActiveAttack")) {
                        dataTag.putBoolean("ShouldDoActiveAttack", false);
                        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(dataTag));

                        event.setAmount(event.getAmount() + event.getAmount() * (float) KnightQuestConfig.EXTRA_DAMAGE_UCHIGATANA);
                        event.getEntity().addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 1, false, false));
                    }
                    if (event.getEntity().getHealth() < (float) KnightQuestConfig.ENEMY_HEALTH_PASSIVE_UCHIGATANA * event.getEntity().getMaxHealth()) {
                        event.setAmount(event.getAmount() + event.getAmount() * (float) KnightQuestConfig.EXTRA_DAMAGE_PASSIVE_UCHIGATANA);
                    }
                }

                // Cleaver
                if (stack.getItem() instanceof CleaverWeapon && KnightQuestConfig.CLEAVER) {
                    if (event.getEntity().getHealth() > (float) KnightQuestConfig.ENEMY_HEALTH_PASSIVE_CLEAVER * event.getEntity().getMaxHealth()) {
                        event.setAmount(event.getAmount() + event.getAmount() * (float) KnightQuestConfig.EXTRA_DAMAGE_PASSIVE_CLEAVER);
                    }
                }
            }

            // Khopesh
            if (event.getEntity() instanceof Player player) {
                ItemStack stack = player.getMainHandItem();
                Entity attacker = event.getSource().getEntity();
                // Thorns damage is never reflected back, so two players reflecting each other can't loop
                if (stack.getItem() instanceof KhopeshWeapon && attacker != null && attacker != player && !event.getSource().is(DamageTypes.THORNS) && KnightQuestConfig.KHOPESH) {

                    CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
                    CompoundTag dataTag = customData.copyTag();

                    if (player.level().getGameTime() - dataTag.getLong("KhopeshActive") < (float) KnightQuestConfig.REFLECTION_TIME_KHOPESH) {
                        attacker.hurt(player.damageSources().thorns(player), event.getAmount() * 0.5F);
                    }
                }
            }

            // Khopesh
            if (event.getSource().getEntity() instanceof LivingEntity livingEntity) {
                if (livingEntity.getMainHandItem().getItem() == KnightQuestWeapons.KHOPESH.get() && KnightQuestConfig.KHOPESH && livingEntity.getRandom().nextFloat() <= (float) KnightQuestConfig.CHANCE_BURN_KHOPESH) {
                    event.getEntity().setRemainingFireTicks((livingEntity.getRandom().nextInt(7) + 1) * 20);
                }
            }

            // Victim: Player (Source ~-> Attacker)

            if (event.getEntity() instanceof Player player) {

                if (KnightQuestConfig.DEEPSLATESET)
                    if (event.getSource().is(DamageTypes.FALL) && hasFullSetOn(player, KQArmorMaterials.DEEPSLATESET)) {
                        float originalDamage = event.getAmount();
                        float reducedDamage = originalDamage * (float) KnightQuestConfig.DEEPSLATE_FALL_DAMAGE_MULTIPLIER;
                        event.setAmount(reducedDamage);
                    }

                if (KnightQuestConfig.EVOKERSET)
                    if (hasFullSetOn(player, KQArmorMaterials.EVOKERSET)) {
                        Random random = new Random();
                        if (event.getSource().getEntity() != null && event.getSource().getEntity() instanceof LivingEntity entity && random.nextFloat() < (float) KnightQuestConfig.EVOKER_DARKNESS_CHANCE)
                            entity.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 120, 0, false, false, true));
                    }

                if (KnightQuestConfig.SQUIRESET)
                    if (hasFullSetOn(player, KQArmorMaterials.SQUIRESET)) {
                        event.setAmount(event.getAmount() * (float) KnightQuestConfig.SQUIRE_DAMAGE_RECEIVED_MULTIPLIER);
                    }

                if (KnightQuestConfig.BLAZESET)
                    if (hasFullSetOn(player, KQArmorMaterials.BLAZESET)) {
                        Random random = new Random();
                        if (event.getSource().getEntity() != null && random.nextFloat() < (float) KnightQuestConfig.BLAZE_FIRE_CHANCE)
                            event.getSource().getEntity().setRemainingFireTicks(Mth.nextInt(player.getRandom(), KnightQuestConfig.BLAZE_FIRE_DURATION_MIN, KnightQuestConfig.BLAZE_FIRE_DURATION_MAX) * 20);
                    }

                if (KnightQuestConfig.DRAGONSET)
                    if (hasFullSetOn(player, KQArmorMaterials.DRAGONSET))
                        if (event.getSource().is(DamageTypes.DRAGON_BREATH))
                            event.setAmount(0);

                if (KnightQuestConfig.BAMBOOSET_GREEN)
                    if (hasFullSetOn(player, KQArmorMaterials.BAMBOOSET_GREEN))
                        if (player.hasEffect(MobEffects.POISON)) {
                            player.removeEffect(MobEffects.POISON);
                            event.setCanceled(true);
                        }

                if (KnightQuestConfig.SHINOBI)
                    if (hasFullSetOn(player, KQArmorMaterials.SHINOBI) && event.getSource().getEntity() != null) {
                        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 1, false, false, true));
                    }

                KQArmorItem.applyHornSetBonus(player, event.getSource());

                if (player instanceof ServerPlayer serverPlayer)
                    KQArmorItem.applyBambooSetBonus(serverPlayer, event.getSource(), event.getAmount());

                if (KnightQuestConfig.ENDERMANSET)
                    if (hasFullSetOn(player, KQArmorMaterials.ENDERMANSET) && event.getSource().getEntity() != null) {

                        Random random = new Random();
                        if (random.nextFloat() < 0.3) {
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
                    if (hasFullSetOn(player, KQArmorMaterials.VETERANSET) && player.getHealth() < player.getMaxHealth() * 0.5) {
                        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 0, false, false, true));
                        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 1, false, false, true));
                    }

                if (KnightQuestConfig.FORZESET)
                    if (hasFullSetOn(player, KQArmorMaterials.FORZESET)) {
                        Random random = new Random();
                        if (event.getSource().getEntity() != null && random.nextFloat() < (float) KnightQuestConfig.FORZESET_DEFLECT_CHANCE)
                            event.getSource().getEntity().hurt(event.getSource(), event.getAmount() * (float) KnightQuestConfig.FORZESET_DEFLECT_DAMAGE);
                    }

                if (KnightQuestConfig.CREEPERSET)
                    if (hasFullSetOn(player, KQArmorMaterials.CREEPERSET)) {
                        if (event.getSource().getEntity() != null && (event.getSource().is(DamageTypes.EXPLOSION) || event.getSource().is(DamageTypes.PLAYER_EXPLOSION)))
                            event.setAmount(event.getAmount() * (float) KnightQuestConfig.CREEPER_EXPLOSION_DAMAGE_MULTIPLIER);
                    }

                if (KnightQuestConfig.POLAR)
                    if (hasFullSetOn(player, KQArmorMaterials.POLAR)) {
                        if (event.getSource().getEntity() != null && (event.getSource().is(DamageTypes.FREEZE)))
                            event.setAmount(0);
                    }

            }

            // Attacker: Player

            if (event.getSource().getEntity() instanceof Player player) {

                if (KnightQuestConfig.SILVERSET)
                    if (hasFullSetOn(player, KQArmorMaterials.SILVERSET) && player.level().isNight()) {
                        Random random = new Random();
                        if (random.nextFloat() < (float) KnightQuestConfig.SILVERSET_BURN_CHANCE) {
                            event.getEntity().setRemainingFireTicks(random.nextInt(2, 8) * 20);
                        }
                    }

                if (KnightQuestConfig.HOLLOWSET)
                    if (hasFullSetOn(player, KQArmorMaterials.HOLLOWSET))
                        player.heal(Math.min((event.getAmount() * (float) KnightQuestConfig.HOLLOWSET_HEALING_MULTIPLIER), event.getEntity().getHealth()));

                if (KnightQuestConfig.DRAGONSET)
                    if (hasFullSetOn(player, KQArmorMaterials.DRAGONSET))
                        event.setAmount(event.getAmount() * (float) KnightQuestConfig.DRAGONSET_DAMAGE_MULTIPLIER);

                if (KnightQuestConfig.WITHERSET)
                    if (event.getSource().is(DamageTypes.ARROW) && hasFullSetOn(player, KQArmorMaterials.WITHERSET)) {
                        Random random = new Random();
                        if (event.getSource().getEntity() != null && random.nextFloat() < (float) KnightQuestConfig.WITHERSET_WITHER_CHANCE)
                            event.getEntity().addEffect(new MobEffectInstance(MobEffects.WITHER, 120, 0, false, false, false));
                    }
            }
        }

        @SubscribeEvent
        public static void onLivingUpdate(LivingEntityUseItemEvent.Finish event) {
            if (event.getEntity() instanceof Player player)
                KQArmorItem.applyAppleSetBonus(player, event.getItem());
        }

        @SubscribeEvent
        public static void onLivingDead(LivingDeathEvent event) {
            if (event.getSource().getEntity() != null && event.getSource().getEntity() instanceof Player player) {

                if (KnightQuestConfig.CONQUISTADORSET)
                    if (hasFullSetOn(player, KQArmorMaterials.CONQUISTADORSET)) {
                        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 1, false, true, true));
                    }

                if (KnightQuestConfig.WITCH)
                    if (hasFullSetOn(player, KQArmorMaterials.WITCH)) {
                        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 0, false, true, true));
                    }

            }
        }

        @SubscribeEvent
        public static void onArrowHit(EntityJoinLevelEvent event) {
            if (event.getEntity() instanceof AbstractArrow arrow) {
                if (KnightQuestConfig.SKELETONSET)
                    if (arrow.getOwner() instanceof Player player && hasFullSetOn(player, KQArmorMaterials.SKELETONSET)) {
                        arrow.setPierceLevel((byte) 5);
                    }
            }
        }

        @SubscribeEvent
        public static void onLivingTick(EntityTickEvent.Post event) {
            if (event.getEntity() instanceof Player player) {
                ItemStack helmet = player.getInventory().getArmor(3);
                ItemStack stack = player.getMainHandItem();

                CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
                CompoundTag dataTag = customData.copyTag();

                if (stack.getItem() instanceof PaladinWeapon && KnightQuestConfig.PALADIN) {
                    if (player.tickCount % KnightQuestConfig.REGEN_TICKS_PALADIN == 0 && player.getHealth() < player.getMaxHealth() * (float) KnightQuestConfig.REGEN_MAX_PALADIN && dataTag.getBoolean("Activated"))
                        player.heal((float) KnightQuestConfig.REGEN_HP_PALADIN);
                }

                if ((KnightQuestConfig.TENGU_HELMET && helmet.getItem().equals(KnightQuestItems.TENGU_HELMET.get()))
                        || (KnightQuestConfig.NAIL && stack.getItem() instanceof NailWeapon && dataTag.getBoolean("Activated"))) {
                    boolean canDoubleJump = doubleJumpStates.getOrDefault(player.getUUID(), true);

                    if (!player.onGround() && player.getDeltaMovement().y < 0 && canDoubleJump)
                        if (FMLEnvironment.dist == Dist.CLIENT) handleClientSideDoubleJump(player);

                    if (player.onGround())
                        doubleJumpStates.put(player.getUUID(), true);
                }

                if (KnightQuestConfig.HUSKSET)
                    if (hasFullSetOn(player, KQArmorMaterials.HUSKSET) && (player.level().getBiome(new BlockPos((int) player.getX(), (int) player.getY(), (int) player.getZ())).is(Biomes.DESERT)
                            || player.level().getBiome(new BlockPos((int) player.getX(), (int) player.getY(), (int) player.getZ())).is(Biomes.BADLANDS)
                            || player.level().getBiome(new BlockPos((int) player.getX(), (int) player.getY(), (int) player.getZ())).is(Biomes.BEACH))) {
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

                if (KnightQuestConfig.BAMBOOSET_GREEN)
                    if (hasFullSetOn(player, KQArmorMaterials.BAMBOOSET_GREEN))
                        if (player.hasEffect(MobEffects.POISON)) {
                            player.removeEffect(MobEffects.POISON);
                        }

                if (KnightQuestConfig.BAMBOOSET_BLUE)
                    if (hasFullSetOn(player, KQArmorMaterials.BAMBOOSET_BLUE) && (player.level().getBiome(new BlockPos((int) player.getX(), (int) player.getY(), (int) player.getZ())).is(Biomes.JUNGLE)
                            || player.level().getBiome(new BlockPos((int) player.getX(), (int) player.getY(), (int) player.getZ())).is(Biomes.BAMBOO_JUNGLE)
                            || player.level().getBiome(new BlockPos((int) player.getX(), (int) player.getY(), (int) player.getZ())).is(Biomes.SPARSE_JUNGLE))) {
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
                    if (hasFullSetOn(player, KQArmorMaterials.WARLORDSET)) {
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
                        if (hasFullSetOn(player, KQArmorMaterials.ZOMBIESET) && player.level().isNight()) {
                            if (player.tickCount % KnightQuestConfig.ZOMBIESET_HEALING_TICKS == 0) {
                                player.heal((float) KnightQuestConfig.ZOMBIESET_HEALING_AMOUNT);
                            }
                        }
                    }

                if (KnightQuestConfig.POLAR)
                    if (hasFullSetOn(player, KQArmorMaterials.POLAR) && player.getTicksFrozen() > 0)
                        player.setTicksFrozen(0);

                if (KnightQuestConfig.SILVERFISHSET)
                    if (hasFullSetOn(player, KQArmorMaterials.SILVERFISHSET) && player.getY() < KnightQuestConfig.SILVERFISH_EFFECT_MAX_HEIGHT) {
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
