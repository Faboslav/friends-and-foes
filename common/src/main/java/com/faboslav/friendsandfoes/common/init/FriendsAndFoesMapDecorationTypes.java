package com.faboslav.friendsandfoes.common.init;

//? if >=1.21.1 {
import com.faboslav.friendsandfoes.common.FriendsAndFoes;
import com.faboslav.friendsandfoes.common.registry.HolderRegistryEntry;
import com.faboslav.friendsandfoes.common.registry.RegistryProvider;
import com.faboslav.friendsandfoes.common.registry.RegistryProviders;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;

/**
 * @see net.minecraft.world.level.saveddata.maps.MapDecorationTypes
 */
public final class FriendsAndFoesMapDecorationTypes
{
	public static final RegistryProvider<MapDecorationType> MAP_DECORATION_TYPES = RegistryProviders.create(BuiltInRegistries.MAP_DECORATION_TYPE, FriendsAndFoes.MOD_ID);

	public static final HolderRegistryEntry<MapDecorationType> CITADEL = MAP_DECORATION_TYPES.registerHolder("citadel", () -> new MapDecorationType(
		FriendsAndFoes.makeID("citadel"),
		true,
		//? if <26.3 {
		/*MapDecorationType.NO_MAP_COLOR,
		true,
		*///?}
		false
	));
}
//?}