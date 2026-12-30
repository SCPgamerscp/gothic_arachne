package com.gothic_arachne.event;

import com.gothic_arachne.GothicArachneMod;
import com.gothic_arachne.entity.ArachneQueenEntity;
import com.gothic_arachne.entity.GothicKnightEntity;
import com.gothic_arachne.entity.GothicWraithEntity;
import com.gothic_arachne.registry.ModEffects;
import com.gothic_arachne.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public class ModEvents {

    @Mod.EventBusSubscriber(modid = GothicArachneMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ModBusEvents {
        @SubscribeEvent
        public static void registerAttributes(EntityAttributeCreationEvent event) {
            event.put(ModEntities.ARACHNE_QUEEN.get(), ArachneQueenEntity.createAttributes().build());
            event.put(ModEntities.GOTHIC_KNIGHT.get(), GothicKnightEntity.createAttributes().build());
            event.put(ModEntities.GOTHIC_WRAITH.get(), GothicWraithEntity.createAttributes().build());
        }
    }

    @Mod.EventBusSubscriber(modid = GothicArachneMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static class ForgeBusEvents {

        @SubscribeEvent
        public static void onEffectApplicable(MobEffectEvent.Applicable event) {
            LivingEntity entity = event.getEntity();
            if (entity.hasEffect(ModEffects.VENOM_IMMUNITY.get())) {
                MobEffect incoming = event.getEffectInstance().getEffect();
                if (incoming == MobEffects.POISON || incoming == ModEffects.VENOM_AMPLIFY.get()) {
                    event.setResult(Event.Result.DENY);
                }
            }
        }

        @SubscribeEvent
        public static void onLivingHeal(LivingHealEvent event) {
            if (event.getEntity().hasEffect(ModEffects.HEAL_BLOCK.get())) {
                // 80% healing reduction (only 20% healing gets through!)
                event.setAmount(event.getAmount() * 0.2F);
            }
        }

        @SubscribeEvent
        public static void onLivingHurt(LivingHurtEvent event) {
            LivingEntity target = event.getEntity();
            if (target.hasEffect(ModEffects.VENOM_IMMUNITY.get())
                    && event.getSource().is(DamageTypes.MAGIC)
                    && target.hasEffect(MobEffects.POISON)) {
                event.setCanceled(true);
                return;
            }
            // Poison ticks deal DamageTypes.MAGIC in Minecraft 1.20.1 -> multiply by 15x under Venom Amplify!
            if (event.getSource().is(DamageTypes.MAGIC)
                    && target.hasEffect(MobEffects.POISON)
                    && target.hasEffect(ModEffects.VENOM_AMPLIFY.get())) {
                event.setAmount(event.getAmount() * 15.0F);
            }
        }

        @SubscribeEvent
        public static void onLivingTick(LivingEvent.LivingTickEvent event) {
            LivingEntity entity = event.getEntity();
            if (!entity.hasEffect(ModEffects.VENOM_IMMUNITY.get())) return;

            // 1. Complete Cobweb Immunity (allows full-speed walking, sprinting & jumping in cobwebs!)
            if (isTouchingCobweb(entity)) {
                entity.makeStuckInBlock(Blocks.AIR.defaultBlockState(), Vec3.ZERO);
            }
        }

        @SubscribeEvent
        public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
            Player player = event.player;
            if (!player.hasEffect(ModEffects.VENOM_IMMUNITY.get())) return;
            if (player.isSpectator() || player.getAbilities().flying) return;

            // Clear cobweb slowdown at both START and END of player tick so sprint & jump never get blocked!
            if (isTouchingCobweb(player)) {
                player.makeStuckInBlock(Blocks.AIR.defaultBlockState(), Vec3.ZERO);
            }

            // 2. Spider Wall-Climbing ability!
            if (event.phase == TickEvent.Phase.END && player.horizontalCollision) {
                Vec3 vel = player.getDeltaMovement();
                if (player.isShiftKeyDown()) {
                    // Shift-cling on wall without falling
                    player.setDeltaMovement(vel.x, Math.max(vel.y, 0.0D), vel.z);
                } else {
                    // Smooth spider wall-climb upward
                    player.setDeltaMovement(vel.x, Math.max(vel.y, 0.24D), vel.z);
                }
                player.resetFallDistance();
            }
        }

        private static boolean isTouchingCobweb(LivingEntity entity) {
            AABB box = entity.getBoundingBox().inflate(0.02D);
            int minX = Mth.floor(box.minX);
            int maxX = Mth.floor(box.maxX);
            int minY = Mth.floor(box.minY);
            int maxY = Mth.floor(box.maxY);
            int minZ = Mth.floor(box.minZ);
            int maxZ = Mth.floor(box.maxZ);
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
            for (int x = minX; x <= maxX; x++) {
                for (int y = minY; y <= maxY; y++) {
                    for (int z = minZ; z <= maxZ; z++) {
                        pos.set(x, y, z);
                        if (entity.level().getBlockState(pos).is(Blocks.COBWEB)) {
                            return true;
                        }
                    }
                }
            }
            return false;
        }
    }
}
