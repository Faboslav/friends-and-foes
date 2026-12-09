package com.faboslav.friendsandfoes.common.platform;

import com.faboslav.friendsandfoes.common.network.base.Network;
import net.minecraft.resources.Identifier;

public interface NetworkPlatform
{
	Network create(Identifier channel, int protocolVersion);
}
