package com.faboslav.friendsandfoes.common.registry;

import net.minecraft.resources.Identifier;

import java.util.function.Supplier;

/**
 * Registry related is code based on The Bumblezone/Resourceful Lib mods with permissions from the authors
 *
 * @author TelepathicGrunt
 * <a href="https://github.com/TelepathicGrunt/Bumblezone">https://github.com/TelepathicGrunt/Bumblezone</a>
 * @author ThatGravyBoat
 * <a href="https://github.com/Team-Resourceful/ResourcefulLib">https://github.com/Team-Resourceful/ResourcefulLib</a>
 */
public interface RegistryEntry<T> extends Supplier<T>
{
	@Override
	T get();

	Identifier getId();
}
