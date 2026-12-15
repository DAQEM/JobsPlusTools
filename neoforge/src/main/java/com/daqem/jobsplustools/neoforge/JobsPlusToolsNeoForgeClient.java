package com.daqem.jobsplustools.neoforge;

import com.daqem.jobsplustools.JobsPlusTools;
import com.daqem.jobsplustools.client.JobsPlusToolsClient;
import net.minecraft.client.renderer.item.ItemProperties;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

@Mod(value = JobsPlusTools.MOD_ID, dist = Dist.CLIENT)
public class JobsPlusToolsNeoForgeClient {

    public JobsPlusToolsNeoForgeClient(IEventBus modEventBus) {
        JobsPlusToolsClient.initClient();
        modEventBus.addListener(this::registerItemProperties);
        modEventBus.addListener(this::registerItemColors);
    }

    private void registerItemProperties(FMLClientSetupEvent event) {
        // ItemProperties is backed by a plain HashMap, so it may only be modified on the main thread
        event.enqueueWork(() -> JobsPlusToolsClient.registerItemProperties((item, id, property) -> ItemProperties.register(item, id, property)));
    }

    private void registerItemColors(RegisterColorHandlersEvent.Item event) {
        JobsPlusToolsClient.registerItemColors((color, item) -> event.register(color, item));
    }
}
