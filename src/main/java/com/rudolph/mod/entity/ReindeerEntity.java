package com.rudolph.mod.entity;

import com.rudolph.mod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.EnumSet;

/**
 * Shared behaviour for Rudolph and Clarice: taming with sweet berries, sit/stand, follow owner,
 * walking / running / jumping (vanilla), flying, grazing and all animation state the model reads.
 */
public abstract class ReindeerEntity extends TamableAnimal {
    private static final EntityDataAccessor<Boolean> DATA_FLYING =
            SynchedEntityData.defineId(ReindeerEntity.class, EntityDataSerializers.BOOLEAN);

    // ---- animation state read by ReindeerModel (client + server tick the same way) ----
    public float sitAnim, sitAnimO, flyAnim, flyAnimO, noseGlow, noseGlowO;
    public int eatTicks, landTicks;
    private int airTicks, flyTicks, fallImmune;

    protected ReindeerEntity(EntityType<? extends ReindeerEntity> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 10.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.24D);
    }

    public static boolean checkReindeerSpawnRules(EntityType<? extends ReindeerEntity> type, LevelAccessor level,
                                                  MobSpawnType reason, BlockPos pos, RandomSource random) {
        BlockState below = level.getBlockState(pos.below());
        boolean ground = below.is(Blocks.GRASS_BLOCK) || below.is(Blocks.SNOW_BLOCK) || below.is(Blocks.SNOW)
                || below.is(Blocks.PODZOL) || below.is(Blocks.DIRT) || below.is(Blocks.COARSE_DIRT);
        return ground && level.getRawBrightness(pos, 0) > 8;
    }

    public abstract boolean hasGlowingNose();
    protected abstract void tameAttempt(Player player);
    protected boolean canFlyWild() { return false; }
    protected void personalityTick() { }

    // ------------------------------------------------------------------ goals
    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(2, new WildFlightGoal(this));
        this.goalSelector.addGoal(2, new PanicGoal(this, 1.5D) {
            @Override public boolean canUse() { return !ReindeerEntity.this.isTame() && !ReindeerEntity.this.isFlying() && super.canUse(); }
        });
        this.goalSelector.addGoal(3, new FlyFollowOwnerGoal(this));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.1D, Ingredient.of(Items.SWEET_BERRIES), false) {
            @Override public boolean canUse() { return !ReindeerEntity.this.isTame() && super.canUse(); }
        });
        this.goalSelector.addGoal(5, new FollowOwnerGoal(this, 1.25D, 8.0F, 2.5F, true));
        this.goalSelector.addGoal(6, new GrazeGoal(this));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0D) {
            @Override public boolean canUse() { return !ReindeerEntity.this.isFlying() && super.canUse(); }
        });
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
    }

    // ------------------------------------------------------------------ data / state
    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_FLYING, false);
    }

    public boolean isFlying() { return this.entityData.get(DATA_FLYING); }
    public int getAirTicks() { return airTicks; }

    public void setFlying(boolean flying) {
        if (flying == isFlying()) return;
        this.entityData.set(DATA_FLYING, flying);
        this.setNoGravity(flying);
        this.flyTicks = 0;
        if (flying) {
            this.setOnGround(false);
            this.getNavigation().stop();
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, 0.35D, 0.0D));
        } else {
            this.fallImmune = 80;
        }
    }

    @Override
    public void setTame(boolean tame) {
        super.setTame(tame);
        if (tame) {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(20.0D);
            this.setHealth(20.0F);
        } else {
            this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(10.0D);
        }
    }

    protected void succeedTaming(Player player) {
        this.tame(player);
        this.getNavigation().stop();
        this.setTarget(null);
        this.setOrderedToSit(true);
        this.setInSittingPose(true);
        this.setPersistenceRequired();
        this.level().broadcastEntityEvent(this, (byte) 7); // hearts
    }

    // ------------------------------------------------------------------ interaction
    @Override public boolean isFood(ItemStack stack) { return stack.is(Items.SWEET_BERRIES); }

    private void eatBerry(Player player, ItemStack stack) {
        if (!player.getAbilities().instabuild) stack.shrink(1);
        this.playSound(SoundEvents.GENERIC_EAT, 1.0F, 1.0F + (this.random.nextFloat() - 0.5F) * 0.2F);
        this.level().broadcastEntityEvent(this, (byte) 60);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean food = isFood(stack);
        boolean client = this.level().isClientSide;

        if (!isTame()) {
            if (!food) return InteractionResult.PASS;
            if (!client) { eatBerry(player, stack); tameAttempt(player); }
            return InteractionResult.sidedSuccess(client);
        }
        if (isOwnedBy(player)) {
            if (food && getHealth() < getMaxHealth()) {
                if (!client) { eatBerry(player, stack); heal(4.0F); }
                return InteractionResult.sidedSuccess(client);
            }
            if (!client) {
                setOrderedToSit(!isOrderedToSit());
                this.jumping = false;
                getNavigation().stop();
                setTarget(null);
                this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.6F, isOrderedToSit() ? 1.2F : 1.7F);
            }
            return InteractionResult.sidedSuccess(client);
        }
        return InteractionResult.PASS;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 60 || id == 62) { // 60 = eating berry, 62 = grazing
            this.eatTicks = 40;
            double yaw = Math.toRadians(this.yBodyRot);
            for (int i = 0; i < 6; i++) {
                double x = getX() - Math.sin(yaw) * 0.6D + (this.random.nextDouble() - 0.5D) * 0.3D;
                double z = getZ() + Math.cos(yaw) * 0.6D + (this.random.nextDouble() - 0.5D) * 0.3D;
                this.level().addParticle(id == 60
                        ? new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.SWEET_BERRIES))
                        : new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GRASS_BLOCK.defaultBlockState()),
                        x, getY() + 0.3D, z, 0.0D, 0.05D, 0.0D);
            }
        } else super.handleEntityEvent(id);
    }

    // ------------------------------------------------------------------ tick
    @Override
    public void tick() {
        super.tick();
        sitAnimO = sitAnim; flyAnimO = flyAnim; noseGlowO = noseGlow;
        sitAnim = Mth.clamp(sitAnim + (isInSittingPose() ? 0.09F : -0.11F), 0.0F, 1.0F);
        flyAnim = Mth.clamp(flyAnim + (isFlying() ? 0.10F : -0.08F), 0.0F, 1.0F);
        if (eatTicks > 0) eatTicks--;
        if (landTicks > 0) landTicks--;
        if (fallImmune > 0) fallImmune--;

        if (onGround() || isInWater()) {
            if (airTicks > 8 && !isInWater()) landTicks = 12;
            airTicks = 0;
        } else if (!isFlying()) airTicks++;
        else airTicks = 0;

        if (hasGlowingNose()) {
            float t = 0.72F + 0.28F * Mth.sin(this.tickCount * 0.11F);
            if (this.hurtTime > 0) t = 1.0F;
            noseGlow += (t - noseGlow) * 0.25F;
            if (this.level().isClientSide && this.tickCount % 5 == 0) spawnNoseGlowParticle();
        }
        if (!this.level().isClientSide) serverTick();
    }

    private void spawnNoseGlowParticle() {
        double yaw = Math.toRadians(this.yBodyRot);
        double fwd = Mth.lerp(sitAnim, 0.72D, 0.5D);
        double x = getX() - Math.sin(yaw) * fwd;
        double z = getZ() + Math.cos(yaw) * fwd;
        double y = getY() + Mth.lerp(sitAnim, 0.72D, 0.62D);
        this.level().addParticle(new DustParticleOptions(new Vector3f(1.0F, 0.12F, 0.1F), 0.7F),
                x + (random.nextDouble() - 0.5D) * 0.12D, y + (random.nextDouble() - 0.5D) * 0.12D,
                z + (random.nextDouble() - 0.5D) * 0.12D, 0.0D, 0.0D, 0.0D);
    }

    private void serverTick() {
        if (hasGlowingNose() && this.tickCount % 4 == 0) { // Rudolph's nose lights up the area
            BlockPos p = BlockPos.containing(getX(), getY() + 0.75D, getZ());
            if (this.level().getBlockState(p).isAir())
                this.level().setBlock(p, ModBlocks.NOSE_LIGHT.get().defaultBlockState(), 3);
        }
        updateFlight();
        if (isFlying() && this.tickCount % 14 == 0) // sleigh-bell jingle in flight
            this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.5F, 1.6F + this.random.nextFloat() * 0.3F);
        personalityTick();
    }

    // ------------------------------------------------------------------ flying
    private static boolean ownerAirborne(LivingEntity o) {
        return o.isFallFlying() || (o instanceof Player p && p.getAbilities().flying);
    }

    private void updateFlight() {
        LivingEntity owner = isTame() ? getOwner() : null;
        if (isFlying()) {
            flyTicks++;
            if (isOrderedToSit() || isPassenger() || isInWater()) { setFlying(false); return; }
            if (isTame()) {
                if (owner == null) { setFlying(false); return; }
                double hd = Math.sqrt(distanceToSqr(owner.getX(), getY(), owner.getZ()));
                if (distanceToSqr(owner) > 48.0D * 48.0D) {
                    moveTo(owner.getX(), owner.getY() + 1.0D, owner.getZ(), getYRot(), getXRot());
                } else if (!ownerAirborne(owner) && flyTicks > 30 && owner.onGround()
                        && hd < 5.0D && Math.abs(owner.getY() - getY()) < 3.5D) {
                    setFlying(false);
                }
            }
        } else if (owner != null && !isOrderedToSit() && !isInWater()) {
            if (ownerAirborne(owner) || (owner.getY() - getY() > 3.5D && distanceToSqr(owner) < 24.0D * 24.0D))
                setFlying(true);
        }
    }

    void flyTowards(Vec3 target, double speed) {
        Vec3 to = target.subtract(position());
        double len = to.length();
        if (len < 1.0E-3D) return;
        setDeltaMovement(getDeltaMovement().lerp(to.scale(speed / len), 0.12D));
        float yaw = (float) (Mth.atan2(to.z, to.x) * 57.29578F) - 90.0F;
        setYRot(Mth.approachDegrees(getYRot(), yaw, 12.0F));
        this.yBodyRot = getYRot();
        this.hasImpulse = true;
    }

    void hover() {
        Vec3 dm = getDeltaMovement();
        setDeltaMovement(dm.x * 0.8D, dm.y * 0.8D + Mth.sin(this.tickCount * 0.15F) * 0.012D, dm.z * 0.8D);
    }

    @Override
    public boolean causeFallDamage(float dist, float mult, DamageSource src) {
        return fallImmune > 0 ? false : super.causeFallDamage(dist * 0.5F, mult, src);
    }

    // ------------------------------------------------------------------ misc / sounds
    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override public boolean canMate(Animal other) { return false; }
    @Nullable @Override public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) { return null; }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.DONKEY_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.DONKEY_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.DONKEY_DEATH; }
    @Override protected void playStepSound(BlockPos pos, BlockState state) { this.playSound(SoundEvents.HORSE_STEP, 0.15F, 1.2F); }
    @Override public float getVoicePitch() { return super.getVoicePitch() * 1.3F; }

    // ------------------------------------------------------------------ goals (inner)
    private static class FlyFollowOwnerGoal extends Goal {
        private final ReindeerEntity m;
        FlyFollowOwnerGoal(ReindeerEntity m) { this.m = m; setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        @Override public boolean canUse() { return m.isFlying() && m.isTame() && m.getOwner() != null; }
        @Override public boolean canContinueToUse() { return canUse(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void tick() {
            LivingEntity o = m.getOwner();
            if (o == null) return;
            m.getLookControl().setLookAt(o, 20.0F, 20.0F);
            Vec3 target = o.position().add(0.0D, 1.3D, 0.0D);
            double d = m.position().distanceTo(target);
            if (d > 2.5D) m.flyTowards(target, Math.min(0.55D, 0.15D + d * 0.04D));
            else m.hover();
        }
    }

    private static class WildFlightGoal extends Goal {
        private final ReindeerEntity m;
        private int t;
        private Vec3 target;
        WildFlightGoal(ReindeerEntity m) { this.m = m; setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP)); }
        @Override public boolean canUse() {
            return m.canFlyWild() && !m.isTame() && m.onGround() && !m.isFlying()
                    && m.getRandom().nextInt(m.hurtTime > 0 ? 4 : 900) == 0;
        }
        @Override public void start() { t = 120 + m.getRandom().nextInt(100); m.setFlying(true); pick(); }
        @Override public boolean canContinueToUse() { return t > 0 && m.isFlying() && !(t < 35 && m.onGround()); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void tick() {
            t--;
            if (t < 35) {
                int gy = m.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, m.getBlockX(), m.getBlockZ());
                target = new Vec3(m.getX(), gy, m.getZ());
            } else if (target == null || m.position().distanceToSqr(target) < 4.0D || t % 50 == 0) pick();
            m.flyTowards(target, t < 35 ? 0.15D : 0.22D);
        }
        @Override public void stop() { m.setFlying(false); }
        private void pick() {
            RandomSource r = m.getRandom();
            target = m.position().add((r.nextDouble() - 0.5D) * 16.0D, 2.0D + r.nextDouble() * 4.0D, (r.nextDouble() - 0.5D) * 16.0D);
        }
    }

    private static class GrazeGoal extends Goal {
        private final ReindeerEntity m;
        private int t;
        GrazeGoal(ReindeerEntity m) { this.m = m; setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP)); }
        @Override public boolean canUse() {
            return m.getRandom().nextInt(700) == 0 && m.onGround() && !m.isFlying()
                    && m.level().getBlockState(m.blockPosition().below()).is(Blocks.GRASS_BLOCK);
        }
        @Override public void start() { t = 40; m.getNavigation().stop(); m.level().broadcastEntityEvent(m, (byte) 62); }
        @Override public boolean canContinueToUse() { return t > 0; }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void tick() { t--; }
    }
}
