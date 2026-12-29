package dev.shieldstatus;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;

public final class ShieldStatusClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ShieldConfig.init(FabricLoader.getInstance().getConfigDir().resolve("shieldstatus.json"));
        KeyMapping open = KeyBinds.register();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (open.consumeClick()) {
                ConfigScreen.openFromGame(client);
            }
        });
    }
}
