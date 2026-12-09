package com.faboslav.friendsandfoes.common.registry;

import com.faboslav.friendsandfoes.common.platform.PlatformHooks;
import net.minecraft.core.Registry;

/**
 * Registry related is code based on The Bumblezone/Resourceful Lib mods with permissions from the authors
 *
 * @author TelepathicGrunt
 * <a href="https://github.com/TelepathicGrunt/Bumblezone">https://github.com/TelepathicGrunt/Bumblezone</a>
 * @author ThatGravyBoat
 * <a href="https://github.com/Team-Resourceful/ResourcefulLib">https://github.com/Team-Resourceful/ResourcefulLib</a>
 */
public final class RegistryProviders
{
	public static <T> RegistryProvider<T> create(Registry<T> registry, String namespace) {
		return PlatformHooks.REGISTRY_PLATFORM.create(registry, namespace);
	}

	private RegistryProviders() {
	}
}
