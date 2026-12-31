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
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ScytheItem extends SwordItem {
    public ScytheItem(Tier tier, int damage, float speed, Properties props) {
        super(tier, damage, speed, props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(stack);

        player.swing(hand, true);
        if (player.isShiftKeyDown()) {
            dash(level, player);
            player.getCooldowns().addCooldown(this, 80);
        } else {
            if (!level.isClientSide) level.addFreshEntity(new ThrownScythe(level, player));
            player.getCooldowns().addCooldown(this, 60);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private void dash(Level level, Player player) {
        Vec3 look = player.getLookAngle();
        player.push(look.x * 2, 0.2, look.z * 2);
        player.hurtMarked = true;
        if (!(level instanceof ServerLevel server)) return;

        var area = player.getBoundingBox().expandTowards(look.scale(6)).inflate(1);
        for (LivingEntity target : server.getEntitiesOfClass(LivingEntity.class, area, e -> e != player)) {
            boolean execute = target.getMaxHealth() <= 100
                    && target.getHealth() < target.getMaxHealth() * 0.3f;
            target.hurt(player.damageSources().playerAttack(player), execute ? 1000 : 7);
            server.sendParticles(ParticleTypes.SOUL, target.getX(), target.getY(1), target.getZ(),
                    20, 0.3, 0.4, 0.3, 0.05);
        }

        double yaw = Math.atan2(look.z, look.x);
        for (int i = -12; i <= 12; i++) {
            double a = yaw + Math.toRadians(i * 7);
            server.sendParticles(ParticleTypes.SWEEP_ATTACK,
                    player.getX() + Math.cos(a) * 2.5, player.getY() + 1, player.getZ() + Math.sin(a) * 2.5,
                    1, 0, 0, 0, 0);
        }
        server.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP,
                SoundSource.PLAYERS, 1.5f, 0.6f);
    }
}
