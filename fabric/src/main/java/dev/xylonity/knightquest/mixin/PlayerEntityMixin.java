package dev.xylonity.knightquest.mixin;

import dev.xylonity.knightquest.common.item.KQFullSetChecker;
import dev.xylonity.knightquest.common.item.weapons.KhopeshWeapon;
import dev.xylonity.knightquest.common.material.KQArmorMaterials;
import dev.xylonity.knightquest.config.KnightQuestConfig;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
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

            // Khopesh
            // Thorns damage is never reflected back, so two players reflecting each other can't loop
            ItemStack stack = player.getMainHandItem();
            Entity attacker = source.getEntity();
            if (stack.getItem() instanceof KhopeshWeapon && attacker != null && attacker != player && !source.is(DamageTypes.THORNS) && KnightQuestConfig.KHOPESH) {

                CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
                CompoundTag dataTag = customData.copyTag();

                if (player.level().getGameTime() - dataTag.getLong("KhopeshActive") < (float) KnightQuestConfig.REFLECTION_TIME_KHOPESH) {
                    attacker.hurt(player.damageSources().thorns(player), damageOriginal * 0.5F);
                }
            }

            if (KnightQuestConfig.DEEPSLATESET && KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.DEEPSLATESET) && source.is(DamageTypes.FALL))
                return damageOriginal * (float) KnightQuestConfig.DEEPSLATE_FALL_DAMAGE_MULTIPLIER;

            if (KnightQuestConfig.CREEPERSET && KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.CREEPERSET) && (source.is(DamageTypes.EXPLOSION) || source.is(DamageTypes.PLAYER_EXPLOSION)))
                return damageOriginal * (float) KnightQuestConfig.CREEPER_EXPLOSION_DAMAGE_MULTIPLIER;

            if (KnightQuestConfig.SQUIRESET && KQFullSetChecker.hasFullSetOn(player, KQArmorMaterials.SQUIRESET))
                return damageOriginal * (float) KnightQuestConfig.SQUIRE_DAMAGE_RECEIVED_MULTIPLIER;

        }

        return damageOriginal;

    }

}