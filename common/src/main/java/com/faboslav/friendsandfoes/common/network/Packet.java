package com.faboslav.friendsandfoes.common.network;

import com.faboslav.friendsandfoes.common.network.base.PacketType;

public interface Packet<T extends Packet<T>>
{
	PacketType<T> type();
}
