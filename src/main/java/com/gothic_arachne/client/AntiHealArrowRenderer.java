package com.gothic_arachne.client;

import com.gothic_arachne.GothicArachneMod;
import com.gothic_arachne.entity.AntiHealArrowEntity;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class AntiHealArrowRenderer extends ArrowRenderer<AntiHealArrowEntity> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(GothicArachneMod.MOD_ID, "textures/entity/projectiles/anti_heal_arrow.png");

    public AntiHealArrowRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public ResourceLocation getTextureLocation(AntiHealArrowEntity entity) {
        return TEXTURE;
    }
}
