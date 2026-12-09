package com.faboslav.friendsandfoes.neoforge;

import com.faboslav.friendsandfoes.common.FriendsAndFoesClient;
import com.faboslav.friendsandfoes.common.events.client.RegisterEntityLayersEvent;
import com.faboslav.friendsandfoes.common.events.client.RegisterEntityRenderersEvent;
import com.faboslav.friendsandfoes.common.events.client.RegisterParticlesEvent;
import com.faboslav.friendsandfoes.common.events.lifecycle.ClientSetupEvent;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

//? if >= 26.4 {
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.registries.RegisterEvent;
//?} else {
/*import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
*///?}

//? if <= 1.21.11 {
/*import com.faboslav.friendsandfoes.common.events.client.RegisterRenderLayersEvent;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
*///?}

import java.util.function.Function;

@SuppressWarnings({"deprecation", "unchecked"})
public final class FriendsAndFoesNeoForgeClient
{
	public static void init(IEventBus modEventBus, IEventBus eventBus) {
		FriendsAndFoesClient.init();

		modEventBus.addListener(FriendsAndFoesNeoForgeClient::onClientSetup);
		modEventBus.addListener(FriendsAndFoesNeoForgeClient::onRegisterParticles);
		modEventBus.addListener(FriendsAndFoesNeoForgeClient::onRegisterEntityRenderers);
		modEventBus.addListener(FriendsAndFoesNeoForgeClient::onRegisterEntityLayers);
	}

	public static void onClientSetup(final FMLClientSetupEvent event) {
		ClientSetupEvent.EVENT.invoke(new ClientSetupEvent(Runnable::run));
		//? if <= 1.21.11 {
		/*RegisterRenderLayersEvent.EVENT.invoke(new RegisterRenderLayersEvent(ItemBlockRenderTypes::setRenderLayer, ItemBlockRenderTypes::setRenderLayer));
		*///?}

		event.enqueueWork(() -> {
			if (!ModList.get().isLoaded("yet_another_config_lib_v3")) {
				return;
			}

			ModLoadingContext.get().registerExtensionPoint(IConfigScreenFactory.class, () -> (client, screen) -> {
				return FriendsAndFoesClient.getConfigScreen(screen);
			});
		});
	}

	//? if >= 26.4 {
	private static void onRegisterEntityRenderers(RegisterEvent event) {
		event.register(ClientRegistries.ENTITY_RENDERER, helper -> {
			RegisterEntityRenderersEvent.EVENT.invoke(new RegisterEntityRenderersEvent(FriendsAndFoesNeoForgeClient.registerEntityRenderer(helper)));
		});
	}

	private static RegisterEntityRenderersEvent.Registrar registerEntityRenderer(
		RegisterEvent.RegisterHelper<EntityRendererProvider<?>> helper
	) {
		return new RegisterEntityRenderersEvent.Registrar()
		{
			@Override
			public <T extends Entity> void register(
				EntityType<? extends T> type,
				EntityRendererProvider<T> factory
			) {
				helper.register(BuiltInRegistries.ENTITY_TYPE.getKey(type), factory);
			}
		};
	}
	//?} else {
	/*private static void onRegisterEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
		RegisterEntityRenderersEvent.EVENT.invoke(new RegisterEntityRenderersEvent(event::registerEntityRenderer));
	}
	*///?}

	private static void onRegisterEntityLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
		RegisterEntityLayersEvent.EVENT.invoke(new RegisterEntityLayersEvent(event::registerLayerDefinition));
	}

	//? if >= 26.4 {
	private static void onRegisterParticles(RegisterEvent event) {
		event.register(ClientRegistries.PARTICLE_PROVIDER, helper -> {
			RegisterParticlesEvent.EVENT.invoke(new RegisterParticlesEvent(FriendsAndFoesNeoForgeClient.registerParticle(helper)));
		});
	}

	private static RegisterParticlesEvent.Registrar registerParticle(
		RegisterEvent.RegisterHelper<ParticleProvider<?>> helper
	) {
		return new RegisterParticlesEvent.Registrar()
		{
			@Override
			public <T extends ParticleOptions> void register(
				ParticleType<T> type,
				Function<SpriteSet, ParticleProvider<T>> registration
			) {
				helper.register(
					BuiltInRegistries.PARTICLE_TYPE.getKey(type),
					ParticleResources.instantiateSpriteParticleRegistration(type, registration::apply)
				);
			}
		};
	}
	//?} else {
	/*private static void onRegisterParticles(RegisterParticleProvidersEvent event) {
		RegisterParticlesEvent.EVENT.invoke(new RegisterParticlesEvent(FriendsAndFoesNeoForgeClient.registerParticle(event)));
	}

	private static RegisterParticlesEvent.Registrar registerParticle(RegisterParticleProvidersEvent event) {
		return new RegisterParticlesEvent.Registrar()
		{
			@Override
			public <T extends ParticleOptions> void register(
				ParticleType<T> type,
				Function<SpriteSet, ParticleProvider<T>> registration
			) {
				event.registerSpriteSet(type, registration::apply);
			}
		};
	}
	*///?}
}
