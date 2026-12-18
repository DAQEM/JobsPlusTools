package com.daqem.jobsplustools.forge.client;

import com.daqem.jobsplustools.client.JobsPlusToolsClient;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public final class JobsPlusToolsForgeClient {

    private JobsPlusToolsForgeClient() {
    }

    public static void init(IEventBus modEventBus) {
        JobsPlusToolsClient.initClient();
        modEventBus.addListener(JobsPlusToolsForgeClient::registerItemProperties);
        modEventBus.addListener(JobsPlusToolsForgeClient::registerItemColors);
    }

    private static void registerItemProperties(FMLClientSetupEvent event) {
        // ItemProperties is backed by a plain HashMap, so it may only be modified on the main thread
        event.enqueueWork(() -> JobsPlusToolsClient.registerItemProperties((item, id, property) -> ItemProperties.register(item, id, property)));
    }

    private static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        JobsPlusToolsClient.registerItemColors((color, item) -> event.register(color, item));
    }
}
