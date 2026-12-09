package com.faboslav.friendsandfoes.common.platform;

import com.faboslav.friendsandfoes.common.registry.RegistryProvider;
import net.minecraft.core.Registry;

public interface RegistryPlatform
{
	<T> RegistryProvider<T> create(Registry<T> registry, String namespace);
}
