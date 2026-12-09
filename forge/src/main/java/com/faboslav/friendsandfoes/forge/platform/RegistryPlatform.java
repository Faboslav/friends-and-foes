package com.faboslav.friendsandfoes.forge.platform;

import com.faboslav.friendsandfoes.common.registry.RegistryProvider;
import com.faboslav.friendsandfoes.forge.registry.ForgeRegistryProvider;
import net.minecraft.core.Registry;

public final class RegistryPlatform implements com.faboslav.friendsandfoes.common.platform.RegistryPlatform
{
	@Override
	public <T> RegistryProvider<T> create(Registry<T> registry, String namespace) {
		return new ForgeRegistryProvider<>(registry, namespace);
	}
}
