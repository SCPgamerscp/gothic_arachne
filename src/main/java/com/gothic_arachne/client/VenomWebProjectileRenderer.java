package com.gothic_arachne.client;

import com.gothic_arachne.GothicArachneMod;
import com.gothic_arachne.entity.VenomWebProjectile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Full-bright Touhou-style glowing danmaku orb renderer.
 * Draws a vivid outer colored aura + luminous white inner core billboard.
 */
public class VenomWebProjectileRenderer extends EntityRenderer<VenomWebProjectile> {
    private static final ResourceLocation ORB_TEXTURE =
            new ResourceLocation(GothicArachneMod.MOD_ID, "textures/entity/danmaku_orb.png");

    public VenomWebProjectileRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public void render(VenomWebProjectile entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        int style = entity.getStyle();
        float baseScale = entity.getBulletScale();
        float pulse = 1.0F + 0.12F * (float) Math.sin((entity.tickCount + partialTick) * 0.45F);

        int outR, outG, outB;
        int coreR, coreG, coreB;
        if (style == VenomWebProjectile.STYLE_WEB_ORB) {
            // Crisp white spider-web orb with icy lavender glow
            outR = 225; outG = 220; outB = 255;
            coreR = 255; coreG = 255; coreB = 255;
        } else if (style == VenomWebProjectile.STYLE_HOMING_ORB) {
            // Glowing crimson-magenta homing bullet
            outR = 255; outG = 45; outB = 145;
            coreR = 255; coreG = 225; coreB = 245;
        } else {
            // Glowing violet venom orb
            outR = 185; outG = 55; outB = 255;
            coreR = 248; coreG = 225; coreB = 255;
        }

        poseStack.pushPose();
        poseStack.translate(0.0D, 0.2D, 0.0D);
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));

        VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucentEmissive(ORB_TEXTURE));

        // 1. Outer luminous aura
        float outerSize = 0.58F * baseScale * pulse;
        drawQuad(poseStack, vc, outerSize, 0.0F, outR, outG, outB, 225);

        // 2. Inner high-brightness Touhou core
        float innerSize = 0.32F * baseScale;
        drawQuad(poseStack, vc, innerSize, 0.01F, coreR, coreG, coreB, 255);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    private static void drawQuad(PoseStack poseStack, VertexConsumer vc, float half, float zOff,
                                 int r, int g, int b, int a) {
        PoseStack.Pose pose = poseStack.last();
        Matrix4f mat = pose.pose();
        Matrix3f norm = pose.normal();
        int light = LightTexture.FULL_BRIGHT;
        int overlay = OverlayTexture.NO_OVERLAY;

        vc.vertex(mat, -half, -half, zOff).color(r, g, b, a).uv(0.0F, 1.0F).overlayCoords(overlay).uv2(light).normal(norm, 0, 1, 0).endVertex();
        vc.vertex(mat,  half, -half, zOff).color(r, g, b, a).uv(1.0F, 1.0F).overlayCoords(overlay).uv2(light).normal(norm, 0, 1, 0).endVertex();
        vc.vertex(mat,  half,  half, zOff).color(r, g, b, a).uv(1.0F, 0.0F).overlayCoords(overlay).uv2(light).normal(norm, 0, 1, 0).endVertex();
        vc.vertex(mat, -half,  half, zOff).color(r, g, b, a).uv(0.0F, 0.0F).overlayCoords(overlay).uv2(light).normal(norm, 0, 1, 0).endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(VenomWebProjectile entity) {
        return ORB_TEXTURE;
    }
}
