package com.faboslav.friendsandfoes.common.platform;

import java.util.ServiceLoader;

public final class PlatformHooks
{
	public static final RegistryPlatform REGISTRY_PLATFORM = load(RegistryPlatform.class);
	public static final PlatformCompat PLATFORM_COMPAT = load(PlatformCompat.class);
	public static final PlatformHelper PLATFORM_HELPER = load(PlatformHelper.class);
	public static final ProcessorTypes PROCESSOR_TYPES = load(ProcessorTypes.class);
	public static final BiomeModifications BIOME_MODIFICATIONS = load(BiomeModifications.class);
	public static final EntitySerializers ENTITY_SERIALIZERS = load(EntitySerializers.class);
	public static final NetworkPlatform NETWORK_PLATFORM = load(NetworkPlatform.class);

	public static <T> T load(Class<T> service) {
		T loadedService = ServiceLoader.load(service)
			.findFirst()
			.orElseThrow(() -> new NullPointerException("No implementation found for " + service.getName()));
		return loadedService;
	}
}
