package com.daqem.jobsplustools.forge;

import com.daqem.knot.api.platform.Platform;
import com.daqem.jobsplustools.client.JobsPlusToolsClient;
import com.daqem.jobsplustools.JobsPlusTools;
import net.minecraftforge.fml.common.Mod;

@Mod(JobsPlusTools.MOD_ID)
public class JobsPlusToolsForge {

    public JobsPlusToolsForge() {
        JobsPlusTools.init();
        Platform.INFO.executeOnPhysicalClient(() -> JobsPlusToolsClient::initClient);
    }
}
