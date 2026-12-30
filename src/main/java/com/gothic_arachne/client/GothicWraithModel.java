package com.gothic_arachne.client;

import com.gothic_arachne.GothicArachneMod;
import com.gothic_arachne.entity.GothicWraithEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class GothicWraithModel extends GeoModel<GothicWraithEntity> {
    @Override
    public ResourceLocation getModelResource(GothicWraithEntity animatable) {
        return new ResourceLocation(GothicArachneMod.MOD_ID, "geo/gothic_wraith.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(GothicWraithEntity animatable) {
        return new ResourceLocation(GothicArachneMod.MOD_ID, "textures/entity/gothic_wraith.png");
    }

    @Override
    public ResourceLocation getAnimationResource(GothicWraithEntity animatable) {
        return new ResourceLocation(GothicArachneMod.MOD_ID, "animations/gothic_wraith.animation.json");
    }
}
