package com.gothic_arachne.item;

import com.gothic_arachne.entity.AntiHealArrowEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 回復阻害の矢 (Anti-Heal Arrow): Works with both Bows and Crossbows (via minecraft:arrows tag).
 */
public class AntiHealArrowItem extends ArrowItem {
    public AntiHealArrowItem(Properties props) {
        super(props);
    }

    @Override
    public AbstractArrow createArrow(Level level, ItemStack stack, LivingEntity shooter) {
        return new AntiHealArrowEntity(level, shooter);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.gothic_arachne.anti_heal_arrow.1").withStyle(ChatFormatting.RED));
        tooltip.add(Component.translatable("tooltip.gothic_arachne.anti_heal_arrow.2").withStyle(ChatFormatting.DARK_PURPLE));
    }
}
