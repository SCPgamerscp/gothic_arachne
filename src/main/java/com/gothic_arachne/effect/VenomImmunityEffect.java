package com.gothic_arachne.effect;

import com.gothic_arachne.registry.ModEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/**
 * 毒無効 (Venom Immunity): Completely blocks and clears Poison and Venom Amplify for 10 minutes.
 */
public class VenomImmunityEffect extends MobEffect {
    public VenomImmunityEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x3CE8A8);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        if (!entity.level().isClientSide()) {
            if (entity.hasEffect(MobEffects.POISON)) {
                entity.removeEffect(MobEffects.POISON);
            }
            if (entity.hasEffect(ModEffects.VENOM_AMPLIFY.get())) {
                entity.removeEffect(ModEffects.VENOM_AMPLIFY.get());
            }
        }
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }
}
