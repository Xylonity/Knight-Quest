package dev.xylonity.knightquest.mixin;

import dev.xylonity.knightquest.common.item.KQFullSetChecker;
import dev.xylonity.knightquest.common.item.weapons.CleaverWeapon;
import dev.xylonity.knightquest.common.item.weapons.KhopeshWeapon;
import dev.xylonity.knightquest.common.item.weapons.UchigatanaWeapon;
import dev.xylonity.knightquest.common.material.KQArmorMaterials;
import dev.xylonity.knightquest.config.KnightQuestConfig;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Player.class)
@SuppressWarnings("UnreachableCode")
public abstract class PlayerEntityMixin {

    @ModifyVariable(method = "actuallyHurt", at = @At(value = "HEAD"), ordinal = 0, argsOnly = true)
    private float modifyDamage(float damageOriginal, DamageSource source) {

        // Victim: Player
        if ((Object) this instanceof Player player) {

            // BLAZESET
            if (KnightQuestConfig.BLAZESET)
                if (KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.BLAZESET)) {
                    RandomSource random = player.level().getRandom();
                    if (source.getEntity() != null && random.nextFloat() < KnightQuestConfig.BLAZE_FIRE_CHANCE)
                        source.getEntity().setSecondsOnFire(Mth.nextInt(random, KnightQuestConfig.BLAZE_FIRE_DURATION_MIN, KnightQuestConfig.BLAZE_FIRE_DURATION_MAX));
                }

            // Khopesh
            // Thorns damage is never reflected back, so two players reflecting each other can't loop
            ItemStack stack = player.getMainHandItem();
            Entity attacker = source.getEntity();
            if (stack.getItem() instanceof KhopeshWeapon && attacker != null && attacker != player && !source.is(DamageTypes.THORNS) && KnightQuestConfig.KHOPESH) {
                if (player.level().getGameTime() - stack.getOrCreateTag().getLong("KhopeshActive") < KnightQuestConfig.REFLECTION_TIME_KHOPESH) {
                    attacker.hurt(player.damageSources().thorns(player), damageOriginal * 0.5F);
                }
            }

            if (KnightQuestConfig.DEEPSLATESET && KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.DEEPSLATESET) && source.is(DamageTypes.FALL))
                return (float) (damageOriginal * KnightQuestConfig.DEEPSLATE_FALL_DAMAGE_MULTIPLIER);

            if (KnightQuestConfig.CREEPERSET && KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.CREEPERSET) && (source.is(DamageTypes.EXPLOSION) || source.is(DamageTypes.PLAYER_EXPLOSION)))
                return (float) (damageOriginal * KnightQuestConfig.CREEPER_EXPLOSION_DAMAGE_MULTIPLIER);

            if (KnightQuestConfig.SQUIRESET && KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.SQUIRESET))
                return (float) (damageOriginal * KnightQuestConfig.SQUIRE_DAMAGE_RECEIVED_MULTIPLIER);

        }

        return damageOriginal;

    }

}