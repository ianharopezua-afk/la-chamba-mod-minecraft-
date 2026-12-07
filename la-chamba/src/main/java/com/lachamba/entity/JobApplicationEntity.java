package com.lachamba.entity;

import com.lachamba.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class JobApplicationEntity extends Monster {

    // ===== Valores ajustables =====
    private static final double CHASE_SPEED_ATTRIBUTE = 0.32;
    private static final double STALK_SPEED_MODIFIER = 0.20;
    private static final double GAZE_HALF_ANGLE_DEG = 15.0;
    private static final int GAZE_TICKS_REQUIRED = 10;
    private static final double STALK_RANGE = 64.0;
    private static final double TOO_CLOSE = 7.0;
    private static final double STALK_KEEP_DISTANCE = 14.0;
    private static final int MAX_STALK_TICKS = 20 * 120;
    private static final int MAX_CHASE_TICKS = 20 * 60;
    private static final float ATTACK_DAMAGE = 12.0F;
    private static final int EFFECT_TICKS = 20 * 3;
    // ===============================

    private static final double GAZE_COS = Math.cos(Math.toRadians(GAZE_HALF_ANGLE_DEG));

    private enum Phase { STALK, CHASE }

    private Phase phase = Phase.STALK;
    private int phaseTicks = 0;
    private int gazeTicks = 0;
    private Player chaseTarget = null;

    public JobApplicationEntity(EntityType<? extends JobApplicationEntity> type, Level level) {
        super(type, level);
        this.setSilent(true);
    }

    public static AttributeSupplier.Builder createJobApplicationAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, CHASE_SPEED_ATTRIBUTE)
                .add(Attributes.FOLLOW_RANGE, 64.0)
                .add(Attributes.ATTACK_DAMAGE, ATTACK_DAMAGE);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        this.phaseTicks++;
        if (this.phase == Phase.STALK) {
            tickStalk(serverLevel);
        } else {
            tickChase(serverLevel);
        }
    }

    private void tickStalk(ServerLevel level) {
        Player target = findNearestPlayer(level, STALK_RANGE);
        if (target == null || this.phaseTicks > MAX_STALK_TICKS) {
            vanish(level);
            return;
        }

        if (isPlayerLookingAtMe(target)) {
            this.gazeTicks++;
            this.getNavigation().stop();
            if (this.gazeTicks >= GAZE_TICKS_REQUIRED) {
                startChase(level, target);
            }
            return;
        }
        this.gazeTicks = 0;

        double distSqr = this.distanceToSqr(target);
        if (distSqr < TOO_CLOSE * TOO_CLOSE) {
            startChase(level, target);
            return;
        }
        if (distSqr > STALK_KEEP_DISTANCE * STALK_KEEP_DISTANCE) {
            if (this.tickCount % 10 == 0) {
                this.getNavigation().moveTo(target, STALK_SPEED_MODIFIER);
            }
        } else {
            this.getNavigation().stop();
        }
    }

    private boolean isPlayerLookingAtMe(Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 toMe = this.getBoundingBox().getCenter().subtract(eye);
        double dist = toMe.length();
        if (dist < 1.0E-4) {
            return true;
        }
        Vec3 look = player.getViewVector(1.0F);
        if (look.dot(toMe.scale(1.0 / dist)) < GAZE_COS) {
            return false;
        }
        return player.hasLineOfSight(this);
    }

    private void startChase(ServerLevel level, Player target) {
        this.phase = Phase.CHASE;
        this.phaseTicks = 0;
        this.gazeTicks = 0;
        this.chaseTarget = target;
        level.playSound(null, target.getX(), target.getEyeY(), target.getZ(),
                ModSounds.ALERT, SoundSource.HOSTILE, 1.0F, 1.0F);
    }

    private void tickChase(ServerLevel level) {
        Player target = this.chaseTarget;
        if (target == null || !target.isAlive() || target.isSpectator()
                || target.level() != this.level() || this.phaseTicks > MAX_CHASE_TICKS) {
            vanish(level);
            return;
        }
        if (this.tickCount % 4 == 0 || this.getNavigation().isDone()) {
            this.getNavigation().moveTo(target, 1.0);
        }
        if (this.getBoundingBox().inflate(0.4, 0.1, 0.4).intersects(target.getBoundingBox())) {
            attack(level, target);
        }
    }

    private void attack(ServerLevel level, Player target) {
        DamageSource source = this.damageSources().mobAttack(this);
        target.hurtServer(level, source, ATTACK_DAMAGE);
        applyEffect(target, "blindness", EFFECT_TICKS, 0);
        applyEffect(target, "slowness", EFFECT_TICKS, 1);
        vanish(level);
    }

    private static void applyEffect(Player player, String effectId, int ticks, int amplifier) {
        BuiltInRegistries.MOB_EFFECT.get(Identifier.withDefaultNamespace(effectId))
                .ifPresent(holder -> player.addEffect(new MobEffectInstance(holder, ticks, amplifier)));
    }

    private void vanish(ServerLevel level) {
        double x = this.getX(), y = this.getY() + 1.0, z = this.getZ();
        level.sendParticles(ParticleTypes.POOF, x, y, z, 30, 0.4, 0.8, 0.4, 0.03);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y, z, 15, 0.4, 0.8, 0.4, 0.02);
        this.discard();
    }

    private Player findNearestPlayer(ServerLevel level, double range) {
        Player best = null;
        double bestSqr = range * range;
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator() || !p.isAlive()) continue;
            double d = p.distanceToSqr(this);
            if (d < bestSqr) {
                bestSqr = d;
                best = p;
            }
        }
        return best;
    }
}
