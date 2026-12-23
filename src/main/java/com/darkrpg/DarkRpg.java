package com.darkrpg;

import com.darkrpg.network.Net;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

@Mod(DarkRpg.MODID)
public class DarkRpg {
    public static final String MODID = "darkrpg";

    public DarkRpg() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        Net.register();
    }
}
