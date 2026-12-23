package com.darkrpg.client;

import com.darkrpg.data.MobLevels;
import com.darkrpg.data.PlayerData;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

public final class ClientPackets {
    private ClientPackets() {}

    public static void player(CompoundTag tag) {
        var p = Minecraft.getInstance().player;
        if (p == null) return;
        PlayerData d = new PlayerData();
        d.read(tag);
        d.save(p);
    }

    public static void mob(int id, int level) {
        var world = Minecraft.getInstance().level;
        if (world == null) return;
        Entity e = world.getEntity(id);
        if (e != null) MobLevels.set(e, level);
    }
}
