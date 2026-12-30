package com.gothic_arachne.client;

import com.gothic_arachne.entity.GothicKnightEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class GothicKnightRenderer extends GeoEntityRenderer<GothicKnightEntity> {
    public GothicKnightRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new GothicKnightModel());
        this.shadowRadius = 0.6F;
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }
}
