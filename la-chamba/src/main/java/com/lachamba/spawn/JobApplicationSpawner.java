package com.lachamba.spawn;

import com.lachamba.entity.JobApplicationEntity;
import com.lachamba.registry.ModEntities;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public final class JobApplicationSpawner {
    private static final int CHECK_INTERVAL_TICKS = 200;
    private static final float SPAWN_CHANCE = 0.04F;   // pon 1.0F para probar
    private static final double MIN_DIST = 15.0;
    private static final double MAX_DIST = 30.0;
    private static final int MAX_LIGHT = 4;
    private static final int ATTEMPTS = 12;
    private static final double NO_DUPLICATE_RADIUS = 96.0;

    public static void initialize() {
        ServerTickEvents.END_SERVER_TICK.register(JobApplicationSpawner::onServerTick);
    }

    private static void onServerTick(MinecraftServer server) {
        if (server.getTickCount() % CHECK_INTERVAL_TICKS != 0) return;
        for (ServerLevel level : server.getAllLevels()) {
            if (level.dimension() != Level.OVERWORLD) continue;
            if (level.getDifficulty() == Difficulty.PEACEFUL) continue;
            for (ServerPlayer player : level.players()) {
                if (player.isSpectator() || !player.isAlive()) continue;
                if (level.getRandom().nextFloat() >= SPAWN_CHANCE) continue;
                trySpawnNear(level, player);
            }
        }
    }

    private static void trySpawnNear(ServerLevel level, ServerPlayer player) {
        AABB area = new AABB(player.blockPosition()).inflate(NO_DUPLICATE_RADIUS);
        if (!level.getEntitiesOfClass(JobApplicationEntity.class, area).isEmpty()) return;

        RandomSource random = level.getRandom();
        for (int i = 0; i < ATTEMPTS; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double dist = MIN_DIST + random.nextDouble() * (MAX_DIST - MIN_DIST);
            int x = (int) Math.floor(player.getX() + Math.cos(angle) * dist);
            int z = (int) Math.floor(player.getZ() + Math.sin(angle) * dist);

            for (int dy = 6; dy >= -6; dy--) {
                BlockPos feet = new BlockPos(x, player.getBlockY() + dy, z);
                if (!isValidSpot(level, feet)) continue;
                double d2 = player.distanceToSqr(feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5);
                if (d2 < MIN_DIST * MIN_DIST || d2 > MAX_DIST * MAX_DIST) continue;

                if (ModEntities.JOB_APPLICATION.spawn(level, feet, EntitySpawnReason.NATURAL) != null) {
                    return;
                }
            }
        }
    }

    private static boolean isValidSpot(ServerLevel level, BlockPos feet) {
        if (!level.hasChunkAt(feet)) return false;
        BlockPos below = feet.below();
        if (!level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) return false;
        AABB box = new AABB(feet.getX() + 0.1, feet.getY(), feet.getZ() + 0.1,
                feet.getX() + 0.9, feet.getY() + 2.0, feet.getZ() + 0.9);
        if (!level.noCollision(box) || level.containsAnyLiquid(box)) return false;
        return level.getMaxLocalRawBrightness(feet) <= MAX_LIGHT;
    }

    private JobApplicationSpawner() {}
}
