package com.example.titanarms;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import org.joml.Vector3f;

import java.util.HashSet;
import java.util.Set;

public class ThrownScythe extends Entity {
    private static final int FLIGHT = 40;
    private Player owner;
    private Vec3 start, forward, side;
    private boolean hitWall;
    private final Set<Integer> damaged = new HashSet<>();

    public ThrownScythe(EntityType<? extends ThrownScythe> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public ThrownScythe(Level level, Player player) {
        this(TitanArms.THROWN.get(), level);
        owner = player;
        start = player.getEyePosition().add(0, -0.3, 0);
        forward = player.getLookAngle();
        double yaw = Math.toRadians(player.getYRot());
        side = new Vec3(-Math.cos(yaw), 0, -Math.sin(yaw));
        setPos(start);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel server)) return;
        if (owner == null || !owner.isAlive() || owner.level() != level()) {
            if (owner != null) owner.getCooldowns().removeCooldown(TitanArms.SCYTHE.get());
            discard();
            return;
        }

        Vec3 home = owner.getEyePosition().add(0, -0.3, 0);
        Vec3 next;
        if (hitWall) {
            Vec3 diff = home.subtract(position());
            next = diff.length() < 1.5 ? home : position().add(diff.normalize().scale(1.5));
        } else {
            double t = (double) tickCount / FLIGHT;
            next = start.lerp(home, t)
                    .add(forward.scale(15 * Math.sin(Math.PI * t)))
                    .add(side.scale(4 * Math.sin(2 * Math.PI * t)));
            HitResult hit = level().clip(new ClipContext(position(), next,
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            if (hit.getType() != HitResult.Type.MISS && tickCount < FLIGHT / 2) {
                hitWall = true;
                damaged.clear();
                next = position();
            }
        }
        if (tickCount == FLIGHT / 2) damaged.clear();
        setPos(next);

        for (LivingEntity target : server.getEntitiesOfClass(LivingEntity.class,
                getBoundingBox().inflate(0.8), e -> e != owner)) {
            if (damaged.add(target.getId())) {
                target.hurt(owner.damageSources().playerAttack(owner), 9);
            }
        }

        server.sendParticles(new DustParticleOptions(new Vector3f(0.55f, 0f, 0.05f), 1.6f),
                getX(), getY(), getZ(), 8, 0.4, 0.1, 0.4, 0);
        server.sendParticles(ParticleTypes.SOUL, getX(), getY(), getZ(), 1, 0.2, 0.1, 0.2, 0.01);
        if (tickCount % 5 == 0) {
            server.playSound(null, blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP,
                    SoundSource.PLAYERS, 0.7f, 1.6f);
        }

        boolean returning = hitWall || tickCount > FLIGHT / 2;
        if (tickCount >= FLIGHT * 2 || (returning && position().distanceTo(home) < 1.2)) {
            server.playSound(null, owner.blockPosition(), SoundEvents.TRIDENT_RETURN,
                    SoundSource.PLAYERS, 1f, 1.2f);
            owner.getCooldowns().removeCooldown(TitanArms.SCYTHE.get());
            discard();
        }
    }

    @Override protected void defineSynchedData() {}
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
    @Override public boolean shouldBeSaved() { return false; }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}
