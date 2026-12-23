package com.darkrpg.client;

import com.darkrpg.DarkRpg;
import com.darkrpg.balance.Balance;
import com.darkrpg.balance.Stat;
import com.darkrpg.data.PlayerData;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/** Teclas y HUD (bus del mod). */
@Mod.EventBusSubscriber(modid = DarkRpg.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    public static final KeyMapping MENU = key("menu", GLFW.GLFW_KEY_H);
    public static final KeyMapping BOLT = key("bolt", GLFW.GLFW_KEY_R);
    public static final KeyMapping DASH = key("dash", GLFW.GLFW_KEY_V);

    private ClientSetup() {}

    private static KeyMapping key(String name, int code) {
        return new KeyMapping("key.darkrpg." + name, InputConstants.Type.KEYSYM, code, "key.categories.darkrpg");
    }

    @SubscribeEvent
    public static void keys(RegisterKeyMappingsEvent e) {
        e.register(MENU);
        e.register(BOLT);
        e.register(DASH);
    }

    @SubscribeEvent
    public static void overlays(RegisterGuiOverlaysEvent e) {
        e.registerAboveAll("resources", (gui, g, partial, width, height) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.options.hideGui || mc.player.isSpectator()) return;
            PlayerData d = PlayerData.load(mc.player);
            int x = 6, y = height - 40;
            Theme.draw(g, mc.font, "Nv. " + d.level, x, y - 11, Theme.GOLD);
            Theme.bar(g, x, y, 80, 8, d.mana / d.total(Stat.MANA), 0xFF4A6FD0, 0xFF1D2F6B);
            Theme.bar(g, x, y + 11, 80, 8, d.stamina / d.total(Stat.STAMINA), 0xFF6FA84A, 0xFF2D4A1D);
            double xp = d.level >= Balance.MAX_LEVEL ? 1 : (double) d.xp / Balance.xpToNext(d.level);
            Theme.bar(g, x, y + 22, 80, 4, xp, 0xFFD4AF5A, 0xFF7A5A1E);
        });
    }
}
