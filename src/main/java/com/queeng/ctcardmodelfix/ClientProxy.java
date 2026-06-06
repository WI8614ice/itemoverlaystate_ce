package com.queeng.ctcardmodelfix;

import java.io.File;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Loader;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit() {
        IosPredicates.initDefaults();
        File minecraftDir = Loader.instance().getConfigDir().getParentFile();
        CtCompatibilityRegistry.load(minecraftDir);
        MinecraftForge.EVENT_BUS.register(new CtCompatibilityModelHandler());
    }
}
