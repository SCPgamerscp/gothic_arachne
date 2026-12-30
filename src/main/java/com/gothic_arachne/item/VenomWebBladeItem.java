package com.gothic_arachne.item;

import com.gothic_arachne.entity.VenomWebProjectile;
import com.gothic_arachne.registry.ModEffects;
import com.gothic_arachne.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 女王の蜘蛛糸剣 (Venom Web Blade):
 * - Attack Damage: 25 (Tier base 0 + 24 + player base 1 = 25)
 * - Attack Speed: 6.0 (Player base 4.0 + 2.0 = 6.0)
 * - Applies Poison III + Venom Amplify (15x poison dmg, 10s) on hit
 * - Right-click skill: fires 3-way venomous web slash projectiles
 */
public class VenomWebBladeItem extends SwordItem {
    public VenomWebBladeItem(Properties props) {
        super(Tiers.NETHERITE, 20, 2.0F, props);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!target.level().isClientSide()) {
            target.addEffect(new MobEffectInstance(MobEffects.POISON, 300, 2)); // Poison III 15s
            target.addEffect(new MobEffectInstance(ModEffects.VENOM_AMPLIFY.get(), 200, 0)); // 15x Poison 10s
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            Vec3 look = player.getLookAngle();
            double[] angles = {-0.22, 0.0, 0.22};
            for (double yawOff : angles) {
                Vec3 dir = look.yRot((float) yawOff).normalize();
                VenomWebProjectile proj = new VenomWebProjectile(level, player, 14.0F, 2, 300, true, false);
                proj.setPos(player.getX(), player.getEyeY() - 0.15, player.getZ());
                proj.shoot(dir.x, dir.y, dir.z, 1.55F, 1.0F);
                level.addFreshEntity(proj);
            }
            level.playSound(null, player.blockPosition(), ModSounds.SLASH.get(), SoundSource.PLAYERS, 1.0F, 1.15F);
            player.getCooldowns().addCooldown(this, 35);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.gothic_arachne.venom_web_blade.1").withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.translatable("tooltip.gothic_arachne.venom_web_blade.2").withStyle(ChatFormatting.DARK_PURPLE));
    }
}
