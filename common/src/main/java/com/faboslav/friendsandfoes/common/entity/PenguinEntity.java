package com.faboslav.friendsandfoes.common.entity;

import com.faboslav.friendsandfoes.common.FriendsAndFoes;
import com.faboslav.friendsandfoes.common.entity.ai.brain.PenguinBrain;
import com.faboslav.friendsandfoes.common.entity.pose.FriendsAndFoesEntityPose;
import com.faboslav.friendsandfoes.common.init.FriendsAndFoesEntityDataSerializers;
import com.faboslav.friendsandfoes.common.init.FriendsAndFoesEntityTypes;
import com.faboslav.friendsandfoes.common.init.FriendsAndFoesMemoryModuleTypes;
import com.faboslav.friendsandfoes.common.init.FriendsAndFoesSoundEvents;
import com.faboslav.friendsandfoes.common.tag.FriendsAndFoesTags;
import com.faboslav.friendsandfoes.common.util.RandomGenerator;
import com.faboslav.friendsandfoes.common.versions.VersionedGameRulesProvider;
import com.faboslav.friendsandfoes.common.versions.VersionedNbt;
import com.faboslav.friendsandfoes.common.versions.VersionedProfilerProvider;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.JumpControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

//? if <= 1.21.11 {
/*import com.mojang.serialization.Dynamic;
*///?}

//? if >=1.21.6 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?} else {
/*import net.minecraft.nbt.CompoundTag;
*///?}

@SuppressWarnings({"deprecation", "unchecked"})
public final class PenguinEntity extends Animal {
	public static final float BABY_SCALE = 0.4F;

	private static final String HAS_EGG_NBT_NAME = "HasEgg";
	private static final EntityDataAccessor<FriendsAndFoesEntityPose> ENTITY_POSE = SynchedEntityData.defineId(PenguinEntity.class, FriendsAndFoesEntityDataSerializers.ENTITY_POSE);
	private static final EntityDataAccessor<Boolean> HAS_EGG = SynchedEntityData.defineId(PenguinEntity.class, EntityDataSerializers.BOOLEAN);

	private static final float MOVEMENT_SPEED = 0.2F;

	public static final float GENERIC_ATTACK_DAMAGE = 8.0F;
	public static final float GENERIC_FOLLOW_RANGE = 32.0F;

	public final AnimationState wingFlapAnimationState = new AnimationState();
	public final AnimationState idleAnimationState = new AnimationState();
	public final AnimationState idleWaterAnimationState = new AnimationState();

	private float swimProgress;
	private float prevSwimProgress;

	public PenguinEntity(EntityType<? extends Animal> entityType, Level level) {
		super(entityType, level);
		this.moveControl = new PenguinSmoothSwimmingMoveControl(this, 85, 10, 0.1f, 0.5f, false);
		this.jumpControl = new PenguinJumpControl(this);
		this.lookControl = new SmoothSwimmingLookControl(this, 10);
		this.setEntityPose(FriendsAndFoesEntityPose.IDLE);
	}

	@Override
	public SpawnGroupData finalizeSpawn(
		ServerLevelAccessor world,
		DifficultyInstance difficulty,
		/*? if >=1.21.3 {*/
		EntitySpawnReason spawnReason,
		/*?} else {*/
		/*MobSpawnType spawnReason,
		*//*?}*/
		@Nullable SpawnGroupData entityData
		//? if <1.21.1 {
		/*, CompoundTag dataTag
		*///?}
	) {
		SpawnGroupData superEntityData = super.finalizeSpawn(world, difficulty, spawnReason, entityData
			//? if <1.21.1 {
			/*, dataTag
			*///?}
		);

		this.setEntityPose(FriendsAndFoesEntityPose.IDLE);
		this.setAirSupply(this.getMaxAirSupply());
		PenguinBrain.setWingFlapCooldown(this);

		return superEntityData;
	}

	@Override
	//? if >= 1.21.1 {
	public float getAgeScale()
	//?} else {
	/*public float getScale()
	*///?}
	{
		return this.isBaby() ? BABY_SCALE : 1.0F;
	}

	@Override
	//? if >= 1.20.5 {
	protected void defineSynchedData(SynchedEntityData.Builder builder)
	//?} else {
	/*protected void defineSynchedData()
	*///?}
	{
		//? if >= 1.20.5 {
		super.defineSynchedData(builder);
		//?} else {
		/*super.defineSynchedData();
		*///?}

		//? if < 1.20.5 {
		/*var builder = this.getEntityData();
		*///?}

		builder.define(ENTITY_POSE, FriendsAndFoesEntityPose.IDLE);
		builder.define(HAS_EGG, false);
	}

	@Override
	//? if >= 1.21.6 {
	public void addAdditionalSaveData(ValueOutput nbt)
	//?} else {
	/*public void addAdditionalSaveData(CompoundTag nbt)
	*///?}
	{
		super.addAdditionalSaveData(nbt);

		nbt.putBoolean(HAS_EGG_NBT_NAME, this.hasEgg());
	}

	@Override
	//? if >= 1.21.6 {
	public void readAdditionalSaveData(ValueInput saveData)
	//?} else {
	/*public void readAdditionalSaveData(CompoundTag saveData)
	*///?}
	{
		super.readAdditionalSaveData(saveData);

		this.setHasEgg(VersionedNbt.getBoolean(saveData, HAS_EGG_NBT_NAME, false));
	}

	@Override
	//? if >= 26.1 {
	protected Brain<PenguinEntity> makeBrain(final Brain.Packed packedBrain) {
		return PenguinBrain.create(this, packedBrain);
	}
	//?} else {
	/*protected Brain<PenguinEntity> makeBrain(Dynamic<?> dynamic) {
		return PenguinBrain.create(dynamic);
	}
	*///?}

	@Override
	@SuppressWarnings("unchecked")
	public Brain<PenguinEntity> getBrain() {
		return (Brain<PenguinEntity>) super.getBrain();
	}

	@Override
	protected void customServerAiStep(/*? if >=1.21.3 {*/ServerLevel level/*?}*/)
	{
		//? if <1.21.3 {
		/*var level = (ServerLevel) this.level();
		 *///?}

		var profiler = VersionedProfilerProvider.getProfiler(this);
		profiler.push("penguinBrain");
		this.getBrain().tick(level, this);

		profiler.pop();
		profiler.push("penguinMemoryUpdate");
		PenguinBrain.updateMemories(this);
		profiler.pop();

		profiler.push("penguinActivityUpdate");
		PenguinBrain.updateActivities(this);
		profiler.pop();

		super.customServerAiStep(/*? if >=1.21.3 {*/level/*?}*/);
	}

	public static AttributeSupplier.Builder createPenguinAttributes() {
		//? if >= 1.21.4 {
		var attributes = Animal.createAnimalAttributes();
		//?} else {
		/*var attributes = Mob.createMobAttributes();
		 *///?}
		var builder = attributes
			.add(Attributes.MAX_HEALTH, 12.0D)
			.add(Attributes.MOVEMENT_SPEED, MOVEMENT_SPEED);

		//? if >= 1.21.1 {
		builder.add(Attributes.STEP_HEIGHT, 1.0D);
		//?}

		return builder;
	}

	@Override
	public void tick() {
		if (!this.level().isClientSide() && !FriendsAndFoes.getConfig().enablePenguin) {
			this.discard();
		}

		if (this.level().isClientSide()) {
			this.idleAnimationState.animateWhen(!this.isInWater() && !this.walkAnimation.isMoving(), this.tickCount);
			this.idleWaterAnimationState.animateWhen(this.isInWater() && !this.walkAnimation.isMoving(), this.tickCount);
		}

		if(this.level().isClientSide()) {
			this.prevSwimProgress = this.swimProgress;
			float swimProgressSpeed = 1.0F / 10.0F;

			if (this.isInWater()) {
				this.swimProgress = Math.min(1.0F, this.swimProgress + swimProgressSpeed);
			} else {
				this.swimProgress = Math.max(0.0F, this.swimProgress - swimProgressSpeed);
			}

			if (this.isInWater()) {
				this.spawnBubbles();
			}
		}

		super.tick();
	}

	private void spawnBubbles() {
		double speed = this.getDeltaMovement().length();
		double probability = Math.clamp(speed * 2.0, 0.15, 1.0) * 0.5;

		if (this.random.nextDouble() >= probability) {
			return;
		}

		float yRot = this.getYRot();
		float xRot = Math.clamp(this.getXRot(), -10.0F, 10.0F);
		Vec3 direction = this.calculateViewVector(xRot, yRot);

		double spread = this.random.nextDouble() * 0.8 * (1.0 + speed);

		double dx = (this.random.nextDouble() - 0.5) * spread;
		double dy = (this.random.nextDouble() - 0.5) * spread;
		double dz = (this.random.nextDouble() - 0.5) * spread;

		double mouthDistance = 1.1;

		this.level().addParticle(ParticleTypes.BUBBLE, this.getX() + direction.x * mouthDistance, this.getY() + 0.25 + direction.y * mouthDistance, this.getZ() + direction.z * mouthDistance, dx, dy, dz);
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> dataAccessor) {
		if (!this.firstTick && ENTITY_POSE.equals(dataAccessor)) {
			if (this.isInEntityPose(FriendsAndFoesEntityPose.WING_FLAP)) {
				this.wingFlapAnimationState.start(this.tickCount);
			} else {
				this.wingFlapAnimationState.stop();
			}
		}

		super.onSyncedDataUpdated(dataAccessor);
	}

	@Override
	protected PathNavigation createNavigation(Level world) {
		return new AmphibiousPathNavigation(this, world);
	}


	public static boolean canSpawn(
		EntityType<? extends Animal> type,
		LevelAccessor world,
		/*? if >=1.21.3 {*/
		EntitySpawnReason spawnReason,
		/*?} else {*/
		/*MobSpawnType spawnReason,
		 *//*?}*/
		BlockPos pos,
		RandomSource random
	) {
		return world.getBlockState(pos.below()).is(FriendsAndFoesTags.PENGUINS_SPAWNABLE_ON) && isBrightEnoughToSpawn(world, pos);
	}

	@Override
	protected float nextStep() {
		return this.moveDist + 0.275f;
	}

	@Override
	public float getSpeed() {
		var movementSpeed = MOVEMENT_SPEED;

		if (this.isUnderWater()) {
			movementSpeed = movementSpeed * 1.25F;
		}

		if (this.isBaby()) {
			movementSpeed = movementSpeed / 2.0F;
		}

		return movementSpeed;
	}

	@Override
	public boolean isFood(ItemStack itemStack) {
		return PenguinBrain.getTemptations().test(itemStack);
	}

	@Override
	@Nullable
	public AgeableMob getBreedOffspring(ServerLevel serverWorld, AgeableMob entity) {
		PenguinEntity penguin = FriendsAndFoesEntityTypes.PENGUIN.get().create(serverWorld/*? if >=1.21.3 {*/, EntitySpawnReason.BREEDING/*?}*/);

		PenguinBrain.setWingFlapCooldown(penguin);

		return penguin;
	}

	@Override
	public void spawnChildFromBreeding(ServerLevel world, Animal mate) {
		ServerPlayer serverPlayerEntity = this.getLoveCause();

		if (serverPlayerEntity == null && mate.getLoveCause() != null) {
			serverPlayerEntity = mate.getLoveCause();
		}

		if (serverPlayerEntity != null) {
			serverPlayerEntity.awardStat(Stats.ANIMALS_BRED);
			CriteriaTriggers.BRED_ANIMALS.trigger(serverPlayerEntity, this, mate, null);
		}

		this.setHasEgg(true);
		this.resetLove();
		mate.resetLove();
		RandomSource random = this.getRandom();

		if (VersionedGameRulesProvider.getBoolean(this, VersionedGameRulesProvider.MOB_DROPS)) {
			this.level().addFreshEntity(new ExperienceOrb(this.level(), this.getX(), this.getY(), this.getZ(), random.nextInt(7) + 1));
		}
	}

	@Override
	public int getMaxAirSupply() {
		return 720;
	}

	@Override
	protected int increaseAirSupply(int air) {
		return this.getMaxAirSupply();
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return FriendsAndFoesSoundEvents.ENTITY_PENGUIN_AMBIENT.get();
	}

	@Override
	public void playAmbientSound() {
		if(this.isUnderWater()) {
			return;
		}

		SoundEvent soundEvent = this.getAmbientSound();
		this.playSound(soundEvent, this.getSoundVolume() * 0.5F, this.getVoicePitch());
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return FriendsAndFoesSoundEvents.ENTITY_PENGUIN_HURT.get();
	}

	@Override
	protected SoundEvent getDeathSound() {
		return FriendsAndFoesSoundEvents.ENTITY_PENGUIN_DEATH.get();
	}

	@Override
	protected void playStepSound(
		BlockPos pos,
		BlockState state
	) {
		if (!this.onGround() || state.liquid()) {
			return;
		}

		this.playSound(FriendsAndFoesSoundEvents.ENTITY_PENGUIN_STEP.get(), 0.1f, 1.0f + this.random.nextFloat() * 0.2f);
	}

	public SoundEvent getWingFlapSound() {
		return FriendsAndFoesSoundEvents.ENTITY_PENGUIN_WING_FLAP.get();
	}

	public void playWingFlapSound() {
		this.playSound(this.getWingFlapSound(), 1.0F, RandomGenerator.generateFloat(0.55F, 0.6F));
	}

	public float getSwimProgress(float tickDelta) {
		return Mth.lerp(tickDelta, this.prevSwimProgress, this.swimProgress);
	}

	public boolean hasEgg() {
		return this.entityData.get(HAS_EGG);
	}

	public void setHasEgg(boolean hasEgg) {
		this.entityData.set(HAS_EGG, hasEgg);
	}

	@Nullable
	public GlobalPos getEggSpotPos() {
		return this.getBrain().getMemoryInternal(FriendsAndFoesMemoryModuleTypes.PENGUIN_EGG_POS.get()).orElse(null);
	}

	public boolean isEggSpotAccessible(BlockPos pos) {
		var world = this.level();
		boolean isBlockSolid = world.getBlockState(pos.below()).entityCanStandOn(world, pos, this);
		boolean isBlockAccessible = world.isEmptyBlock(pos) && world.isEmptyBlock(pos.above());

		return isBlockSolid && isBlockAccessible;
	}

	public void travel(Vec3 travelVector) {
		if (this.isUnderWater()) {
			this.moveRelative(this.getSpeed(), travelVector);
			this.move(MoverType.SELF, this.getDeltaMovement());
			this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
			if (this.getTarget() == null) {
				this.setDeltaMovement(this.getDeltaMovement().add((double)0.0F, -0.005, (double)0.0F));
			}
		} else {
			super.travel(travelVector);
		}
	}

	public void startWingFlapAnimation() {
		if (this.isInEntityPose(FriendsAndFoesEntityPose.WING_FLAP)) {
			return;
		}

		//? if >= 1.21.1 {
		this.gameEvent(GameEvent.ENTITY_ACTION);
		//?}
		this.playWingFlapSound();
		this.setEntityPose(FriendsAndFoesEntityPose.WING_FLAP);
	}

	public void setEntityPose(FriendsAndFoesEntityPose pose) {
		if (this.level().isClientSide()) {
			return;
		}

		this.entityData.set(ENTITY_POSE, pose);
	}

	public FriendsAndFoesEntityPose getEntityPose() {
		return this.entityData.get(ENTITY_POSE);
	}

	public boolean isInEntityPose(FriendsAndFoesEntityPose pose) {
		return this.getEntityPose() == pose;
	}

	final class PenguinSmoothSwimmingMoveControl extends SmoothSwimmingMoveControl
	{
		public PenguinSmoothSwimmingMoveControl(final PenguinEntity penguin, int maxTurnX, int maxTurnY, float inWaterSpeedModifier, float outsideWaterSpeedModifier, boolean applyGravity) {
			super(penguin, maxTurnX, maxTurnY, inWaterSpeedModifier, outsideWaterSpeedModifier, applyGravity);
		}

		@Override
		public void tick() {
			if (PenguinEntity.this.isInEntityPose(FriendsAndFoesEntityPose.WING_FLAP)) {
				return;
			}

			super.tick();
		}
	}

	final class PenguinJumpControl extends JumpControl
	{
		public PenguinJumpControl(final PenguinEntity penguin) {
			super(penguin);
		}

		public void tick() {
			if (PenguinEntity.this.isInEntityPose(FriendsAndFoesEntityPose.WING_FLAP)) {
				PenguinEntity.this.setJumping(false);
			}

			super.tick();
		}
	}

}