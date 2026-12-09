package com.faboslav.friendsandfoes.common.network.base;

import com.faboslav.friendsandfoes.common.network.Packet;
import net.minecraft.resources.Identifier;

//? if >= 1.21.1 {
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//?} else {
/*import net.minecraft.network.FriendlyByteBuf;
*///?}

public interface PacketType<T extends Packet<T>>
{
	Identifier id();

	//? if >= 1.21.1 {
	void encode(T message, RegistryFriendlyByteBuf buffer);

	T decode(RegistryFriendlyByteBuf buffer);

	default StreamCodec<RegistryFriendlyByteBuf, NetworkPacketPayload<T>> codec(CustomPacketPayload.Type<NetworkPacketPayload<T>> type) {
		return StreamCodec.of(
			(buf, payload) -> encode(payload.packet(), buf),
			(buf) -> new NetworkPacketPayload<>(decode(buf), type)
		);
	}

	default CustomPacketPayload.Type<NetworkPacketPayload<T>> type(Identifier channel) {
		return new CustomPacketPayload.Type<>(channel.withSuffix("/" + this.id().getPath()));
	}
	//?} else {
	/*void encode(T message, FriendlyByteBuf buffer);

	T decode(FriendlyByteBuf buffer);

	Class<T> messageClass();
	*///?}
}
