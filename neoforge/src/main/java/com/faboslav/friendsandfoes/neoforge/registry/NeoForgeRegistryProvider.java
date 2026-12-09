package com.faboslav.friendsandfoes.neoforge.registry;

import com.faboslav.friendsandfoes.common.registry.HolderRegistryEntry;
import com.faboslav.friendsandfoes.common.registry.RegistryEntries;
import com.faboslav.friendsandfoes.common.registry.RegistryEntry;
import com.faboslav.friendsandfoes.common.registry.RegistryProvider;
import net.minecraft.core.Registry;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Collection;
import java.util.function.Supplier;

public final class NeoForgeRegistryProvider<T> implements RegistryProvider<T>
{
	private final RegistryEntries<T> entries = new RegistryEntries<>();
	private final DeferredRegister<T> register;

	public NeoForgeRegistryProvider(Registry<T> registry, String namespace) {
		this.register = DeferredRegister.create(registry.key(), namespace);
	}

	@Override
	public <I extends T> RegistryEntry<I> register(String id, Supplier<I> supplier) {
		return this.entries.add(new NeoForgeRegistryEntry<>(this.register.register(id, supplier)));
	}

	@Override
	public HolderRegistryEntry<T> registerHolder(String id, Supplier<T> supplier) {
		return this.entries.add(new NeoForgeHolderRegistryEntry<>(this.register.register(id, supplier)));
	}

	@Override
	public Collection<RegistryEntry<T>> getEntries() {
		return this.entries.getEntries();
	}

	@Override
	public void init() {
		this.register.register(ModLoadingContext.get().getActiveContainer().getEventBus());
	}
}
