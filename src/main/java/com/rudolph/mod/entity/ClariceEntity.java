package com.rudolph.mod.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Clarice: shy. Runs from players unless they hold sweet berries, and needs 3 berries to trust you. */
public class ClariceEntity extends ReindeerEntity {
    private int trust;

    public ClariceEntity(EntityType<? extends ClariceEntity> type, Level level) { super(type, level); }

    @Override public boolean hasGlowingNose() { return false; }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(2, new AvoidEntityGoal<Player>(this, Player.class, 6.0F, 1.0D, 1.3D,
                e -> e instanceof Player p && !isFood(p.getMainHandItem()) && !isFood(p.getOffhandItem())) {
            @Override public boolean canUse() { return !ClariceEntity.this.isTame() && super.canUse(); }
        });
    }

    @Override
    protected void tameAttempt(Player player) {
        trust++;
        if (trust >= 3) succeedTaming(player);
        else if (this.level() instanceof ServerLevel sl)
            sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 0.8D, getZ(), 6, 0.3D, 0.3D, 0.3D, 0.0D);
    }

    @Override
    protected void personalityTick() {
        // affectionate: little hearts when her owner is close
        if (isTame() && this.tickCount % 100 == 0 && this.level() instanceof ServerLevel sl) {
            LivingEntity o = getOwner();
            if (o != null && distanceToSqr(o) < 9.0D)
                sl.sendParticles(ParticleTypes.HEART, getX(), getY() + 1.0D, getZ(), 1, 0.2D, 0.2D, 0.2D, 0.0D);
        }
    }

    @Override public float getVoicePitch() { return super.getVoicePitch() * 1.25F; }

    @Override public void addAdditionalSaveData(CompoundTag tag) { super.addAdditionalSaveData(tag); tag.putInt("Trust", trust); }
    @Override public void readAdditionalSaveData(CompoundTag tag) { super.readAdditionalSaveData(tag); trust = tag.getInt("Trust"); }
}
