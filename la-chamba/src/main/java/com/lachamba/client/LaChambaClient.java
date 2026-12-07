package com.lachamba.client;

import com.lachamba.registry.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.renderer.entity.EntityRenderers;

public class LaChambaClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRenderers.register(ModEntities.JOB_APPLICATION, JobApplicationRenderer::new);
    }
}
