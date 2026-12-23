package com.darkrpg.client;

import com.darkrpg.DarkRpg;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Colores, fuente y piezas ornamentales. */
public final class Theme {
    public static final int GOLD = 0xFFD4AF5A, TEXT = 0xFFD8CFC0, DIM = 0xFF857C70, RED = 0xFFB03A2E;
    public static final ResourceLocation FONT = new ResourceLocation(DarkRpg.MODID, "medieval");
    public static final ResourceLocation PANEL = new ResourceLocation(DarkRpg.MODID, "textures/gui/panel.png");

    private Theme() {}

    public static Component text(String s) { return Component.literal(s).withStyle(st -> st.withFont(FONT)); }

    public static void draw(GuiGraphics g, Font f, String s, int x, int y, int color) {
        g.drawString(f, text(s), x, y, color, true);
    }

    public static void frame(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y, x + 1, y + h, color);
        g.fill(x + w - 1, y, x + w, y + h, color);
    }

    public static void bar(GuiGraphics g, int x, int y, int w, int h, double frac, int top, int bottom) {
        g.fill(x, y, x + w, y + h, 0xFF0C0A09);
        int fw = (int) ((w - 2) * Math.max(0, Math.min(1, frac)));
        g.fillGradient(x + 1, y + 1, x + 1 + fw, y + h - 1, top, bottom);
        frame(g, x, y, w, h, 0xFF6E5A2E);
    }
}
