package com.faboslav.friendsandfoes.common.mixin;

import com.faboslav.friendsandfoes.common.entity.WildfireEntity;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;

//? if >= 26.4 {
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableBallProjectile;
//?} else {
/*import com.faboslav.friendsandfoes.common.versions.VersionedEntity;
import net.minecraft.world.entity.Entity;
*///?}

@Mixin(Snowball.class)
//? if >= 26.4 {
public abstract class SnowballEntityMixin extends ThrowableBallProjectile
//?} else {
/*public abstract class SnowballEntityMixin extends ThrowableItemProjectile
*///?}
{
	public SnowballEntityMixin(EntityType<? extends ThrowableItemProjectile> entityType, Level world) {
		super(entityType, world);
	}

	//? if >= 26.4 {
	@WrapMethod(
		method = "getDamage"
	)
	private int friendsandfoes$snowballDamage(
		EntityHitResult result,
		Operation<Integer> original
	) {
		int damage = original.call(result);

		return result.getEntity() instanceof WildfireEntity ? 3:damage;
	}
	//?} else {
	/*@WrapMethod(
		method = "onHitEntity"
	)
	private void friendsandfoes$snowballDamage(
		EntityHitResult result,
		Operation<Void> original
	) {
		original.call(result);

		Entity entity = result.getEntity();
		int i = entity instanceof WildfireEntity ? 3:0;
		VersionedEntity.hurt(entity, this.damageSources().thrown(this, this.getOwner()), (float) i);
	}
	*///?}
}
