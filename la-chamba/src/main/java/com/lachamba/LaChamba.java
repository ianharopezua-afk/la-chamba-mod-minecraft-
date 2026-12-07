package com.lachamba;

import com.lachamba.registry.ModEntities;
import com.lachamba.registry.ModItems;
import com.lachamba.registry.ModSounds;
import com.lachamba.spawn.JobApplicationSpawner;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

public class LaChamba implements ModInitializer {
    public static final String MOD_ID = "lachamba";

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        ModSounds.initialize();
        ModEntities.initialize();
        ModItems.initialize();
        JobApplicationSpawner.initialize();
    }
}
