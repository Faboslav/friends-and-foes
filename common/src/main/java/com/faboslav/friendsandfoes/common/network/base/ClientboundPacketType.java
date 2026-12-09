package com.faboslav.friendsandfoes.common.network.base;

import com.faboslav.friendsandfoes.common.network.Packet;

public interface ClientboundPacketType<T extends Packet<T>> extends PacketType<T>
{
	Runnable handle(T message);
}
