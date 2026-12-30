package com.gothic_arachne.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * 回復阻害 (Heal Block):
 * - Reduces all incoming healing by 80% (via LivingHealEvent in ModEvents)
 * - Reduces Attack Damage by 60% (MULTIPLY_TOTAL -0.60)
 * - Reduces Armor & Armor Toughness by 90% (MULTIPLY_TOTAL -0.90)
 */
public class HealBlockEffect extends MobEffect {
    public HealBlockEffect() {
        super(MobEffectCategory.HARMFUL, 0x9E143C);
        this.addAttributeModifier(
                Attributes.ATTACK_DAMAGE,
                "a7b4f12e-3c8d-4e91-9b6a-1f2e3d4c5b6a",
                -0.60D,
                AttributeModifier.Operation.MULTIPLY_TOTAL
        );
        this.addAttributeModifier(
                Attributes.ARMOR,
                "b8c5e23f-4d9e-4f02-ac7b-2e3f4a5b6c7d",
                -0.90D,
                AttributeModifier.Operation.MULTIPLY_TOTAL
        );
        this.addAttributeModifier(
                Attributes.ARMOR_TOUGHNESS,
                "c9d6f340-5e0f-4013-bd8c-3f4a5b6c7d8e",
                -0.90D,
                AttributeModifier.Operation.MULTIPLY_TOTAL
        );
    }
}
