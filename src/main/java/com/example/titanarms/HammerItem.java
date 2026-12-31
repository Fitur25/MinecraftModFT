package com.example.titanarms;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class HammerItem extends SwordItem {
    public HammerItem(Tier tier, int damage, float speed, Properties props) {
        super(tier, damage, speed, props);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) return InteractionResultHolder.fail(stack);
        player.swing(hand, true);
        player.getCooldowns().addCooldown(this, 100);

        if (level instanceof ServerLevel server) {
            for (LivingEntity target : server.getEntitiesOfClass(LivingEntity.class,
                    player.getBoundingBox().inflate(6, 2, 6), e -> e != player)) {
                Vec3 away = target.position().subtract(player.position()).normalize();
                target.hurt(player.damageSources().playerAttack(player), 10);
                target.push(away.x * 0.8, 1.0, away.z * 0.8);
                target.hurtMarked = true;
            }
            CompoundTag tag = stack.getOrCreateTag();
            tag.putInt("wave", 1);
            tag.putDouble("wx", player.getX());
            tag.putDouble("wy", player.getY());
            tag.putDouble("wz", player.getZ());
            server.sendParticles(ParticleTypes.EXPLOSION_EMITTER,
                    player.getX(), player.getY(), player.getZ(), 1, 0, 0, 0, 0);
            server.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE,
                    SoundSource.PLAYERS, 1.5f, 0.6f);
            server.playSound(null, player.blockPosition(), SoundEvents.ANVIL_LAND,
                    SoundSource.PLAYERS, 1f, 0.5f);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        CompoundTag tag = stack.getTag();
        if (!(level instanceof ServerLevel server) || tag == null) return;
        int r = tag.getInt("wave");
        if (r <= 0) return;

        for (int i = 0; i < r * 16; i++) {
            double a = Math.PI * 2 * i / (r * 16);
            server.sendParticles(i % 2 == 0 ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.CLOUD,
                    tag.getDouble("wx") + Math.cos(a) * r, tag.getDouble("wy") + 0.2,
                    tag.getDouble("wz") + Math.sin(a) * r, 1, 0, 0.05, 0, 0.02);
        }
        tag.putInt("wave", r >= 7 ? 0 : r + 1);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged;
    }
}
