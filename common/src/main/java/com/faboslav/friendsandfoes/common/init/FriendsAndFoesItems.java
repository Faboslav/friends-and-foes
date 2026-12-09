package com.faboslav.friendsandfoes.common.init;

import com.faboslav.friendsandfoes.common.FriendsAndFoes;
import com.faboslav.friendsandfoes.common.item.TotemItem;
import com.faboslav.friendsandfoes.common.platform.PlatformHooks;
import com.faboslav.friendsandfoes.common.registry.RegistryEntry;
import com.faboslav.friendsandfoes.common.registry.RegistryProvider;
import com.faboslav.friendsandfoes.common.registry.RegistryProviders;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;

//? if >= 26.4 {
import net.minecraft.core.dispenser.DispenseBehaviorIds;
//?}

//? if >=26.3 {
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
//?} else {
/*import net.minecraft.world.level.block.ComposterBlock;
*///?}

//? if <= 1.21.11 {
/*import com.faboslav.friendsandfoes.common.events.lifecycle.SetupEvent;
import com.faboslav.friendsandfoes.common.mixin.SpawnEggItemAccessor;
*///?}

//? if >=1.21.11 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.Bees;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.BeehiveBlock;
//?}

import java.util.HashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

//? if = 1.21.4 {
/*import net.minecraft.world.item.equipment.ArmorMaterials;
*///?}

//? if >=1.21.4 {
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
//?}

//? if <1.21.1 {
/*import com.faboslav.friendsandfoes.common.versions.VersionedRegistryHolder;
import net.minecraft.sounds.SoundEvent;
*///?}

/**
 * @see Items
 */
@SuppressWarnings({"deprecation", "unchecked"})
public final class FriendsAndFoesItems
{
	public static final RegistryProvider<Item> ITEMS = RegistryProviders.create(BuiltInRegistries.ITEM, FriendsAndFoes.MOD_ID);
	private static final List<Pair<Supplier<? extends EntityType<? extends Mob>>, SpawnEggItem>> SPAWN_EGGS = new ArrayList<>();

	public static final Map<Identifier, BooleanSupplier> CONFIG_ITEMS = new HashMap<>();

	public final static RegistryEntry<Item> BARNACLE_SPAWN_EGG = registerSpawnEgg("barnacle_spawn_egg", FriendsAndFoesEntityTypes.BARNACLE, 0xFF56847E, 0xFF27514B);
	//? if <= 1.21.8 {
	/*public final static RegistryEntry<Item> COPPER_GOLEM_SPAWN_EGG = registerSpawnEgg("copper_golem_spawn_egg", FriendsAndFoesEntityTypes.COPPER_GOLEM, 0xFF9A5038, 0xFFFFC998);
	*///?}
	public final static RegistryEntry<Item> CRAB_SPAWN_EGG = registerSpawnEgg("crab_spawn_egg", FriendsAndFoesEntityTypes.CRAB, 0xFF333077, 0xFFFE984B);
	public final static RegistryEntry<Item> GLARE_SPAWN_EGG = registerSpawnEgg("glare_spawn_egg", FriendsAndFoesEntityTypes.GLARE, 0xFF70922D, 0xFF6A5227);
	public final static RegistryEntry<Item> ICEOLOGER_SPAWN_EGG = registerSpawnEgg("iceologer_spawn_egg", FriendsAndFoesEntityTypes.ICEOLOGER, 0xFF173873, 0xFF949B9B);
	public final static RegistryEntry<Item> ILLUSIONER_SPAWN_EGG = registerSpawnEgg("illusioner_spawn_egg", FriendsAndFoesEntityTypes.ILLUSIONER, 0xFF603E5C, 0xFF888E8E);
	public final static RegistryEntry<Item> MAULER_SPAWN_EGG = registerSpawnEgg("mauler_spawn_egg", FriendsAndFoesEntityTypes.MAULER, 0xFF534F25, 0xFF817B39);
	public final static RegistryEntry<Item> MOOBLOOM_SPAWN_EGG = registerSpawnEgg("moobloom_spawn_egg", FriendsAndFoesEntityTypes.MOOBLOOM, 0xFFF7EDC1, 0xFFFACA00);
	public final static RegistryEntry<Item> PENGUIN_SPAWN_EGG = registerSpawnEgg("penguin_spawn_egg", FriendsAndFoesEntityTypes.PENGUIN, 0xFF28272E, 0xFFDDB244);
	public final static RegistryEntry<Item> RASCAL_SPAWN_EGG = registerSpawnEgg("rascal_spawn_egg", FriendsAndFoesEntityTypes.RASCAL, 0xFF05736A, 0xFF8A521C);
	public final static RegistryEntry<Item> TUFF_GOLEM_SPAWN_EGG = registerSpawnEgg("tuff_golem_spawn_egg", FriendsAndFoesEntityTypes.TUFF_GOLEM, 0xFFA0A297, 0xFF5D5D52);
	public final static RegistryEntry<Item> WILDFIRE_SPAWN_EGG = registerSpawnEgg("wildfire_spawn_egg", FriendsAndFoesEntityTypes.WILDFIRE, 0xFF6C3100, 0xFFFFD528);

	public final static RegistryEntry<Item> BARNACLE_TOOTH = registerItem("barnacle_tooth", Item::new, Item.Properties::new);
	public final static RegistryEntry<Item> BUTTERCUP = registerItem("buttercup", (properties) -> new BlockItem(FriendsAndFoesBlocks.BUTTERCUP.get(), properties), () -> new Item.Properties().stacksTo(64)/*? if >=26.3 {*/.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)/*?}*/);
	public final static RegistryEntry<Item> CRAB_CLAW = registerItem("crab_claw", Item::new, Item.Properties::new);
	public final static RegistryEntry<Item> CRAB_EGG = registerItem("crab_egg", (properties) -> new BlockItem(FriendsAndFoesBlocks.CRAB_EGG.get(), properties), () -> new Item.Properties().stacksTo(64));
	public final static RegistryEntry<Item> PENGUIN_EGG = registerItem("penguin_egg", (properties) -> new BlockItem(FriendsAndFoesBlocks.PENGUIN_EGG.get(), properties), () -> new Item.Properties().stacksTo(64));
	public final static RegistryEntry<Item> PENGUIN_FEATHER = registerItem("penguin_feather", Item::new, Item.Properties::new);
	public final static RegistryEntry<Item> ACACIA_BEEHIVE = registerBeehive("acacia_beehive", () -> FriendsAndFoes.getConfig().enableAcaciaBeehive, FriendsAndFoesBlocks.ACACIA_BEEHIVE);
	public final static RegistryEntry<Item> BAMBOO_BEEHIVE = registerBeehive("bamboo_beehive", () -> FriendsAndFoes.getConfig().enableBambooBeehive, FriendsAndFoesBlocks.BAMBOO_BEEHIVE);
	public final static RegistryEntry<Item> BIRCH_BEEHIVE = registerBeehive("birch_beehive", () -> FriendsAndFoes.getConfig().enableBirchBeehive, FriendsAndFoesBlocks.BIRCH_BEEHIVE);
	public final static RegistryEntry<Item> CHERRY_BEEHIVE = registerBeehive("cherry_beehive", () -> FriendsAndFoes.getConfig().enableCherryBeehive, FriendsAndFoesBlocks.CHERRY_BEEHIVE);
	public final static RegistryEntry<Item> CRIMSON_BEEHIVE = registerBeehive("crimson_beehive", () -> FriendsAndFoes.getConfig().enableCrimsonBeehive, FriendsAndFoesBlocks.CRIMSON_BEEHIVE);
	public final static RegistryEntry<Item> DARK_OAK_BEEHIVE = registerBeehive("dark_oak_beehive", () -> FriendsAndFoes.getConfig().enableDarkOakBeehive, FriendsAndFoesBlocks.DARK_OAK_BEEHIVE);
	public final static RegistryEntry<Item> JUNGLE_BEEHIVE = registerBeehive("jungle_beehive", () -> FriendsAndFoes.getConfig().enableJungleBeehive, FriendsAndFoesBlocks.JUNGLE_BEEHIVE);
	public final static RegistryEntry<Item> MANGROVE_BEEHIVE = registerBeehive("mangrove_beehive", () -> FriendsAndFoes.getConfig().enableMangroveBeehive, FriendsAndFoesBlocks.MANGROVE_BEEHIVE);
	public final static RegistryEntry<Item> SPRUCE_BEEHIVE = registerBeehive("spruce_beehive", () -> FriendsAndFoes.getConfig().enableSpruceBeehive, FriendsAndFoesBlocks.SPRUCE_BEEHIVE);
	//? if >= 1.21.4 {
	public final static RegistryEntry<Item> PALE_OAK_BEEHIVE = registerBeehive("pale_oak_beehive", () -> FriendsAndFoes.getConfig().enablePaleOakBeehive, FriendsAndFoesBlocks.PALE_OAK_BEEHIVE);
	//?}
	//? if >=26.3 {
	public final static RegistryEntry<Item> POPLAR_BEEHIVE = registerBeehive("poplar_beehive", () -> FriendsAndFoes.getConfig().enablePoplarBeehive, FriendsAndFoesBlocks.POPLAR_BEEHIVE);
	//?}
	public final static RegistryEntry<Item> WARPED_BEEHIVE = registerBeehive("warped_beehive", () -> FriendsAndFoes.getConfig().enableWarpedBeehive, FriendsAndFoesBlocks.WARPED_BEEHIVE);
	public final static RegistryEntry<Item> COPPER_BUTTON = registerItem("copper_button", () -> FriendsAndFoes.getConfig().enableCopperButtons, (properties) -> new BlockItem(FriendsAndFoesBlocks.COPPER_BUTTON.get(), properties), () -> new Item.Properties().stacksTo(64));
	public final static RegistryEntry<Item> EXPOSED_COPPER_BUTTON = registerItem("exposed_copper_button", () -> FriendsAndFoes.getConfig().enableCopperButtons, (properties) -> new BlockItem(FriendsAndFoesBlocks.EXPOSED_COPPER_BUTTON.get(), properties), () -> new Item.Properties().stacksTo(64));
	public final static RegistryEntry<Item> WEATHERED_COPPER_BUTTON = registerItem("weathered_copper_button", () -> FriendsAndFoes.getConfig().enableCopperButtons, (properties) -> new BlockItem(FriendsAndFoesBlocks.WEATHERED_COPPER_BUTTON.get(), properties), () -> new Item.Properties().stacksTo(64));
	public final static RegistryEntry<Item> OXIDIZED_COPPER_BUTTON = registerItem("oxidized_copper_button", () -> FriendsAndFoes.getConfig().enableCopperButtons, (properties) -> new BlockItem(FriendsAndFoesBlocks.OXIDIZED_COPPER_BUTTON.get(), properties), () -> new Item.Properties().stacksTo(64));
	public final static RegistryEntry<Item> WAXED_COPPER_BUTTON = registerItem("waxed_copper_button", () -> FriendsAndFoes.getConfig().enableCopperButtons, (properties) -> new BlockItem(FriendsAndFoesBlocks.WAXED_COPPER_BUTTON.get(), properties), () -> new Item.Properties().stacksTo(64));
	public final static RegistryEntry<Item> WAXED_EXPOSED_COPPER_BUTTON = registerItem("waxed_exposed_copper_button", () -> FriendsAndFoes.getConfig().enableCopperButtons, (properties) -> new BlockItem(FriendsAndFoesBlocks.WAXED_EXPOSED_COPPER_BUTTON.get(), properties), () -> new Item.Properties().stacksTo(64));
	public final static RegistryEntry<Item> WAXED_WEATHERED_COPPER_BUTTON = registerItem("waxed_weathered_copper_button", () -> FriendsAndFoes.getConfig().enableCopperButtons, (properties) -> new BlockItem(FriendsAndFoesBlocks.WAXED_WEATHERED_COPPER_BUTTON.get(), properties), () -> new Item.Properties().stacksTo(64));
	public final static RegistryEntry<Item> WAXED_OXIDIZED_COPPER_BUTTON = registerItem("waxed_oxidized_copper_button", () -> FriendsAndFoes.getConfig().enableCopperButtons, (properties) -> new BlockItem(FriendsAndFoesBlocks.WAXED_OXIDIZED_COPPER_BUTTON.get(), properties), () -> new Item.Properties().stacksTo(64));

	//? if <=1.21.8 {
	/*public final static RegistryEntry<Item> EXPOSED_LIGHTNING_ROD = registerItem("exposed_lightning_rod", (properties) -> new BlockItem(FriendsAndFoesBlocks.EXPOSED_LIGHTNING_ROD.get(), properties), () -> new Item.Properties().stacksTo(64));
	public final static RegistryEntry<Item> WEATHERED_LIGHTNING_ROD = registerItem("weathered_lightning_rod", (properties) -> new BlockItem(FriendsAndFoesBlocks.WEATHERED_LIGHTNING_ROD.get(), properties), () -> new Item.Properties().stacksTo(64));
	public final static RegistryEntry<Item> OXIDIZED_LIGHTNING_ROD = registerItem("oxidized_lightning_rod", (properties) -> new BlockItem(FriendsAndFoesBlocks.OXIDIZED_LIGHTNING_ROD.get(), properties), () -> new Item.Properties().stacksTo(64));
	public final static RegistryEntry<Item> WAXED_LIGHTNING_ROD = registerItem("waxed_lightning_rod", (properties) -> new BlockItem(FriendsAndFoesBlocks.WAXED_LIGHTNING_ROD.get(), properties), () -> new Item.Properties().stacksTo(64));
	public final static RegistryEntry<Item> WAXED_EXPOSED_LIGHTNING_ROD = registerItem("waxed_exposed_lightning_rod", (properties) -> new BlockItem(FriendsAndFoesBlocks.WAXED_EXPOSED_LIGHTNING_ROD.get(), properties), () -> new Item.Properties().stacksTo(64));
	public final static RegistryEntry<Item> WAXED_WEATHERED_LIGHTNING_ROD = registerItem("waxed_weathered_lightning_rod", (properties) -> new BlockItem(FriendsAndFoesBlocks.WAXED_WEATHERED_LIGHTNING_ROD.get(), properties), () -> new Item.Properties().stacksTo(64));
	public final static RegistryEntry<Item> WAXED_OXIDIZED_LIGHTNING_ROD = registerItem("waxed_oxidized_lightning_rod", (properties) -> new BlockItem(FriendsAndFoesBlocks.WAXED_OXIDIZED_LIGHTNING_ROD.get(), properties), () -> new Item.Properties().stacksTo(64));
	*///?}

	//? if >=1.21.5 {
	public final static RegistryEntry<Item> WILDFIRE_CROWN = registerItem("wildfire_crown", Item::new, () -> new Item.Properties().humanoidArmor(FriendsAndFoesArmorMaterials.WILDFIRE, ArmorType.HELMET).fireResistant());
	//?} else if >=1.21.3 {
	/*public final static RegistryEntry<Item> WILDFIRE_CROWN = registerItem("wildfire_crown", (properties) -> new ArmorItem(FriendsAndFoesArmorMaterials.WILDFIRE, ArmorType.HELMET, properties), () -> new Item.Properties().stacksTo(1).fireResistant().durability(ArmorType.HELMET.getDurability(37)));
	*///?} else if >=1.21.1 {
	/*public final static RegistryEntry<Item> WILDFIRE_CROWN = registerItem("wildfire_crown", (properties) -> new ArmorItem(FriendsAndFoesArmorMaterials.WILDFIRE.holder(), ArmorItem.Type.HELMET, properties), () -> new Item.Properties().stacksTo(1).fireResistant().durability(ArmorItem.Type.HELMET.getDurability(37)));
	*///?} else {
	/*public final static RegistryEntry<Item> WILDFIRE_CROWN = registerItem("wildfire_crown", (properties) -> new ArmorItem(FriendsAndFoesArmorMaterials.WILDFIRE, ArmorItem.Type.HELMET, properties), () -> new Item.Properties().stacksTo(1).fireResistant());
	*///?}
	public final static RegistryEntry<Item> WILDFIRE_CROWN_FRAGMENT = registerItem("wildfire_crown_fragment", Item::new, () -> new Item.Properties().fireResistant());
	public final static RegistryEntry<Item> TOTEM_OF_FREEZING = registerItem("totem_of_freezing", TotemItem::new, () -> new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
	public final static RegistryEntry<Item> TOTEM_OF_ILLUSION = registerItem("totem_of_illusion", TotemItem::new, () -> new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
	//? if >= 26.1 {
	public static final RegistryEntry<Item> MUSIC_DISC_AROUND_THE_CORNER = registerItem("music_disc_around_the_corner", Item::new, () -> new Item.Properties().stacksTo(1).rarity(Rarity.RARE).delayedComponent(
		DataComponents.JUKEBOX_PLAYABLE,
		provider -> provider.lookupOrThrow(Registries.JUKEBOX_SONG)
			.get(FriendsAndFoesJukeboxSongs.AROUND_THE_CORNER)
			.map(JukeboxPlayable::new)
			.orElse(null)
	));
	//?} else if >= 1.21.1 {
	/*public static final RegistryEntry<Item> MUSIC_DISC_AROUND_THE_CORNER = registerItem("music_disc_around_the_corner", Item::new, () -> new Item.Properties().stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(FriendsAndFoesJukeboxSongs.AROUND_THE_CORNER));
	*///?} else {
	/*public static final RegistryEntry<Item> MUSIC_DISC_AROUND_THE_CORNER = registerItem("music_disc_around_the_corner", (properties) -> new VersionedRecordItem(13, VersionedRegistryHolder.get(FriendsAndFoesSoundEvents.MUSIC_DISC_AROUND_THE_CORNER), properties, 132), () -> new Item.Properties().stacksTo(1).rarity(Rarity.RARE));

	private static final class VersionedRecordItem extends RecordItem
	{
		VersionedRecordItem(int analogOutput, SoundEvent sound, Item.Properties properties, int lengthInSeconds) {
			super(analogOutput, sound, properties, lengthInSeconds);
		}
	}
	*///?}

	private FriendsAndFoesItems() {
	}

	private static RegistryEntry<Item> registerBeehive(String id, BooleanSupplier isEnabled, RegistryEntry<Block> block) {
		var beehiveProperties = new Item.Properties().stacksTo(64);

		//? if >=1.21.11 {
		beehiveProperties.component(DataComponents.BEES, Bees.EMPTY).component(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(BeehiveBlock.HONEY_LEVEL, 0));
		//?}

		return registerItem(id, isEnabled, (properties) -> new BlockItem(block.get(), properties), () -> beehiveProperties);
	}

	private static RegistryEntry<Item> registerItem(String id, Function<Item.Properties, Item> factory, Supplier<Item.Properties> getter) {
		return registerItem(id, () -> true, factory, getter);
	}

	private static RegistryEntry<Item> registerItem(String id, BooleanSupplier isEnabled, Function<Item.Properties, Item> factory, Supplier<Item.Properties> getter) {
		//? if >=1.21.4 {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, FriendsAndFoes.makeID(id));
		var item = ITEMS.register(id, () -> factory.apply(getter.get().setId(key)));
		//?} else {
		/*var item = ITEMS.register(id, () -> factory.apply(getter.get()));
		*///?}

		CONFIG_ITEMS.put(item.getId(), isEnabled);
		return item;
	}

	private static RegistryEntry<Item> registerSpawnEgg(
		String id,
		Supplier<? extends EntityType<? extends Mob>> typeIn,
		int primaryColorIn,
		int secondaryColorIn
	) {
		return ITEMS.register(id, () -> {
			//? if >= 26.4 {
			var spawnEgg = new SpawnEggItem(new Item.Properties().spawns(typeIn.get()).dispensed(DispenseBehaviorIds.SPAWN_EGG).stacksTo(64).setId(ResourceKey.create(Registries.ITEM, FriendsAndFoes.makeID(id))));
			//?} else if >= 1.21.9 {
			/*var spawnEgg = new SpawnEggItem(new Item.Properties().spawnEgg(typeIn.get()).stacksTo(64).setId(ResourceKey.create(Registries.ITEM, FriendsAndFoes.makeID(id))));
			 *///?} else if >=1.21.4 {
			/*var spawnEgg = new SpawnEggItem(typeIn.get(), new Item.Properties().stacksTo(64).setId(ResourceKey.create(Registries.ITEM, FriendsAndFoes.makeID(id))));
			 *///?} else if =1.21.3 {
			/*var spawnEgg = new SpawnEggItem(typeIn.get(), primaryColorIn, secondaryColorIn, new Item.Properties().stacksTo(64).setId(ResourceKey.create(Registries.ITEM, FriendsAndFoes.makeID(id))));
			/*///?} else {
			/*var spawnEgg = PlatformHooks.PLATFORM_HELPER.createSpawnEggItem(typeIn, primaryColorIn, secondaryColorIn, new Item.Properties().stacksTo(64));
			 *///?}

			SPAWN_EGGS.add(new Pair<>(typeIn, spawnEgg));

			return spawnEgg;
		});
	}

	//? if <= 1.21.11 {
	/*public static void registerSpawnEggs(SetupEvent event) {
		var spawnEggMap = SpawnEggItemAccessor.friendsandfoes$getSpawnEggs();

		for (var entry : FriendsAndFoesItems.SPAWN_EGGS) {
			spawnEggMap.put(entry.getFirst().get(), entry.getSecond());
		}
	}
	*///?}

	//? if <26.3 {
	/*public static void registerCompostableItems() {
		ComposterBlock.add(0.65F, FriendsAndFoesItems.BUTTERCUP.get());
	}
	*///?}
}
