package com.faboslav.friendsandfoes.common.entity;

import com.faboslav.friendsandfoes.common.FriendsAndFoes;
import com.faboslav.friendsandfoes.common.entity.ai.brain.TuffGolemBrain;
import com.faboslav.friendsandfoes.common.entity.pose.FriendsAndFoesEntityPose;
import com.faboslav.friendsandfoes.common.init.FriendsAndFoesEntityDataSerializers;
import com.faboslav.friendsandfoes.common.init.FriendsAndFoesSoundEvents;
import com.faboslav.friendsandfoes.common.util.MovementUtil;
import com.faboslav.friendsandfoes.common.util.animation.AnimationMath;
import com.faboslav.friendsandfoes.common.util.particle.ParticleSpawner;
import com.faboslav.friendsandfoes.common.versions.*;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.golem.AbstractGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;

//? if >= 26.2 {
import java.util.concurrent.atomic.AtomicReference;
//?}

//? if >= 26.4 {
import net.minecraft.world.level.block.sounds.BlockSoundSet;
//?}

//? if >=26.3 {
import net.minecraft.tags.ItemTags;
//?} else {
/*import net.minecraft.world.item.AxeItem;
*///?}

//? if >= 26.1 {
import net.minecraft.core.component.DataComponents;
//?} else {
/*import com.mojang.serialization.Dynamic;
*///?}

//? if >=1.21.6 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?} else {
/*import net.minecraft.nbt.CompoundTag;
*///?}

//? if >=1.21.3 {
import net.minecraft.world.entity.EntitySpawnReason;
//?} else {
/*import net.minecraft.world.entity.MobSpawnType;
*///?}

@SuppressWarnings({"deprecation", "unchecked"})
public final class TuffGolemEntity extends AbstractGolem
{
	private static final float MOVEMENT_SPEED = 0.225F;
	private static final float MOVEMENT_SPEED_WITHOUT_ITEM = 1.0F;
	private static final float MOVEMENT_SPEED_WITH_ITEM = 0.175F;
	private static final int TUFF_HEAL_AMOUNT = 5;
	private static final int INACTIVE_TICKS_AFTER_SPAWN = 200;
	private static final int ITEM_ANIMATION_DURATION = AnimationMath.toLengthInTicks(0.4583F);
	private static final int SLEEP_ANIMATION_DURATION = AnimationMath.toLengthInTicks(0.9167F);
	private static final int WAKE_AND_ITEM_ANIMATION_DURATION = AnimationMath.toLengthInTicks(1.375F);

	private static final String COLOR_NBT_NAME = "Color";
	private static final String PREV_POSE_NBT_NAME = "PrevPose";
	private static final String POSE_NBT_NAME = "Pose";
	private static final String IS_GLUED_NBT_NAME = "IsGlued";
	private static final String HOME_NBT_NAME_X = "x";
	private static final String HOME_NBT_NAME_Y = "y";
	private static final String HOME_NBT_NAME_Z = "z";
	private static final String HOME_NBT_NAME_YAW = "yaw";

	private static final EntityDataAccessor<String> COLOR = SynchedEntityData.defineId(TuffGolemEntity.class, EntityDataSerializers.STRING);
	private static final EntityDataAccessor<FriendsAndFoesEntityPose> ENTITY_POSE = SynchedEntityData.defineId(TuffGolemEntity.class, FriendsAndFoesEntityDataSerializers.ENTITY_POSE);
	private static final EntityDataAccessor<FriendsAndFoesEntityPose> PREV_ENTITY_POSE = SynchedEntityData.defineId(TuffGolemEntity.class, FriendsAndFoesEntityDataSerializers.ENTITY_POSE);
	private static final EntityDataAccessor<Boolean> IS_GLUED = SynchedEntityData.defineId(TuffGolemEntity.class, EntityDataSerializers.BOOLEAN);

	private int inactiveTicksAfterSpawn = 0;
	private int poseAnimationTicks = 0;
	private Home home = new Home(0, 0, 0, 0.0F);

	public final AnimationState showItemAnimationState = new AnimationState();
	public final AnimationState hideItemAnimationState = new AnimationState();
	public final AnimationState sleepAnimationState = new AnimationState();
	public final AnimationState sleepWithItemAnimationState = new AnimationState();
	public final AnimationState wakeAnimationState = new AnimationState();
	public final AnimationState wakeWithItemAnimationState = new AnimationState();
	public final AnimationState wakeAndShowItemAnimationState = new AnimationState();
	public final AnimationState wakeAndHideItemAnimationState = new AnimationState();

	public TuffGolemEntity(
		EntityType<? extends TuffGolemEntity> entityType,
		Level world
	) {
		super(entityType, world);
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

		if (spawnReason == VersionedEntitySpawnReason.MOB_SUMMONED || spawnReason == VersionedEntitySpawnReason.COMMAND) {
			float randomSpawnYaw = 90.0F * (float) this.getRandom().nextIntBetweenInclusive(0, 3);
			this.setSpawnYaw(randomSpawnYaw);
		}

		this.setPrevEntityPose(FriendsAndFoesEntityPose.STANDING);
		this.setEntityPoseWithoutPrevPose(FriendsAndFoesEntityPose.STANDING);
		this.setHome(this.getNewHome());
		TuffGolemBrain.setSleepCooldown(this);
		this.inactiveTicksAfterSpawn = INACTIVE_TICKS_AFTER_SPAWN;

		return superEntityData;
	}

	@Override
	//? if >= 26.1 {
	protected Brain<TuffGolemEntity> makeBrain(final Brain.Packed packedBrain) {
		return TuffGolemBrain.create(this, packedBrain);
	}
	//?} else {
	/*protected Brain<TuffGolemEntity> makeBrain(Dynamic<?> dynamic) {
		return TuffGolemBrain.create(dynamic);
	}
	*///?}

	@Override
	@SuppressWarnings("all")
	public Brain<TuffGolemEntity> getBrain() {
		return (Brain<TuffGolemEntity>) super.getBrain();
	}

	@Override
	protected void customServerAiStep(/*? if >=1.21.3 {*/ServerLevel level/*?}*/)
	{
		//? if <1.21.3 {
		/*var level = (ServerLevel) this.level();
		 *///?}

		var profiler = VersionedProfilerProvider.getProfiler(this);
		profiler.push("tuffGolemBrain");
		this.getBrain().tick(level, this);
		profiler.pop();

		profiler.push("tuffGolemActivityUpdate");
		TuffGolemBrain.updateActivities(this);
		profiler.pop();

		super.customServerAiStep(/*? if >=1.21.3 {*/level/*?}*/);
	}

	public static AttributeSupplier.Builder createTuffGolemAttributes() {
		return Mob.createMobAttributes()
			.add(Attributes.MAX_HEALTH, 20.0D)
			.add(Attributes.MOVEMENT_SPEED, MOVEMENT_SPEED)
			.add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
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

		builder.define(COLOR, Color.RED.getName());
		builder.define(PREV_ENTITY_POSE, FriendsAndFoesEntityPose.STANDING);
		builder.define(ENTITY_POSE, FriendsAndFoesEntityPose.STANDING);
		builder.define(IS_GLUED, false);
	}

	@Override
	//? if >= 1.21.6 {
	public void addAdditionalSaveData(ValueOutput nbt)
	//?} else {
	/*public void addAdditionalSaveData(CompoundTag nbt)
	*///?}
	{
		super.addAdditionalSaveData(nbt);
		nbt.putString(COLOR_NBT_NAME, this.getColor().getName());
		nbt.putString(PREV_POSE_NBT_NAME, this.getPrevEntityPose().name());
		nbt.putString(POSE_NBT_NAME, this.getEntityPose().name());
		nbt.putBoolean(IS_GLUED_NBT_NAME, this.isGlued());
		nbt.putDouble(HOME_NBT_NAME_X, this.getHomePos().x);
		nbt.putDouble(HOME_NBT_NAME_Y, this.getHomePos().y);
		nbt.putDouble(HOME_NBT_NAME_Z, this.getHomePos().z);
		nbt.putFloat(HOME_NBT_NAME_YAW, this.yBodyRot);
	}

	@Override
	//? if >= 1.21.6 {
	public void readAdditionalSaveData(ValueInput nbt)
	//?} else {
	/*public void readAdditionalSaveData(CompoundTag nbt)
	*///?}
	{
		super.readAdditionalSaveData(nbt);

		this.setColor(TuffGolemEntity.Color.fromName(VersionedNbt.getString(nbt, COLOR_NBT_NAME, TuffGolemEntity.Color.RED.getName())));
		this.setGlued(VersionedNbt.getBoolean(nbt, IS_GLUED_NBT_NAME, false));
		this.setHome(new Home(
			VersionedNbt.getDouble(nbt, HOME_NBT_NAME_X, this.position().x()),
			VersionedNbt.getDouble(nbt, HOME_NBT_NAME_Y, this.position().y()),
			VersionedNbt.getDouble(nbt, HOME_NBT_NAME_Z, this.position().z()),
			VersionedNbt.getFloat(nbt, HOME_NBT_NAME_YAW, this.yBodyRot)
		));

		if (this.isAtHomePos()) {
			this.setSpawnYaw(this.getHomeYaw());
		}

		String prevSavedPose = VersionedNbt.getString(nbt, PREV_POSE_NBT_NAME, "");

		if (prevSavedPose != "") {
			try {
				this.setPrevEntityPose(FriendsAndFoesEntityPose.valueOf(prevSavedPose));
			} catch (Exception e) {
			}
		}

		String savedPose = VersionedNbt.getString(nbt, POSE_NBT_NAME, "");
		if (savedPose != "") {
			FriendsAndFoesEntityPose entityPose;

			try {
				entityPose = FriendsAndFoesEntityPose.valueOf(savedPose);
			} catch (Exception e) {
				if(this.isHoldingItem()) {
					entityPose = FriendsAndFoesEntityPose.STANDING_WITH_ITEM;
				} else {
					entityPose = FriendsAndFoesEntityPose.STANDING;
				}
			}

			this.setEntityPoseWithoutPrevPose(entityPose);

			if (
				!this.level().isClientSide()
				&& (
					entityPose == FriendsAndFoesEntityPose.SLEEPING
					|| entityPose == FriendsAndFoesEntityPose.SLEEPING_WITH_ITEM
				)
			) {
				this.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
				this.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);
				TuffGolemBrain.resetSleepCooldown(this);
			}
		}
	}

	private SoundEvent getGlueOnSound() {
		return FriendsAndFoesSoundEvents.ENTITY_TUFF_GOLEM_GLUE_ON.get();
	}

	private void playGlueOnSound() {
		this.playSound(this.getGlueOnSound(), 1.0F, 1.0F);
	}

	private SoundEvent getGlueOffSound() {
		return FriendsAndFoesSoundEvents.ENTITY_TUFF_GOLEM_GLUE_OFF.get();
	}

	private void playGlueOffSound() {
		this.playSound(this.getGlueOffSound(), 1.0F, 1.0F);
	}

	public SoundEvent getHoldItemSound() {
		return FriendsAndFoesSoundEvents.ENTITY_TUFF_GOLEM_HOLD_ITEM.get();
	}

	public void playHoldItemSound() {
		this.playSound(this.getHoldItemSound(), 1.0F, 1.05F + this.getRandom().nextFloat() * 0.05F);
	}

	public SoundEvent getDropItemSound() {
		return FriendsAndFoesSoundEvents.ENTITY_TUFF_GOLEM_DROP_ITEM.get();
	}

	public void playDropItemSound() {
		this.playSound(this.getDropItemSound(), 1.0F, 1.05F + this.getRandom().nextFloat() * 0.05F);
	}

	private SoundEvent getRepairSound() {
		return FriendsAndFoesSoundEvents.ENTITY_TUFF_GOLEM_REPAIR.get();
	}

	private void playRepairSound() {
		this.playSound(this.getRepairSound(), 1.0F, 1.0F + (this.getRandom().nextFloat() - this.getRandom().nextFloat()) * 0.2F);
	}

	public SoundEvent getWakeSound() {
		return FriendsAndFoesSoundEvents.ENTITY_TUFF_GOLEM_WAKE.get();
	}

	public void playWakeSound() {
		this.playSound(this.getWakeSound(), 1.0F, 1.05F + this.getRandom().nextFloat() * 0.05F);
	}

	public SoundEvent getSleepSound() {
		return FriendsAndFoesSoundEvents.ENTITY_TUFF_GOLEM_SLEEP.get();
	}

	public void playSleepSound() {
		this.playSound(this.getSleepSound(), 1.0F, 1.05F + this.getRandom().nextFloat() * 0.05F);
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return FriendsAndFoesSoundEvents.ENTITY_TUFF_GOLEM_HURT.get();
	}

	@Override
	protected void playHurtSound(DamageSource source) {
		this.ambientSoundTime = -this.getAmbientSoundInterval();
		this.playSound(this.getHurtSound(source), 2.0F, 0.7F + this.getRandom().nextFloat() * 0.15F);
	}

	@Override
	protected void playStepSound(
		BlockPos pos,
		BlockState state
	) {
		if (
			this.isInSleepingPose()
			|| state.liquid()
		) {
			return;
		}

		BlockState blockState = this.level().getBlockState(pos.above());
		//? if >= 26.4 {
		BlockSoundSet blockSoundGroup = blockState.is(BlockTags.INSIDE_STEP_SOUND_BLOCKS) ? blockState.getSounds(this.level()):state.getSounds(this.level());
		this.playSound(FriendsAndFoesSoundEvents.ENTITY_TUFF_GOLEM_STEP.get(), blockSoundGroup.volume(), 0.75F + this.getRandom().nextFloat() * 0.15F);
		//?} else {
		/*SoundType blockSoundGroup = blockState.is(BlockTags.INSIDE_STEP_SOUND_BLOCKS) ? blockState.getSoundType():state.getSoundType();
		this.playSound(FriendsAndFoesSoundEvents.ENTITY_TUFF_GOLEM_STEP.get(), blockSoundGroup.getVolume(), 0.75F + this.getRandom().nextFloat() * 0.15F);
		*///?}
	}

	@Override
	public InteractionResult mobInteract(
		Player player,
		InteractionHand hand
	) {
		ItemStack itemStack = player.getItemInHand(hand);
		Item itemInHand = itemStack.getItem();
		boolean interactionResult = false;

		if (itemInHand == Items.TUFF) {
			interactionResult = this.tryToInteractMobWithTuff(player, itemStack);
		} else if (itemInHand instanceof DyeItem) {
			interactionResult = this.tryToInteractMobWithDye(player, itemStack);
		} else if (itemInHand instanceof HoneycombItem) {
			interactionResult = this.tryToInteractMobWithHoneycomb(player, itemStack);
		//? if >=26.3 {
		} else if (itemStack.is(ItemTags.AXES)) {
		//?} else {
		/*} else if (itemInHand instanceof AxeItem) {
		*///?}
			interactionResult = this.tryToInteractMobWithAxe(player, hand, itemStack);
		}

		if (!interactionResult) {
			interactionResult = this.tryToInteractMobWithItem(player, itemStack);
		}

		if (interactionResult) {
			this.gameEvent(GameEvent.ENTITY_INTERACT, this);
			return VersionedInteractionResult.success(this);
		}

		return super.mobInteract(player, hand);
	}

	private boolean tryToInteractMobWithTuff(
		Player player,
		ItemStack itemStack
	) {
		if (this.getHealth() >= this.getMaxHealth()) {
			return false;
		}

		if (this.level() instanceof ServerLevel serverLevel) {
			this.heal(TUFF_HEAL_AMOUNT);

			if (!player.getAbilities().instabuild) {
				itemStack.shrink(1);
			}

			this.playRepairSound();
		}

		return true;
	}

	private boolean tryToInteractMobWithDye(
		Player player,
		ItemStack itemStack
	) {
		//? if >= 26.1 {
		DyeColor dyeColor = itemStack.get(DataComponents.DYE);

		if(dyeColor == null) {
			return false;
		}
		//?} else {
		/*DyeColor dyeColor = ((DyeItem) itemStack.getItem()).getDyeColor();
		*///?}

		Color usedColor = TuffGolemEntity.Color.fromDyeColor(dyeColor);

		if (this.getColor() == usedColor) {
			return false;
		}

		if (this.level() instanceof ServerLevel serverLevel) {
			this.setColor(usedColor);

			if (!player.getAbilities().instabuild) {
				itemStack.shrink(1);
			}

			this.playSound(SoundEvents.DYE_USE, 1.0F, 1.0F);
		}

		return true;
	}

	private boolean tryToInteractMobWithHoneycomb(
		Player player,
		ItemStack itemStack
	) {
		if (this.isGlued()) {
			return false;
		}

		if (this.level() instanceof ServerLevel serverLevel) {
			this.setGlued(true);

			if (!player.getAbilities().instabuild) {
				itemStack.shrink(1);
			}

			this.playGlueOnSound();
			ParticleSpawner.spawnParticles(this, ParticleTypes.WAX_ON, 7, 1.0F);
		}

		return true;
	}

	private boolean tryToInteractMobWithAxe(
		Player player,
		InteractionHand hand,
		ItemStack itemStack
	) {
		if (!this.isGlued()) {
			return false;
		}

		if (this.level() instanceof ServerLevel serverLevel) {
			this.setGlued(false);

			this.playGlueOffSound();
			ParticleSpawner.spawnParticles(this, ParticleTypes.WAX_OFF, 7, 1.0F);

			if (player.getAbilities().instabuild) {
				//? if >= 1.21.1 {
				itemStack.hurtAndBreak(1, player, VersionedEntity.getEquipmentSlotForItem(hand));
				//?} else {
				/*var brokenItemSlot = VersionedEntity.getEquipmentSlotForItem(hand);
				itemStack.hurtAndBreak(1, player, item -> player.broadcastBreakEvent(brokenItemSlot));
				*///?}
			}
		}

		return true;
	}

	private boolean tryToInteractMobWithItem(
		Player player,
		ItemStack itemStack
	) {
		if (
			(
				this.getItemBySlot(EquipmentSlot.MAINHAND).getItem() == Items.AIR
				&& itemStack.getItem() == Items.AIR
			) || itemStack.getItem() instanceof SpawnEggItem
		) {
			return false;
		}

		if (this.level() instanceof ServerLevel serverLevel) {
			if (this.isInPoseTransition()) {
				return true;
			}

			MovementUtil.stopMovement(this);

			if (this.isHoldingItem()) {
				boolean wasSleeping = this.isInSleepingPose();

				if (!player.getAbilities().instabuild) {
					VersionedEntity.spawnAtLocation(this, this.getItemBySlot(EquipmentSlot.MAINHAND));
				}

				this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
				this.startStanding();

				if (wasSleeping) {
					this.playWakeSound();
				} else {
					this.playDropItemSound();
				}
			} else {
				ItemStack itemsStackToBeEquipped = itemStack.copy();

				if (!player.getAbilities().instabuild) {
					itemStack.shrink(1);
				}

				itemsStackToBeEquipped.setCount(1);

				this.setItemSlot(EquipmentSlot.MAINHAND, itemsStackToBeEquipped);
				this.startStandingWithItem();
				this.playHoldItemSound();
			}
		}

		return true;
	}

	public void setColor(TuffGolemEntity.Color color) {
		this.entityData.set(COLOR, color.getName());
	}

	public TuffGolemEntity.Color getColor() {
		return TuffGolemEntity.Color.fromName(this.entityData.get(COLOR));
	}

	public void setEntityPose(FriendsAndFoesEntityPose pose) {
		if (this.level().isClientSide()) {
			return;
		}

		this.setPrevEntityPose(this.getEntityPose());
		this.entityData.set(ENTITY_POSE, pose);
		this.poseAnimationTicks = this.getTransitionAnimationDuration();
	}

	public FriendsAndFoesEntityPose getEntityPose() {
		return this.entityData.get(ENTITY_POSE);
	}

	public boolean isInEntityPose(FriendsAndFoesEntityPose pose) {
		return this.getEntityPose() == pose;
	}

	public void setEntityPoseWithoutPrevPose(FriendsAndFoesEntityPose pose) {
		if (this.level().isClientSide()) {
			return;
		}

		this.entityData.set(ENTITY_POSE, pose);
	}

	public void setPrevEntityPose(FriendsAndFoesEntityPose pose) {
		if (this.level().isClientSide()) {
			return;
		}

		this.entityData.set(PREV_ENTITY_POSE, pose);
	}

	public FriendsAndFoesEntityPose getPrevEntityPose() {
		return this.entityData.get(PREV_ENTITY_POSE);
	}


	public boolean wasInEntityPose(FriendsAndFoesEntityPose pose) {
		return this.getPrevEntityPose() == pose;
	}

	public boolean isInStandingPose() {
		return
			this.isInEntityPose(FriendsAndFoesEntityPose.STANDING)
			|| this.isInEntityPose(FriendsAndFoesEntityPose.STANDING_WITH_ITEM);
	}

	public boolean isInSleepingPose() {
		return
			this.isInEntityPose(FriendsAndFoesEntityPose.SLEEPING)
			|| this.isInEntityPose(FriendsAndFoesEntityPose.SLEEPING_WITH_ITEM);
	}

	public boolean isInHoldingItemPose() {
		return
			this.isInEntityPose(FriendsAndFoesEntityPose.STANDING_WITH_ITEM)
			|| this.isInEntityPose(FriendsAndFoesEntityPose.SLEEPING_WITH_ITEM);
	}

	public void setGlued(boolean isGlued) {
		entityData.set(IS_GLUED, isGlued);
	}

	public boolean isGlued() {
		return entityData.get(IS_GLUED);
	}

	public Home getNewHome() {
		return new Home(this.position().x(), this.position().y(), this.position().z(), this.yBodyRot);
	}

	public void setHome(Home home) {
		this.home = home;
	}

	public Home getHome() {
		return this.home;
	}

	public Vec3 getHomePos() {
		var home = this.getHome();

		return new Vec3(
			home.x,
			home.y,
			home.z
		);
	}

	public float getHomeYaw() {
		return this.getHome().yaw;
	}

	public boolean isAtHomePos() {
		return this.distanceToSqr(this.getHomePos()) < 0.1D;
	}

	public boolean isCloseToHomePos(float distance) {
		return this.distanceToSqr(this.getHomePos()) < distance;
	}

	public boolean isAtHomeYaw() {
		return this.yRotO == this.getHomeYaw()
			   && this.getYRot() == this.getHomeYaw()
			   && this.yBodyRotO == this.getHomeYaw()
			   && this.getVisualRotationYInDegrees() == this.getHomeYaw()
			   && this.yHeadRotO == this.getHomeYaw()
			   && this.getYHeadRot() == this.getHomeYaw();
	}

	public boolean isAtHome() {
		return this.isAtHomePos() && this.isAtHomeYaw();
	}

	public boolean isHoldingItem() {
		return this.getItemBySlot(EquipmentSlot.MAINHAND).getItem() != Items.AIR;
	}

	public boolean isShowingItem() {
		return this.isHoldingItem() && this.isInHoldingItemPose();
	}

	public boolean isInPoseTransition() {
		return this.poseAnimationTicks > 0;
	}

	public boolean isNotImmobilized() {
		return this.isInPoseTransition() == false
			   && this.inactiveTicksAfterSpawn == 0
			   && this.isGlued() == false
			   && this.isInSleepingPose() == false;
	}

	public void startSleeping() {
		if (this.isInEntityPose(FriendsAndFoesEntityPose.SLEEPING)) {
			return;
		}

		this.playSleepSound();
		this.setEntityPose(FriendsAndFoesEntityPose.SLEEPING);
	}

	public void startSleepingWithItem() {
		if (this.isInEntityPose(FriendsAndFoesEntityPose.SLEEPING_WITH_ITEM)) {
			return;
		}

		this.playSleepSound();
		this.setEntityPose(FriendsAndFoesEntityPose.SLEEPING_WITH_ITEM);
	}

	public void startStanding() {
		if (this.isInEntityPose(FriendsAndFoesEntityPose.STANDING)) {
			return;
		}

		this.setEntityPose(FriendsAndFoesEntityPose.STANDING);
	}

	public void startStandingWithItem() {
		if (this.isInEntityPose(FriendsAndFoesEntityPose.STANDING_WITH_ITEM)) {
			return;
		}

		this.setEntityPose(FriendsAndFoesEntityPose.STANDING_WITH_ITEM);
	}

	@Override
	public void tick() {
		if (!this.level().isClientSide() && !FriendsAndFoes.getConfig().enableTuffGolem) {
			this.discard();
		}

		if (!this.level().isClientSide() && this.inactiveTicksAfterSpawn > 0) {
			this.inactiveTicksAfterSpawn--;
		}

		if (!this.level().isClientSide() && this.poseAnimationTicks > 0) {
			this.poseAnimationTicks--;
		}

		this.updateEntityPoseByHeldItem();

		super.tick();
	}

	private void updateEntityPoseByHeldItem() {
		if (this.level().isClientSide()) {
			return;
		}

		if (this.isHoldingItem() == this.isInHoldingItemPose()) {
			return;
		}

		if (this.isHoldingItem()) {
			if (this.isInSleepingPose()) {
				this.setEntityPose(FriendsAndFoesEntityPose.SLEEPING_WITH_ITEM);
			} else {
				this.setEntityPose(FriendsAndFoesEntityPose.STANDING_WITH_ITEM);
			}
		} else if (this.isInSleepingPose()) {
			this.setEntityPose(FriendsAndFoesEntityPose.SLEEPING);
		} else {
			this.setEntityPose(FriendsAndFoesEntityPose.STANDING);
		}
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> dataAccessor) {
		if (PREV_ENTITY_POSE.equals(dataAccessor) || ENTITY_POSE.equals(dataAccessor)) {
			this.setupAnimationStates();
		}

		super.onSyncedDataUpdated(dataAccessor);
	}

	private void setupAnimationStates() {
		this.showItemAnimationState.stop();
		this.hideItemAnimationState.stop();
		this.sleepAnimationState.stop();
		this.sleepWithItemAnimationState.stop();
		this.wakeAnimationState.stop();
		this.wakeWithItemAnimationState.stop();
		this.wakeAndShowItemAnimationState.stop();
		this.wakeAndHideItemAnimationState.stop();

		AnimationState animationState = this.getTransitionAnimationState();
		int animationStartTick = this.tickCount;

		if (animationState == null || this.firstTick) {
			animationState = this.getPoseAnimationState();
			animationStartTick = this.tickCount - WAKE_AND_ITEM_ANIMATION_DURATION * 2;
		}

		if (animationState != null) {
			animationState.start(animationStartTick);
		}
	}

	@Nullable
	private AnimationState getTransitionAnimationState() {
		AnimationState animationState = null;

		if (this.wasInEntityPose(FriendsAndFoesEntityPose.STANDING)) {
			if (this.isInEntityPose(FriendsAndFoesEntityPose.STANDING_WITH_ITEM)) {
				animationState = this.showItemAnimationState;
			} else if (this.isInEntityPose(FriendsAndFoesEntityPose.SLEEPING)) {
				animationState = this.sleepAnimationState;
			}
		} else if (this.wasInEntityPose(FriendsAndFoesEntityPose.STANDING_WITH_ITEM)) {
			if (this.isInEntityPose(FriendsAndFoesEntityPose.STANDING)) {
				animationState = this.hideItemAnimationState;
			} else if (this.isInEntityPose(FriendsAndFoesEntityPose.SLEEPING_WITH_ITEM)) {
				animationState = this.sleepWithItemAnimationState;
			}
		} else if (this.wasInEntityPose(FriendsAndFoesEntityPose.SLEEPING)) {
			if (this.isInEntityPose(FriendsAndFoesEntityPose.STANDING)) {
				animationState = this.wakeAnimationState;
			} else if (this.isInEntityPose(FriendsAndFoesEntityPose.STANDING_WITH_ITEM)) {
				animationState = this.wakeAndShowItemAnimationState;
			}
		} else if (this.wasInEntityPose(FriendsAndFoesEntityPose.SLEEPING_WITH_ITEM)) {
			if (this.isInEntityPose(FriendsAndFoesEntityPose.STANDING_WITH_ITEM)) {
				animationState = this.wakeWithItemAnimationState;
			} else if (this.isInEntityPose(FriendsAndFoesEntityPose.STANDING)) {
				animationState = this.wakeAndHideItemAnimationState;
			}
		}

		return animationState;
	}

	@Nullable
	private AnimationState getPoseAnimationState() {
		AnimationState animationState = null;

		if (this.isInEntityPose(FriendsAndFoesEntityPose.STANDING_WITH_ITEM)) {
			animationState = this.showItemAnimationState;
		} else if (this.isInEntityPose(FriendsAndFoesEntityPose.SLEEPING)) {
			animationState = this.sleepAnimationState;
		} else if (this.isInEntityPose(FriendsAndFoesEntityPose.SLEEPING_WITH_ITEM)) {
			animationState = this.sleepWithItemAnimationState;
		}

		return animationState;
	}

	private int getTransitionAnimationDuration() {
		AnimationState animationState = this.getTransitionAnimationState();

		if (animationState == null) {
			return 0;
		}

		if (
			animationState == this.showItemAnimationState
			|| animationState == this.hideItemAnimationState
		) {
			return ITEM_ANIMATION_DURATION;
		}

		if (
			animationState == this.wakeAndShowItemAnimationState
			|| animationState == this.wakeAndHideItemAnimationState
		) {
			return WAKE_AND_ITEM_ANIMATION_DURATION;
		}

		return SLEEP_ANIMATION_DURATION;
	}

	@Override
	public boolean isPushable() {
		return !this.isSleeping();
	}

	@Override
	/*? if >=1.21.3 {*/
	public boolean hurtServer(ServerLevel level, DamageSource damageSource, float amount)
	/*?} else {*/
	/*public boolean hurt(DamageSource damageSource, float amount)
	*//*?}*/
	{
		//? if <1.21.3 {
		/*var level = this.level();
		*///?}

		Entity attacker = damageSource.getEntity();

		if (
			attacker instanceof LightningBolt
			|| damageSource == this.damageSources().sweetBerryBush()
		) {
			return false;
		}

		if (
			!this.level().isClientSide()
			&& this.isInSleepingPose()
		) {
			if (this.isHoldingItem()) {
				this.startStandingWithItem();
			} else {
				this.startStanding();
			}

			this.playWakeSound();
		}

		/*? if >=1.21.3 {*/
		return super.hurtServer(level, damageSource, amount);
		/*?} else {*/
		/*return super.hurt(damageSource, amount);
		*//*?}*/
	}

	@Override
	//? if >= 1.21.1 {
	public boolean canBeLeashed()
	//?} else {
	/*public boolean canBeLeashed(Player player)
	*///?}
	{
		//? if >= 1.21.1 {
		return super.canBeLeashed() && this.isInSleepingPose() == false;
		//?} else {
		/*return super.canBeLeashed(player) && this.isInSleepingPose() == false;
		*///?}
	}

	@Override
	public Vec3 getLeashOffset() {
		return new Vec3(0.0D, this.getEyeHeight() * 0.45D, 0.0D);
	}

	@Override
	public float getSpeed() {
		return this.isHoldingItem() ? MOVEMENT_SPEED_WITH_ITEM:MOVEMENT_SPEED;
	}

	@Override
	//? if >= 1.21.1 {
	protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit)
	//?} else {
	/*protected void dropCustomDeathLoot(DamageSource damageSource, int lootingMultiplier, boolean recentlyHit)
	*///?}
	{
		//? if >= 1.21.1 {
		super.dropCustomDeathLoot(level, damageSource, recentlyHit);
		//?} else {
		/*super.dropCustomDeathLoot(damageSource, lootingMultiplier, recentlyHit);
		*///?}

		if (this.isHoldingItem()) {
			VersionedEntity.spawnAtLocation(this, this.getItemBySlot(EquipmentSlot.MAINHAND));
			this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
		}
	}

	public float getMovementSpeedModifier() {
		if (this.isHoldingItem()) {
			return MOVEMENT_SPEED_WITH_ITEM / MOVEMENT_SPEED;
		}

		return MOVEMENT_SPEED_WITHOUT_ITEM;
	}

	@Override
	protected int decreaseAirSupply(int air) {
		return air;
	}

	public void setSpawnYaw(float yaw) {
		this.yRotO = yaw;
		this.setYRot(yaw);
		this.yBodyRotO = yaw;
		this.setYBodyRot(yaw);
		this.yHeadRotO = yaw;
		this.setYHeadRot(yaw);
	}

	public enum Color
	{
		RED("red"),
		BLACK("black"),
		BLUE("blue"),
		BROWN("brown"),
		CYAN("cyan"),
		GRAY("gray"),
		GREEN("green"),
		LIGHT_BLUE("light_blue"),
		LIGHT_GRAY("light_gray"),
		LIME("lime"),
		MAGENTA("magenta"),
		ORANGE("orange"),
		PINK("pink"),
		PURPLE("purple"),
		WHITE("white"),
		YELLOW("yellow");

		private final String name;

		Color(String name) {
			this.name = name;
		}

		public String getName() {
			return this.name;
		}

		private static TuffGolemEntity.Color fromName(String name) {
			TuffGolemEntity.Color[] colors = values();

			for (TuffGolemEntity.Color color : colors) {
				if (color.name.equals(name)) {
					return color;
				}
			}

			return RED;
		}

		public static TuffGolemEntity.Color fromDyeColor(DyeColor dyeColor) {
			return switch (dyeColor) {
				case BLACK -> Color.BLACK;
				case BLUE -> Color.BLUE;
				case BROWN -> Color.BROWN;
				case CYAN -> Color.CYAN;
				case GRAY -> Color.GRAY;
				case GREEN -> Color.GREEN;
				case LIGHT_BLUE -> Color.LIGHT_BLUE;
				case LIGHT_GRAY -> Color.LIGHT_GRAY;
				case LIME -> Color.LIME;
				case MAGENTA -> Color.MAGENTA;
				case ORANGE -> Color.ORANGE;
				case PINK -> Color.PINK;
				case PURPLE -> Color.PURPLE;
				case WHITE -> Color.WHITE;
				case YELLOW -> Color.YELLOW;
				default -> Color.RED;
			};
		}

		public static TuffGolemEntity.Color fromWool(Block block) {
			//? if >= 26.2 {
			AtomicReference<Color> color = new AtomicReference<>(Color.RED);

			ColorCollection.zipApply(
				Blocks.WOOL,
				ColorCollection.VALUES,
				(woolBlock, dyeColor) -> {
					if (block == woolBlock) {
						color.set(Color.valueOf(dyeColor.name()));
					}
				}
			);

			return color.get();
			//?} else {
			/*if (block == Blocks.BLACK_WOOL) {
				return Color.BLACK;
			} else if (block == Blocks.BLUE_WOOL) {
				return Color.BLUE;
			} else if (block == Blocks.BROWN_WOOL) {
				return Color.BROWN;
			} else if (block == Blocks.CYAN_WOOL) {
				return Color.CYAN;
			} else if (block == Blocks.GRAY_WOOL) {
				return Color.GRAY;
			} else if (block == Blocks.GREEN_WOOL) {
				return Color.GREEN;
			} else if (block == Blocks.LIGHT_BLUE_WOOL) {
				return Color.LIGHT_BLUE;
			} else if (block == Blocks.LIGHT_GRAY_WOOL) {
				return Color.LIGHT_GRAY;
			} else if (block == Blocks.LIME_WOOL) {
				return Color.LIME;
			} else if (block == Blocks.MAGENTA_WOOL) {
				return Color.MAGENTA;
			} else if (block == Blocks.ORANGE_WOOL) {
				return Color.ORANGE;
			} else if (block == Blocks.PINK_WOOL) {
				return Color.PINK;
			} else if (block == Blocks.PURPLE_WOOL) {
				return Color.PURPLE;
			} else if (block == Blocks.WHITE_WOOL) {
				return Color.WHITE;
			} else if (block == Blocks.YELLOW_WOOL) {
				return Color.YELLOW;
			}

			return Color.RED;
			*///?}
		}
	}

	public record Home(
		double x,
		double y,
		double z,
		float yaw
	) {
		public static final Codec<TuffGolemEntity.Home> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.DOUBLE.fieldOf("x").forGetter(TuffGolemEntity.Home::x),
			Codec.DOUBLE.fieldOf("y").forGetter(TuffGolemEntity.Home::y),
			Codec.DOUBLE.fieldOf("z").forGetter(TuffGolemEntity.Home::z),
			Codec.FLOAT.fieldOf("yaw").forGetter(TuffGolemEntity.Home::yaw)
		).apply(instance, TuffGolemEntity.Home::new));
	}
}
