package net.mateo.dangerfishmod.entity.custom;

import net.mateo.dangerfishmod.DangerFishMod;
import net.mateo.dangerfishmod.attachment.ModAttachments;
import net.mateo.dangerfishmod.network.LatchedFishSyncPayload;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.List;

public class ChompyEntity extends Monster implements Bucketable {

    public static final ResourceKey<DamageType> CHOMPY_BITE =
            ResourceKey.create(Registries.DAMAGE_TYPE,
                    ResourceLocation.fromNamespaceAndPath(DangerFishMod.MOD_ID, "chompy_bite"));

    private static final EntityDataAccessor<Boolean> MOUTH_OPEN =
            SynchedEntityData.defineId(ChompyEntity.class, EntityDataSerializers.BOOLEAN);

    public final AnimationState swimAnimationState = new AnimationState();
    public final AnimationState openMouthAnimationState = new AnimationState();
    public final AnimationState closeMouthAnimationState = new AnimationState();

    private int biteAttemptCooldown = 0;
    private int leapCooldown = 0;
    private int boatAttackCooldown = 0;

    public ChompyEntity(EntityType<? extends Monster> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        this.moveControl = new ChompyMoveControl(this);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.setPathfindingMalus(PathType.BLOCKED, -1.0F);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(MOUTH_OPEN, false);
    }

    public boolean isMouthOpen() { return this.entityData.get(MOUTH_OPEN); }
    public void setMouthOpen(boolean open) { this.entityData.set(MOUTH_OPEN, open); }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 1.8D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 8.0D);
    }

    @Override
    protected PathNavigation createNavigation(Level pLevel) {
        return new WaterBoundPathNavigation(this, pLevel);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new ChompyChaseGoal(this));
        this.goalSelector.addGoal(1, new RandomSwimmingGoal(this, 1.0, 10));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void tick() {
        super.tick();

        if (biteAttemptCooldown > 0) biteAttemptCooldown--;
        if (leapCooldown > 0) leapCooldown--;
        if (boatAttackCooldown > 0) boatAttackCooldown--;

        if (!this.level().isClientSide) {
            serverTick();
        } else {
            clientTick();
        }
    }

    private void serverTick() {
        LivingEntity target = this.getTarget();
        if (target instanceof Player player) {
            if (!player.isAlive() || player.isCreative() || player.isSpectator()) {
                this.setTarget(null);
                this.setMouthOpen(false);
            }
        }

        handleBiting();
        handleLeap();
        handleBoatAttack();
    }

    private void handleLeap() {
        if (leapCooldown > 0 || !this.isInWater()) return;

        double waterSurface = this.level().getSeaLevel();
        boolean nearSurface = this.getY() > waterSurface - 3;

        if (nearSurface && this.random.nextInt(80) == 0) {
            Vec3 motion = this.getDeltaMovement();
            double horizSpeed = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
            if (horizSpeed > 0.01) {
                Vec3 horizDir = new Vec3(motion.x, 0, motion.z).normalize();
                this.setDeltaMovement(horizDir.x * 0.6, 0.55, horizDir.z * 0.6);
                this.hasImpulse = true;
                this.playSound(SoundEvents.DOLPHIN_JUMP, 1.0F, 1.0F);
                leapCooldown = 60 + this.random.nextInt(80);
            }
        }
    }

    private void handleBoatAttack() {
        if (boatAttackCooldown > 0) return;

        List<Boat> boats = this.level().getEntitiesOfClass(Boat.class,
                this.getBoundingBox().inflate(2.0));

        for (Boat boat : boats) {
            DamageSource source = new DamageSource(
                    this.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(CHOMPY_BITE),
                    this
            );
            boat.hurt(source, 6.0F);
            this.playSound(SoundEvents.DOLPHIN_ATTACK, 1.2F, 0.6F);
            boatAttackCooldown = 30;
            break;
        }
    }

    private void clientTick() {
        swimAnimationState.animateWhen(true, this.tickCount);

        boolean wantOpen = this.isMouthOpen();
        boolean currentlyOpen = openMouthAnimationState.isStarted();

        if (wantOpen && !currentlyOpen) {
            closeMouthAnimationState.stop();
            openMouthAnimationState.start(this.tickCount);
        } else if (!wantOpen && currentlyOpen) {
            openMouthAnimationState.stop();
            closeMouthAnimationState.start(this.tickCount);
        }
    }

    private void handleBiting() {
        if (biteAttemptCooldown > 0) return;

        LivingEntity target = this.getTarget();
        if (!(target instanceof Player player) || !player.isAlive()) {
            this.setMouthOpen(false);
            return;
        }

        if (!this.isInWater()) {
            this.setMouthOpen(false);
            return;
        }

        double distSq = this.distanceToSqr(player);

        if (distSq < 4.0D) {
            this.setMouthOpen(false);
            biteAttemptCooldown = 20;

            DamageSource source = new DamageSource(
                    this.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(CHOMPY_BITE),
                    this
            );
            player.hurt(source, 8.0F);
            this.playSound(SoundEvents.DOLPHIN_ATTACK, 1.5F, 0.5F);

            if (player.isAlive()) {
                int newCount = player.getData(ModAttachments.LATCHED_FISH_COUNT) + 1;
                player.setData(ModAttachments.LATCHED_FISH_COUNT, newCount);
                net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                        player, new LatchedFishSyncPayload(player.getId(), newCount));
                this.discard();
            }
        } else {
            this.setMouthOpen(true);
        }
    }

    @Override
    public void aiStep() {
        if (!this.isInWater() && this.onGround() && this.verticalCollision) {
            this.setDeltaMovement(
                    this.getDeltaMovement().add(
                            (this.random.nextFloat() * 2.0F - 1.0F) * 0.05F,
                            0.4F,
                            (this.random.nextFloat() * 2.0F - 1.0F) * 0.05F
                    )
            );
            this.setOnGround(false);
            this.hasImpulse = true;
            this.playSound(SoundEvents.COD_FLOP, 0.6F, 1.0F);
        }
        super.aiStep();
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isEffectiveAi() && this.isInWater()) {
            this.moveRelative(0.08F, travelVector);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.9D));
            if (this.getTarget() == null) {
                this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.005, 0.0));
            }
        } else {
            super.travel(travelVector);
        }
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    private boolean fromBucket = false;

    @Override
    public boolean fromBucket() { return fromBucket; }

    @Override
    public void setFromBucket(boolean fromBucket) { this.fromBucket = fromBucket; }

    @Override
    public void saveToBucketTag(ItemStack stack) {
        Bucketable.saveDefaultDataToBucketTag(this, stack);
    }

    @Override
    public void loadFromBucketTag(CompoundTag tag) {
        Bucketable.loadDefaultDataFromBucketTag(this, tag);
    }

    @Override
    public ItemStack getBucketItemStack() {
        return new ItemStack(net.mateo.dangerfishmod.item.ModItems.CHOMPY_BUCKET.get());
    }

    @Override
    public SoundEvent getPickupSound() {
        return SoundEvents.BUCKET_FILL_FISH;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        return Bucketable.bucketMobPickup(player, hand, this).orElse(super.mobInteract(player, hand));
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("FromBucket", this.fromBucket);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.fromBucket = tag.getBoolean("FromBucket");
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return !this.fromBucket;
    }

    @Override
    public boolean requiresCustomPersistence() {
        return this.fromBucket;
    }

    @Override
    public boolean canDrownInFluidType(net.neoforged.neoforge.fluids.FluidType type) {
        return false;
    }

    @Override
    public int getMaxAirSupply() {
        return 6000;
    }

    @Override
    public EntityDimensions getDefaultDimensions(Pose pose) {
        return EntityDimensions.scalable(0.8F, 0.6F);
    }

    public static class ChompyChaseGoal extends Goal {
        private final ChompyEntity chompy;

        public ChompyChaseGoal(ChompyEntity chompy) {
            this.chompy = chompy;
            this.setFlags(java.util.EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = chompy.getTarget();
            return target != null && target.isAlive() && chompy.isInWater();
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public void stop() {
            chompy.getNavigation().stop();
        }

        @Override
        public void tick() {
            LivingEntity target = chompy.getTarget();
            if (target == null || !target.isAlive()) return;

            Entity chaseTarget = target.getVehicle() instanceof Boat boat ? boat : target;
            chompy.getLookControl().setLookAt(chaseTarget, 360.0F, 360.0F);

            double distSq = chompy.distanceToSqr(chaseTarget);

            if (distSq < 36.0) {
                chompy.getNavigation().moveTo(chaseTarget, 3.0);

                Vec3 dir = chaseTarget.position().subtract(chompy.position()).normalize();
                double lunge = distSq < 6.0 ? 0.15 : 0.08;
                chompy.setDeltaMovement(chompy.getDeltaMovement().add(dir.scale(lunge)));

                if (chaseTarget instanceof Boat && chompy.isInWater() && distSq < 16.0) {
                    chompy.setDeltaMovement(chompy.getDeltaMovement().add(0.0, 0.12, 0.0));
                }
            } else {
                chompy.getNavigation().moveTo(chaseTarget, 3.0);
            }
        }
    }

    static class ChompyMoveControl extends MoveControl {
        private final ChompyEntity fish;

        ChompyMoveControl(ChompyEntity fish) {
            super(fish);
            this.fish = fish;
        }

        @Override
        public void tick() {
            if (this.fish.isEyeInFluid(FluidTags.WATER)) {
                this.fish.setDeltaMovement(this.fish.getDeltaMovement().add(0.0, 0.005, 0.0));
            }

            if (this.operation == MoveControl.Operation.MOVE_TO && !this.fish.getNavigation().isDone()) {
                float f = (float) (this.speedModifier * this.fish.getAttributeValue(Attributes.MOVEMENT_SPEED));
                this.fish.setSpeed(Mth.lerp(0.125F, this.fish.getSpeed(), f));
                double dx = this.wantedX - this.fish.getX();
                double dy = this.wantedY - this.fish.getY();
                double dz = this.wantedZ - this.fish.getZ();
                if (dy != 0.0) {
                    double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    this.fish.setDeltaMovement(this.fish.getDeltaMovement().add(0.0, (double) this.fish.getSpeed() * (dy / dist) * 0.1, 0.0));
                }

                if (dx != 0.0 || dz != 0.0) {
                    float targetYaw = (float) (Mth.atan2(dz, dx) * (180.0F / (float) Math.PI)) - 90.0F;
                    this.fish.setYRot(this.rotlerp(this.fish.getYRot(), targetYaw, 90.0F));
                    this.fish.yBodyRot = this.fish.getYRot();
                }
            } else {
                this.fish.setSpeed(0.0F);
            }
        }
    }
}
