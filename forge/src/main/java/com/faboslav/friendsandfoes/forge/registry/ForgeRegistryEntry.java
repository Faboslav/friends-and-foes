package com.faboslav.friendsandfoes.forge.registry;

import com.faboslav.friendsandfoes.common.registry.RegistryEntry;
import net.minecraft.resources.Identifier;
import net.minecraftforge.registries.RegistryObject;

public final class ForgeRegistryEntry<T> implements RegistryEntry<T>
{
	private final RegistryObject<T> object;

	public ForgeRegistryEntry(RegistryObject<T> object) {
		this.object = object;
	}

	@Override
	public T get() {
		return this.object.get();
	}

	@Override
	public Identifier getId() {
		return this.object.getId();
	}
}
