package com.example.titanarms;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class GlitchBladeItem extends SwordItem {
    public GlitchBladeItem(Tier tier, int damage, float speed, Properties props) {
        super(tier, damage, speed, props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(stack);
        player.swing(hand, true);
        player.getCooldowns().addCooldown(this, 80);

        if (level instanceof ServerLevel server) {
            Vec3 look = player.getLookAngle();
            for (LivingEntity target : server.getEntitiesOfClass(LivingEntity.class,
                    player.getBoundingBox().inflate(10), e -> e != player)) {
                Vec3 to = target.getEyePosition().subtract(player.getEyePosition());
                if (to.length() > 10 || to.normalize().dot(look) < 0.7 || !player.hasLineOfSight(target)) continue;
                target.hurt(player.damageSources().playerAttack(player), 7);
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 4));
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 1));
            }

            double yaw = Math.atan2(look.z, look.x);
            DustParticleOptions purple = new DustParticleOptions(new Vector3f(0.6f, 0.1f, 1f), 1.5f);
            for (int r = 2; r <= 10; r += 2) {
                for (int i = -9; i <= 9; i++) {
                    double a = yaw + Math.toRadians(i * 5);
                    double x = player.getX() + Math.cos(a) * r;
                    double y = player.getEyeY() - 0.3 + look.y * r;
                    double z = player.getZ() + Math.sin(a) * r;
                    server.sendParticles(purple, x, y, z, 2, 0.1, 0.3, 0.1, 0);
                    if (i % 3 == 0) server.sendParticles(ParticleTypes.REVERSE_PORTAL, x, y, z, 3, 0.2, 0.2, 0.2, 0.05);
                }
            }
            server.playSound(null, player.blockPosition(), SoundEvents.ILLUSIONER_CAST_SPELL,
                    SoundSource.PLAYERS, 1f, 1.8f);
            server.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_TWINKLE,
                    SoundSource.PLAYERS, 1f, 0.6f);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
