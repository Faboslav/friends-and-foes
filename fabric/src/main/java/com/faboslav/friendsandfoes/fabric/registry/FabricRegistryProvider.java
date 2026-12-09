package com.faboslav.friendsandfoes.fabric.registry;

import com.faboslav.friendsandfoes.common.registry.RegistryEntries;
import com.faboslav.friendsandfoes.common.registry.RegistryEntry;
import com.faboslav.friendsandfoes.common.registry.RegistryProvider;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;

import java.util.Collection;
import java.util.function.Supplier;

//? if >= 1.21.1 {
import com.faboslav.friendsandfoes.common.registry.HolderRegistryEntry;
//?}

public final class FabricRegistryProvider<T> implements RegistryProvider<T>
{
	private final RegistryEntries<T> entries = new RegistryEntries<>();
	private final Registry<T> registry;
	private final String namespace;

	public FabricRegistryProvider(Registry<T> registry, String namespace) {
		this.registry = registry;
		this.namespace = namespace;
	}

	@Override
	public <I extends T> RegistryEntry<I> register(String id, Supplier<I> supplier) {
		return this.entries.add(FabricRegistryEntry.of(this.registry, this.createId(id), supplier));
	}

	//? if >= 1.21.1 {
	@Override
	public HolderRegistryEntry<T> registerHolder(String id, Supplier<T> supplier) {
		return this.entries.add(FabricHolderRegistryEntry.of(this.registry, this.createId(id), supplier));
	}
	//?}

	@Override
	public Collection<RegistryEntry<T>> getEntries() {
		return this.entries.getEntries();
	}

	@Override
	public void init() {
	}

	private Identifier createId(String id) {
		//? if >= 1.21 {
		return Identifier.fromNamespaceAndPath(this.namespace, id);
		//?} else {
		/*return new Identifier(this.namespace, id);
		*///?}
	}
}
