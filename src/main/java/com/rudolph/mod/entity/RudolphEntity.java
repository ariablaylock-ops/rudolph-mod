package com.rudolph.mod.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Rudolph: bold, easy to befriend (1 in 3 berries), glowing nose, wild ones take short flights. */
public class RudolphEntity extends ReindeerEntity {
    public RudolphEntity(EntityType<? extends RudolphEntity> type, Level level) { super(type, level); }

    @Override public boolean hasGlowingNose() { return true; }
    @Override protected boolean canFlyWild() { return true; }

    @Override
    protected void tameAttempt(Player player) {
        if (this.random.nextInt(3) == 0) succeedTaming(player);
        else this.level().broadcastEntityEvent(this, (byte) 6);
    }
}
