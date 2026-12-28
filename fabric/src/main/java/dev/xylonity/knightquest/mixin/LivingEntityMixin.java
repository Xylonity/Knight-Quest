package dev.xylonity.knightquest.mixin;

import dev.xylonity.knightquest.common.item.KQFullSetChecker;
import dev.xylonity.knightquest.common.item.weapons.CleaverWeapon;
import dev.xylonity.knightquest.common.item.weapons.UchigatanaWeapon;
import dev.xylonity.knightquest.common.material.KQArmorMaterials;
import dev.xylonity.knightquest.config.KnightQuestConfig;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @ModifyVariable(method = "actuallyHurt", at = @At(value = "HEAD"), ordinal = 0, argsOnly = true)
    private float modifyDamage(float damageOriginal, DamageSource source) {

        LivingEntity victim = (LivingEntity) (Object) this;

        // Attacker: Player
        if (source.getEntity() != null && source.getEntity() instanceof Player player) {

            if (KnightQuestConfig.DRAGONSET && KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.DRAGONSET))
                damageOriginal = damageOriginal * (float) KnightQuestConfig.DRAGONSET_DAMAGE_MULTIPLIER;

            ItemStack stack = player.getMainHandItem();

            // Uchigatana
            // The passives check the health of the entity being hit, not the one of the attacker
            if (stack.getItem() instanceof UchigatanaWeapon && KnightQuestConfig.UCHIGATANA) {

                CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
                CompoundTag dataTag = customData.copyTag();

                if (dataTag.getBoolean("ShouldDoActiveAttack")) {
                    dataTag.putBoolean("ShouldDoActiveAttack", false);
                    stack.set(DataComponents.CUSTOM_DATA, CustomData.of(dataTag));
                    victim.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 1, false, false));
                    damageOriginal = damageOriginal + damageOriginal * (float) KnightQuestConfig.EXTRA_DAMAGE_UCHIGATANA;
                }
                if (victim.getHealth() < (float) KnightQuestConfig.ENEMY_HEALTH_PASSIVE_UCHIGATANA * victim.getMaxHealth()) {
                    damageOriginal = damageOriginal + damageOriginal * (float) KnightQuestConfig.EXTRA_DAMAGE_PASSIVE_UCHIGATANA;
                }

            }

            // Cleaver
            if (stack.getItem() instanceof CleaverWeapon && KnightQuestConfig.CLEAVER) {
                if (victim.getHealth() > (float) KnightQuestConfig.ENEMY_HEALTH_PASSIVE_CLEAVER * victim.getMaxHealth()) {
                    damageOriginal = damageOriginal + damageOriginal * (float) KnightQuestConfig.EXTRA_DAMAGE_PASSIVE_CLEAVER;
                }
            }

        }

        return damageOriginal;
    }

}