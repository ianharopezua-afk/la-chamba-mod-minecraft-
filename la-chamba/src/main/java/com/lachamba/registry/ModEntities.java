package com.lachamba.registry;

import com.lachamba.LaChamba;
import com.lachamba.entity.JobApplicationEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {
    public static final ResourceKey<EntityType<?>> JOB_APPLICATION_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, LaChamba.id("job_application"));

    public static final EntityType<JobApplicationEntity> JOB_APPLICATION = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            JOB_APPLICATION_KEY,
            EntityType.Builder.<JobApplicationEntity>of(JobApplicationEntity::new, MobCategory.MONSTER)
                    .sized(1.0F, 2.0F)
                    .clientTrackingRange(10)
                    .build(JOB_APPLICATION_KEY));

    public static void initialize() {
        FabricDefaultAttributeRegistry.register(JOB_APPLICATION, JobApplicationEntity.createJobApplicationAttributes());
    }
}
