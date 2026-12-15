package com.daqem.jobsplustools.fabric;

import com.daqem.jobsplustools.client.JobsPlusToolsClient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.client.renderer.item.ItemProperties;

public class JobsPlusToolsClientFabric implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        JobsPlusToolsClient.initClient();
        JobsPlusToolsClient.registerItemProperties(ItemProperties::register);
        JobsPlusToolsClient.registerItemColors((color, item) -> ColorProviderRegistry.ITEM.register(color, item));
    }
}
