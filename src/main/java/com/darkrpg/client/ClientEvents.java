package com.darkrpg.client;

import com.darkrpg.DarkRpg;
import com.darkrpg.data.MobLevels;
import com.darkrpg.network.Net;
import com.darkrpg.skill.Skill;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderNameTagEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = DarkRpg.MODID, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() {}

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (e.phase != TickEvent.Phase.END || mc.player == null) return;
        while (ClientSetup.MENU.consumeClick()) if (mc.screen == null) mc.setScreen(new RpgScreen());
        while (ClientSetup.BOLT.consumeClick()) Net.CHANNEL.sendToServer(new Net.UseSkill(Skill.ARCANE_BOLT.ordinal()));
        while (ClientSetup.DASH.consumeClick()) Net.CHANNEL.sendToServer(new Net.UseSkill(Skill.DASH.ordinal()));
    }

    /** "Zombie [Nivel 8]" sin tocar el nombre real de la entidad. */
    @SubscribeEvent
    public static void onNameTag(RenderNameTagEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (!(e.getEntity() instanceof LivingEntity mob) || mc.player == null) return;
        int level = MobLevels.get(mob);
        if (level == 0 || mob.isInvisible() || mob.distanceToSqr(mc.player) > 24 * 24
                || !mc.player.hasLineOfSight(mob)) return;
        e.setContent(Component.empty().append(e.getContent()).append(" [Nivel " + level + "]"));
        e.setResult(Event.Result.ALLOW);
    }
}
