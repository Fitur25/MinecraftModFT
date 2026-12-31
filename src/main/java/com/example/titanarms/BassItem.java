package com.example.titanarms;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;

public class BassItem extends SwordItem {
    public BassItem(Tier tier, int damage, float speed, Properties props) {
        super(tier, damage, speed, props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(stack);
        player.swing(hand, true);
        player.getCooldowns().addCooldown(this, 120);

        if (level instanceof ServerLevel server) {
            Vec3 start = player.getEyePosition();
            Vec3 look = player.getLookAngle();
            Vec3 end = level.clip(new ClipContext(start, start.add(look.scale(24)),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getLocation();
            Vec3 u = look.cross(new Vec3(0, 1, 0));
            u = u.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : u.normalize();
            Vec3 v = u.cross(look).normalize();

            Set<LivingEntity> hit = new HashSet<>();
            double length = start.distanceTo(end);
            for (int d = 1; d <= length; d++) {
                Vec3 p = start.add(look.scale(d));
                hit.addAll(server.getEntitiesOfClass(LivingEntity.class,
                        new AABB(p, p).inflate(1), e -> e != player));
                if (d % 3 == 0) server.sendParticles(ParticleTypes.SONIC_BOOM, p.x, p.y, p.z, 1, 0, 0, 0, 0);
                double radius = d % 4 < 2 ? 0.7 : 1.4;
                for (int i = 0; i < 16; i++) {
                    double a = Math.PI * i / 8;
                    Vec3 q = p.add(u.scale(Math.cos(a) * radius)).add(v.scale(Math.sin(a) * radius));
                    server.sendParticles(ParticleTypes.END_ROD, q.x, q.y, q.z, 1, 0, 0, 0, 0);
                }
            }
            for (LivingEntity target : hit) {
                target.hurt(player.damageSources().playerAttack(player), 12);
                target.push(look.x * 1.5, 0.4, look.z * 1.5);
                target.hurtMarked = true;
            }
            server.playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM,
                    SoundSource.PLAYERS, 2f, 0.7f);
            server.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE,
                    SoundSource.PLAYERS, 1.5f, 0.5f);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
