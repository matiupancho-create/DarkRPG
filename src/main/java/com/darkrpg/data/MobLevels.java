package com.darkrpg.data;

import com.darkrpg.Config;
import com.darkrpg.balance.Balance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;

public final class MobLevels {
    public static final String KEY = "darkrpg_level";

    private MobLevels() {}

    public static boolean isHostile(Entity e) {
        return e instanceof Mob && (e instanceof Enemy || e.getType().getCategory() == MobCategory.MONSTER);
    }

    /** 0 = sin nivel. */
    public static int get(Entity e) { return e.getPersistentData().getInt(KEY); }

    public static void set(Entity e, int level) { e.getPersistentData().putInt(KEY, level); }

    public static int fromPosition(Entity e) {
        double dist = Math.sqrt(e.getX() * e.getX() + e.getZ() * e.getZ());
        if (e.level().dimension() == Level.NETHER) dist *= Config.NETHER_DISTANCE.get();
        return Balance.mobLevel(dist, Config.BLOCKS_PER_LEVEL.get(), Config.MAX_MOB_LEVEL.get());
    }
}
