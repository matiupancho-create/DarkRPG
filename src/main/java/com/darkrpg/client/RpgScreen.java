package com.darkrpg.client;

import com.darkrpg.balance.Balance;
import com.darkrpg.balance.Stat;
import com.darkrpg.data.PlayerData;
import com.darkrpg.network.Net;
import com.darkrpg.skill.Skill;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

import java.util.Locale;

import static com.darkrpg.client.Theme.*;

/** Menú RPG. Lee los datos en cada fotograma, así que se actualiza solo. */
public class RpgScreen extends Screen {
    private static final int W = 360, H = 232;
    private static final String[] TABS = {"Principal", "Atributos", "Personaje", "Habilidades"};
    private static int tab = 0;
    private float scale = 1;
    private int left, top;

    public RpgScreen() { super(text("Dark RPG")); }

    @Override
    protected void init() {
        scale = Math.min(1f, Math.min(width / (W + 8f), height / (H + 8f)));
        left = (int) ((width / scale - W) / 2);
        top = (int) ((height / scale - H) / 2);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g);
        if (minecraft.player == null) return;
        PlayerData d = PlayerData.load(minecraft.player);
        int mx = (int) (mouseX / scale), my = (int) (mouseY / scale);
        g.pose().pushPose();
        g.pose().scale(scale, scale, 1);
        int x = left, y = top;
        g.blit(PANEL, x, y, 0, 0, W, H, 512, 256);
        frame(g, x, y, W, H, 0xFF000000);
        frame(g, x + 2, y + 2, W - 4, H - 4, GOLD);
        frame(g, x + 5, y + 5, W - 10, H - 10, 0xFF5A1F1A);
        for (int cx : new int[]{x, x + W - 7}) for (int cy : new int[]{y, y + H - 7}) {
            g.fill(cx, cy, cx + 7, cy + 7, GOLD);
            g.fill(cx + 2, cy + 2, cx + 5, cy + 5, RED);
        }
        for (int i = 0; i < TABS.length; i++) {
            int tx = x + 12 + i * 85;
            boolean on = i == tab;
            g.fillGradient(tx, y + 10, tx + 81, y + 26, on ? 0xFF5A1F1A : 0xFF231D1A, 0xFF120E0C);
            frame(g, tx, y + 10, 81, 16, on ? GOLD : 0xFF6E5A2E);
            g.drawCenteredString(font, text(TABS[i]), tx + 40, y + 14, on ? GOLD : DIM);
        }
        switch (tab) {
            case 0 -> main(g, d, x, y);
            case 1 -> stats(g, d, x, y, mx, my);
            case 2 -> character(g, d, x, y);
            default -> skills(g, d, x, y);
        }
        g.pose().popPose();
    }

    private static String num(double v) {
        return Math.abs(v - Math.rint(v)) < 0.001 ? String.valueOf((long) Math.rint(v))
                : String.format(Locale.ROOT, "%.1f", v);
    }

    private void main(GuiGraphics g, PlayerData d, int x, int y) {
        draw(g, font, "Nivel " + d.level, x + 16, y + 36, GOLD);
        draw(g, font, "Puntos disponibles: " + d.points, x + 200, y + 36, d.points > 0 ? GOLD : DIM);
        boolean max = d.level >= Balance.MAX_LEVEL;
        int need = Balance.xpToNext(d.level);
        bar(g, x + 16, y + 50, W - 32, 9, max ? 1 : (double) d.xp / need, 0xFFD4AF5A, 0xFF7A5A1E);
        draw(g, font, max ? "Nivel máximo" : "Experiencia: " + d.xp + " / " + need, x + 16, y + 63, TEXT);
        for (Stat s : Stat.values()) {
            int i = s.ordinal(), col = x + 16 + (i / 6) * 170, row = y + 86 + (i % 6) * 20;
            draw(g, font, s.label, col, row, DIM);
            String v = num(d.total(s)) + s.unit;
            draw(g, font, v, col + 158 - font.width(text(v)), row, TEXT);
        }
    }

    private void stats(GuiGraphics g, PlayerData d, int x, int y, int mx, int my) {
        draw(g, font, "Puntos: " + d.points, x + 12, y + 32, GOLD);
        String[] head = {"Total", "Base", "Nivel", "Puntos"};
        for (int i = 0; i < head.length; i++) draw(g, font, head[i], x + 150 + i * 45, y + 32, DIM);
        for (Stat s : Stat.values()) {
            int i = s.ordinal(), row = y + 45 + i * 15;
            if (i % 2 == 0) g.fill(x + 8, row - 3, x + W - 8, row + 11, 0x40000000);
            draw(g, font, s.label, x + 12, row, TEXT);
            draw(g, font, num(d.total(s)) + s.unit, x + 150, row, GOLD);
            draw(g, font, num(s.base), x + 195, row, DIM);
            draw(g, font, "+" + num(s.levelBonus(d.level)), x + 240, row, DIM);
            draw(g, font, "+" + num(s.pointBonus(d.spent[i])), x + 285, row, TEXT);
            boolean can = d.points > 0 && d.spent[i] < s.maxPoints;
            boolean hover = can && overPlus(mx, my, i);
            g.fill(x + 334, row - 2, x + 346, row + 10, hover ? RED : can ? 0xFF5A1F1A : 0xFF1A1614);
            frame(g, x + 334, row - 2, 12, 12, can ? GOLD : 0xFF4A423A);
            g.drawCenteredString(font, "+", x + 340, row, can ? GOLD : DIM);
        }
    }

    private boolean overPlus(double mx, double my, int i) {
        int bx = left + 334, by = top + 43 + i * 15;
        return mx >= bx && mx < bx + 12 && my >= by && my < by + 12;
    }

    private void character(GuiGraphics g, PlayerData d, int x, int y) {
        String[] names = {"Guerrero", "Guardián", "Cazador", "Arcano", "Errante"};
        Stat[][] groups = {
                {Stat.MELEE_DAMAGE, Stat.ATTACK_SPEED, Stat.STAMINA, Stat.KNOCKBACK},
                {Stat.MAX_HEALTH, Stat.DEFENSE},
                {Stat.RANGED_DAMAGE, Stat.RANGED_SPEED},
                {Stat.MAGIC_DAMAGE, Stat.MANA},
                {Stat.MOVE_SPEED, Stat.JUMP_HEIGHT}};
        int[] sum = new int[names.length];
        int all = 0, best = 0;
        for (int i = 0; i < names.length; i++) {
            for (Stat s : groups[i]) sum[i] += d.spent[s.ordinal()];
            all += sum[i];
            if (sum[i] > sum[best]) best = i;
        }
        draw(g, font, minecraft.player.getName().getString() + "  -  Nivel " + d.level, x + 16, y + 36, TEXT);
        draw(g, font, "Senda: " + (all == 0 ? "Sin definir" : names[best]), x + 16, y + 50, GOLD);
        for (int i = 0; i < names.length; i++) {
            int row = y + 72 + i * 16;
            draw(g, font, names[i], x + 16, row, DIM);
            bar(g, x + 90, row, 210, 8, all == 0 ? 0 : (double) sum[i] / all, RED, 0xFF5A1F1A);
            draw(g, font, sum[i] + " pts", x + 308, row, TEXT);
        }
        draw(g, font, "Vida: " + num(minecraft.player.getHealth()) + " / " + num(minecraft.player.getMaxHealth()), x + 16, y + 166, TEXT);
        draw(g, font, "Maná: " + num(Math.floor(d.mana)) + " / " + num(d.total(Stat.MANA)), x + 16, y + 180, TEXT);
        draw(g, font, "Estamina: " + num(Math.floor(d.stamina)) + " / " + num(d.total(Stat.STAMINA)), x + 16, y + 194, TEXT);
        double red = Balance.defenseReduction(d.total(Stat.DEFENSE)) * 100;
        draw(g, font, "Reducción por defensa: " + num(red) + "%", x + 180, y + 166, TEXT);
    }

    private void skills(GuiGraphics g, PlayerData d, int x, int y) {
        int row = y + 34;
        for (Skill s : Skill.values()) {
            boolean open = d.level >= s.unlockLevel;
            frame(g, x + 12, row, W - 24, 36, open ? GOLD : 0xFF4A423A);
            draw(g, font, s.label, x + 18, row + 5, open ? GOLD : DIM);
            String state = open ? "Desbloqueada" : "Requiere nivel " + s.unlockLevel;
            draw(g, font, state, x + W - 18 - font.width(text(state)), row + 5, open ? TEXT : RED);
            draw(g, font, s.description, x + 18, row + 16, DIM);
            String cost = s.manaCost > 0 ? s.manaCost + " de maná" : s.staminaCost > 0 ? s.staminaCost + " de estamina" : "Sin coste";
            draw(g, font, cost, x + 18, row + 26, DIM);
            row += 40;
        }
        String[] empty = {"Activa (reservado)", "Pasiva (reservado)"};
        for (int i = 0; i < empty.length; i++) {
            frame(g, x + 12 + i * 172, row + 4, 164, 28, 0xFF4A423A);
            g.drawCenteredString(font, text(empty[i]), x + 94 + i * 172, row + 14, DIM);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        double mx = mouseX / scale, my = mouseY / scale;
        for (int i = 0; i < TABS.length; i++) {
            int tx = left + 12 + i * 85;
            if (mx >= tx && mx < tx + 81 && my >= top + 10 && my < top + 26) { tab = i; click(); return true; }
        }
        if (tab == 1) for (int i = 0; i < Stat.values().length; i++) {
            if (overPlus(mx, my, i)) {
                Net.CHANNEL.sendToServer(new Net.Allocate(i));
                click();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void click() {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 0.8f));
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (ClientSetup.MENU.matches(key, scan)) { onClose(); return true; }
        return super.keyPressed(key, scan, mods);
    }
}
