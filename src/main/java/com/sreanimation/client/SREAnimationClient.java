package com.sreanimation.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;

/** 模组客户端入口。动画完全由原版使用状态驱动，不需要额外按键或网络包。 */
public final class SREAnimationClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        CocktailClientState.init();
        ClientTickEvents.END_CLIENT_TICK.register(CocktailClientState::onClientTick);
    }
}
