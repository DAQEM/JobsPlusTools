package com.daqem.jobsplustools.forge;

import com.daqem.jobsplustools.JobsPlusTools;
import com.daqem.jobsplustools.forge.client.JobsPlusToolsForgeClient;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(JobsPlusTools.MOD_ID)
public class JobsPlusToolsForge {

    public JobsPlusToolsForge() {
        JobsPlusTools.init();

        if (FMLEnvironment.dist == Dist.CLIENT) {
            JobsPlusToolsForgeClient.init(FMLJavaModLoadingContext.get().getModEventBus());
        }
    }
}
