package com.gothic_arachne.client;

import com.gothic_arachne.GothicArachneMod;
import com.gothic_arachne.registry.ModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GothicArachneMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.ARACHNE_QUEEN.get(), ArachneQueenRenderer::new);
        event.registerEntityRenderer(ModEntities.GOTHIC_KNIGHT.get(), GothicKnightRenderer::new);
        event.registerEntityRenderer(ModEntities.GOTHIC_WRAITH.get(), GothicWraithRenderer::new);
        event.registerEntityRenderer(ModEntities.VENOM_WEB_PROJECTILE.get(), VenomWebProjectileRenderer::new);
        event.registerEntityRenderer(ModEntities.ANTI_HEAL_ARROW.get(), AntiHealArrowRenderer::new);
    }
}
