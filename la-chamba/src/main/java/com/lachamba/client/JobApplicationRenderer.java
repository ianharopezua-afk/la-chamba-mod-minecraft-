package com.lachamba.client;

import com.lachamba.LaChamba;
import com.lachamba.entity.JobApplicationEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class JobApplicationRenderer extends EntityRenderer<JobApplicationEntity, EntityRenderState> {

    private static final Identifier TEXTURE = LaChamba.id("textures/entity/job_application.png");

    // Tamano visible en bloques (relacion 3:4 -> PNG 3:4)
    private static final float WIDTH = 1.5F;
    private static final float HEIGHT = 2.0F;

    // Si se ve oscuro, usa LightCoordsUtil.FULL_BRIGHT
    private static final int FULL_BRIGHT = 0xF000F0;

    public JobApplicationRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }

    @Override
    public void submit(EntityRenderState state, PoseStack poseStack,
                       SubmitNodeCollector collector, CameraRenderState cameraState) {
        double dx = cameraState.pos.x - state.x;
        double dz = cameraState.pos.z - state.z;
        double len = Math.sqrt(dx * dx + dz * dz);
        float fx = len < 1.0E-4 ? 0.0F : (float) (dx / len);
        float fz = len < 1.0E-4 ? 1.0F : (float) (dz / len);

        float rx = fz * (WIDTH / 2.0F);
        float rz = -fx * (WIDTH / 2.0F);

        RenderType renderType = RenderTypes.entityCutout(TEXTURE);
        collector.submitCustomGeometry(poseStack, renderType, (pose, buffer) -> {
            buffer.addVertex(pose, -rx, 0.0F, -rz).setColor(-1).setUv(0.0F, 1.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
            buffer.addVertex(pose, rx, 0.0F, rz).setColor(-1).setUv(1.0F, 1.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
            buffer.addVertex(pose, rx, HEIGHT, rz).setColor(-1).setUv(1.0F, 0.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
            buffer.addVertex(pose, -rx, HEIGHT, -rz).setColor(-1).setUv(0.0F, 0.0F)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(pose, 0.0F, 1.0F, 0.0F);
        });

        super.submit(state, poseStack, collector, cameraState);
    }
}
