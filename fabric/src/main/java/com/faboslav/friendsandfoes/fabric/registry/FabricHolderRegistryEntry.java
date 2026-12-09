package com.faboslav.friendsandfoes.fabric.registry;

import com.faboslav.friendsandfoes.common.registry.HolderRegistryEntry;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;

import java.util.function.Supplier;

public final class FabricHolderRegistryEntry<T> implements HolderRegistryEntry<T>
{
	private final Identifier id;
	private final Holder<T> holder;

	private FabricHolderRegistryEntry(Identifier id, Holder<T> holder) {
		this.id = id;
		this.holder = holder;
	}

	public static <T> FabricHolderRegistryEntry<T> of(Registry<T> registry, Identifier id, Supplier<T> supplier) {
		return new FabricHolderRegistryEntry<>(id, Registry.registerForHolder(registry, id, supplier.get()));
	}

	@Override
	public Holder<T> holder() {
		return this.holder;
	}

	@Override
	public Identifier getId() {
		return this.id;
	}
}
