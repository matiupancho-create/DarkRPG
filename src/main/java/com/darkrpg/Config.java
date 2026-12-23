package com.darkrpg;

import net.minecraftforge.common.ForgeConfigSpec;

public final class Config {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.DoubleValue BLOCKS_PER_LEVEL, XP_MULTIPLIER, NETHER_DISTANCE;
    public static final ForgeConfigSpec.IntValue MAX_MOB_LEVEL;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        BLOCKS_PER_LEVEL = b.comment("Bloques desde X=0 Z=0 por cada nivel de enemigo")
                .defineInRange("blocksPerLevel", 150.0, 10.0, 100000.0);
        MAX_MOB_LEVEL = b.defineInRange("maxMobLevel", 100, 1, 200);
        XP_MULTIPLIER = b.defineInRange("xpMultiplier", 1.0, 0.0, 100.0);
        NETHER_DISTANCE = b.comment("Multiplicador de distancia en el Nether")
                .defineInRange("netherDistanceMultiplier", 1.0, 0.1, 16.0);
        SPEC = b.build();
    }
}
