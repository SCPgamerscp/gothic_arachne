package com.gothic_arachne.entity;

import com.gothic_arachne.registry.ModEffects;
import com.gothic_arachne.registry.ModEntities;
import com.gothic_arachne.registry.ModItems;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;

/**
 * 回復阻害の矢 (Anti-Heal Arrow Entity):
 * On hit, inflicts for 3 minutes (3600 ticks):
 * - Heal Block (80% healing reduction)
 * - Poison V (amp 4)
 * - Wither V (amp 4)
 * - Slowness V (amp 4)
 */
public class AntiHealArrowEntity extends AbstractArrow {
    private static final int EFFECT_DURATION = 3600; // 3 minutes = 180s
    private static final DustParticleOptions CRIMSON_DUST = new DustParticleOptions(new Vector3f(0.85F, 0.08F, 0.25F), 1.1F);
    private static final DustParticleOptions DARK_PURPLE_DUST = new DustParticleOptions(new Vector3f(0.45F, 0.08F, 0.65F), 1.1F);

    public AntiHealArrowEntity(EntityType<? extends AntiHealArrowEntity> type, Level level) {
        super(type, level);
    }

    public AntiHealArrowEntity(Level level, LivingEntity shooter) {
        super(ModEntities.ANTI_HEAL_ARROW.get(), shooter, level);
    }

    public AntiHealArrowEntity(Level level, double x, double y, double z) {
        super(ModEntities.ANTI_HEAL_ARROW.get(), x, y, z, level);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide() && !this.inGround) {
            this.level().addParticle(CRIMSON_DUST, this.getX(), this.getY(), this.getZ(), 0, 0, 0);
            if (this.tickCount % 2 == 0) {
                this.level().addParticle(DARK_PURPLE_DUST, this.getX(), this.getY(), this.getZ(), 0, 0, 0);
            }
        }
    }

    @Override
    protected void doPostHurtEffects(LivingEntity target) {
        super.doPostHurtEffects(target);
        target.addEffect(new MobEffectInstance(ModEffects.HEAL_BLOCK.get(), EFFECT_DURATION, 0));
        target.addEffect(new MobEffectInstance(MobEffects.POISON, EFFECT_DURATION, 4));            // Poison V
        target.addEffect(new MobEffectInstance(MobEffects.WITHER, EFFECT_DURATION, 4));            // Wither V
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, EFFECT_DURATION, 4)); // Slowness V

        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(CRIMSON_DUST, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(), 18, 0.5, 0.5, 0.5, 0.05);
            sl.sendParticles(ParticleTypes.SMOKE, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(), 12, 0.4, 0.4, 0.4, 0.03);
        }
    }

    @Override
    protected ItemStack getPickupItem() {
        return new ItemStack(ModItems.ANTI_HEAL_ARROW.get());
    }
}
