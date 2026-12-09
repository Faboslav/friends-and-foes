package com.faboslav.friendsandfoes.neoforge.registry;

import com.faboslav.friendsandfoes.common.registry.RegistryEntry;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class NeoForgeRegistryEntry<R, T extends R> implements RegistryEntry<T>
{
	private final DeferredHolder<R, T> holder;

	public NeoForgeRegistryEntry(DeferredHolder<R, T> holder) {
		this.holder = holder;
	}

	@Override
	public T get() {
		return this.holder.get();
	}

	@Override
	public Identifier getId() {
		return this.holder.getId();
	}
}
