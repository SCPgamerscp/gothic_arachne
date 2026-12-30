package com.gothic_arachne.client;

import com.gothic_arachne.entity.GothicWraithEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class GothicWraithRenderer extends GeoEntityRenderer<GothicWraithEntity> {
    public GothicWraithRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new GothicWraithModel());
        this.shadowRadius = 0.5F;
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }
}
