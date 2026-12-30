package com.gothic_arachne.client;

import com.gothic_arachne.entity.ArachneQueenEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class ArachneQueenRenderer extends GeoEntityRenderer<ArachneQueenEntity> {
    public ArachneQueenRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new ArachneQueenModel());
        this.shadowRadius = 1.2F;
    }
}
