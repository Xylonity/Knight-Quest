package dev.xylonity.knightquest.common.item.weapons;

import dev.xylonity.knightquest.common.item.KQWeaponItem;
import dev.xylonity.knightquest.config.KnightQuestConfig;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;

public class PaladinWeapon extends KQWeaponItem {

    public PaladinWeapon(Tier pTier, int pAttackDamageModifier, float pAttackSpeedModifier, Properties pProperties) {
        super(pTier, pAttackDamageModifier, pAttackSpeedModifier, pProperties);
    }

    @Override
    public void interaction(Level level, Player player, InteractionHand hand) {
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, KnightQuestConfig.INV_TICKS_PALADIN, 5, false, false));
    }

    @Override
    public int getCooldownTicks() {
        return KnightQuestConfig.COOLDOWN_PALADIN;
    }

    @Override
    public String getName() {
        return "paladin";
    }

    @Override
    protected boolean isEnabled() {
        return KnightQuestConfig.PALADIN;
    }

}