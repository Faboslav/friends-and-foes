package com.faboslav.friendsandfoes.fabric;

import com.faboslav.friendsandfoes.common.FriendsAndFoesClient;
import com.faboslav.friendsandfoes.common.events.client.RegisterEntityLayersEvent;
import com.faboslav.friendsandfoes.common.events.client.RegisterEntityRenderersEvent;
import com.faboslav.friendsandfoes.common.events.lifecycle.ClientSetupEvent;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;

//? if >= 26.4 {
import com.faboslav.friendsandfoes.common.events.client.RegisterParticlesEvent;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import java.util.function.Function;
//?} else {
/*import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
*///?}

//? if <= 1.21.11 {
/*import com.faboslav.friendsandfoes.common.events.client.RegisterRenderLayersEvent;
//? if >=1.21.6 {
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
//?} else {
/^import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
^///?}
*///?}

@SuppressWarnings({"deprecation", "unchecked"})
public final class FriendsAndFoesFabricClient implements ClientModInitializer
{
	@Override
	@Environment(EnvType.CLIENT)
	public void onInitializeClient() {
		FriendsAndFoesClient.init();
		this.initEvents();
	}

	private void initEvents() {
		ClientSetupEvent.EVENT.invoke(new ClientSetupEvent(Runnable::run));
		//? if >= 26.4 {
		RegisterParticlesEvent.EVENT.invoke(new RegisterParticlesEvent(FriendsAndFoesFabricClient::registerParticle));
		RegisterEntityRenderersEvent.EVENT.invoke(new RegisterEntityRenderersEvent(FriendsAndFoesFabricClient::registerEntityRenderer));
		//?} else {
		/*RegisterEntityRenderersEvent.EVENT.invoke(new RegisterEntityRenderersEvent(EntityRendererRegistry::register));
		*///?}
		RegisterEntityLayersEvent.EVENT.invoke(new RegisterEntityLayersEvent((type, supplier) -> ModelLayerRegistry.registerModelLayer(type, supplier::get)));

		//? if <= 1.21.11 {
		/*//? if >=1.21.6 {
		RegisterRenderLayersEvent.EVENT.invoke(new RegisterRenderLayersEvent(BlockRenderLayerMap::putFluid, BlockRenderLayerMap::putBlock));
		//?} else {
		/^RegisterRenderLayersEvent.EVENT.invoke(new RegisterRenderLayersEvent(BlockRenderLayerMap.INSTANCE::putFluid, BlockRenderLayerMap.INSTANCE::putBlock));
		^///?}
		*///?}
	}

	//? if >= 26.4 {
	private static <T extends ParticleOptions> void registerParticle(
		ParticleType<T> type,
		Function<SpriteSet, ParticleProvider<T>> registration
	) {
		ParticleProviderRegistry.getInstance().register(type, registration::apply);
	}

	private static <T extends Entity> void registerEntityRenderer(
		EntityType<? extends T> type,
		EntityRendererProvider<T> factory
	) {
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, type, factory);
	}
	//?}
}

