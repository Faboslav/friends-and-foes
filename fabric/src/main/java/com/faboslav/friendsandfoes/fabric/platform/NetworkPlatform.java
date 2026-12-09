package com.faboslav.friendsandfoes.fabric.platform;

import com.faboslav.friendsandfoes.common.network.base.Network;
import com.faboslav.friendsandfoes.fabric.network.FabricNetwork;
import net.minecraft.resources.Identifier;

public final class NetworkPlatform implements com.faboslav.friendsandfoes.common.platform.NetworkPlatform
{
	@Override
	public Network create(Identifier channel, int protocolVersion) {
		return new FabricNetwork(channel, protocolVersion);
	}
}
