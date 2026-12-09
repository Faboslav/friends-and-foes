package com.faboslav.friendsandfoes.common.init;

import com.faboslav.friendsandfoes.common.FriendsAndFoes;
import com.faboslav.friendsandfoes.common.registry.RegistryEntry;
import com.faboslav.friendsandfoes.common.registry.RegistryProvider;
import com.faboslav.friendsandfoes.common.registry.RegistryProviders;
import com.faboslav.friendsandfoes.common.world.structures.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.structure.StructureType;

public final class FriendsAndFoesStructureTypes
{
	public static final RegistryProvider<StructureType<?>> STRUCTURE_TYPES = RegistryProviders.create(BuiltInRegistries.STRUCTURE_TYPE, FriendsAndFoes.MOD_ID);

	public static final RegistryEntry<StructureType<CitadelStructure>> CITADEL_STRUCTURE = STRUCTURE_TYPES.register("citadel_structure", () -> () -> CitadelStructure.CODEC);
	public static final RegistryEntry<StructureType<IceologerCabinStructure>> ICEOLOGER_CABIN_STRUCTURE = STRUCTURE_TYPES.register("iceologer_cabin_structure", () -> () -> IceologerCabinStructure.CODEC);
	public static final RegistryEntry<StructureType<IllusionerShackStructure>> ILLUSIONER_SHACK_STRUCTURE = STRUCTURE_TYPES.register("illusioner_shack_structure", () -> () -> IllusionerShackStructure.CODEC);
	public static final RegistryEntry<StructureType<IllusionerTrainingGroundsStructure>> ILLUSIONER_TRAINING_GROUNDS_STRUCTURE = STRUCTURE_TYPES.register("illusioner_training_grounds_structure", () -> () -> IllusionerTrainingGroundsStructure.CODEC);

	private FriendsAndFoesStructureTypes() {
	}
}
