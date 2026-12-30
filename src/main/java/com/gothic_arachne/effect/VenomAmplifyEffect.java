package com.gothic_arachne.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * 猛毒侵蝕 (Venom Erosion): Multiplies incoming Poison damage by 15x via ModEvents.
 */
public class VenomAmplifyEffect extends MobEffect {
    public VenomAmplifyEffect() {
        super(MobEffectCategory.HARMFUL, 0x8A18C4);
    }
}
