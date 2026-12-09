package com.faboslav.friendsandfoes.forge.registry;

import com.faboslav.friendsandfoes.common.registry.RegistryEntries;
import com.faboslav.friendsandfoes.common.registry.RegistryEntry;
import com.faboslav.friendsandfoes.common.registry.RegistryProvider;
import net.minecraft.core.Registry;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;

import java.util.Collection;
import java.util.function.Supplier;

public final class ForgeRegistryProvider<T> implements RegistryProvider<T>
{
	private final RegistryEntries<T> entries = new RegistryEntries<>();
	private final DeferredRegister<T> register;

	public ForgeRegistryProvider(Registry<T> registry, String namespace) {
		this.register = DeferredRegister.create(registry.key(), namespace);
	}

	@Override
	public <I extends T> RegistryEntry<I> register(String id, Supplier<I> supplier) {
		return this.entries.add(new ForgeRegistryEntry<>(this.register.register(id, supplier)));
	}

	@Override
	public Collection<RegistryEntry<T>> getEntries() {
		return this.entries.getEntries();
	}

	@Override
	public void init() {
		this.register.register(FMLJavaModLoadingContext.get().getModEventBus());
	}
}
