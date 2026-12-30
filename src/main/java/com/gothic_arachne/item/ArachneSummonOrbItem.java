package com.gothic_arachne.item;

import com.gothic_arachne.entity.ArachneQueenEntity;
import com.gothic_arachne.registry.ModBlocks;
import com.gothic_arachne.registry.ModEntities;
import com.gothic_arachne.registry.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 蜘蛛女王の喚起玉: Summons Arachne Queen Aria either on the Arachne Altar OR via right-click anywhere.
 */
public class ArachneSummonOrbItem extends Item {
    public ArachneSummonOrbItem(Properties props) {
        super(props);
    }

    public static boolean summonBossAt(Level level, Vec3 pos, Player player, ItemStack stack) {
        if (level.isClientSide() || !(level instanceof ServerLevel serverLevel)) return false;
        ArachneQueenEntity boss = ModEntities.ARACHNE_QUEEN.get().create(serverLevel);
        if (boss == null) return false;
        boss.moveTo(pos.x, pos.y + 0.2, pos.z, player != null ? player.getYRot() + 180.0F : 0.0F, 0.0F);
        serverLevel.addFreshEntity(boss);
        serverLevel.sendParticles(ParticleTypes.WITCH, pos.x, pos.y + 1.2, pos.z, 60, 1.2, 1.2, 1.2, 0.15);
        serverLevel.playSound(null, BlockPos.containing(pos), ModSounds.GOTHIC_BGM.get(), SoundSource.HOSTILE, 1.4F, 1.0F);
        for (Player p : serverLevel.players()) {
            if (p.distanceToSqr(pos) < 48 * 48) {
                p.sendSystemMessage(Component.translatable("message.gothic_arachne.boss_summon").withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD));
            }
        }
        if (player != null && !player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return true;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos clicked = ctx.getClickedPos();
        Vec3 spawnPos = level.getBlockState(clicked).is(ModBlocks.ARACHNE_ALTAR.get())
                ? Vec3.atBottomCenterOf(clicked.above())
                : Vec3.atBottomCenterOf(clicked.relative(ctx.getClickedFace()));
        if (!level.isClientSide()) {
            summonBossAt(level, spawnPos, ctx.getPlayer(), ctx.getItemInHand());
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            Vec3 ahead = player.position().add(player.getLookAngle().scale(4.0));
            summonBossAt(level, new Vec3(ahead.x, player.getY(), ahead.z), player, stack);
            player.getCooldowns().addCooldown(this, 60);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.gothic_arachne.summon_orb").withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
