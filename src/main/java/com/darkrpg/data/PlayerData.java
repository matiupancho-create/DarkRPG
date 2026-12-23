package com.darkrpg.data;

import com.darkrpg.balance.Balance;
import com.darkrpg.balance.Stat;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

import java.util.Arrays;

/**
 * Datos RPG del jugador. Viven en la etiqueta persistida de Forge, que se guarda
 * con el jugador y se copia al morir. El cliente guarda una copia sincronizada.
 */
public class PlayerData {
    private static final String KEY = "darkrpg";

    public int level = 1, xp = 0, points = 0;
    public int[] spent = new int[Stat.values().length];
    public double mana = -1, stamina = -1; // -1 = sin inicializar (se llena)

    public static PlayerData load(Player player) {
        CompoundTag t = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getCompound(KEY);
        PlayerData d = new PlayerData();
        if (!t.isEmpty()) d.read(t);
        if (d.mana < 0) d.mana = d.total(Stat.MANA);
        if (d.stamina < 0) d.stamina = d.total(Stat.STAMINA);
        return d;
    }

    public void save(Player player) {
        CompoundTag root = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        root.put(KEY, write());
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, root);
    }

    public CompoundTag write() {
        CompoundTag t = new CompoundTag();
        t.putInt("level", level);
        t.putInt("xp", xp);
        t.putInt("points", points);
        // Por nombre, para que añadir atributos no desordene partidas guardadas.
        for (Stat s : Stat.values()) t.putInt("p_" + s.name(), spent[s.ordinal()]);
        t.putDouble("mana", mana);
        t.putDouble("stamina", stamina);
        return t;
    }

    public void read(CompoundTag t) {
        level = Math.max(1, Math.min(Balance.MAX_LEVEL, t.getInt("level")));
        xp = Math.max(0, t.getInt("xp"));
        points = Math.max(0, t.getInt("points"));
        spent = Arrays.stream(Stat.values()).mapToInt(s -> t.getInt("p_" + s.name())).toArray();
        mana = t.getDouble("mana");
        stamina = t.getDouble("stamina");
    }

    public double total(Stat s) { return s.total(level, spent[s.ordinal()]); }

    /** Factor 1.0 = 100 % para los atributos porcentuales. */
    public double factor(Stat s) { return total(s) / 100.0; }

    public boolean allocate(Stat s) {
        if (points <= 0 || spent[s.ordinal()] >= s.maxPoints) return false;
        points--;
        spent[s.ordinal()]++;
        return true;
    }

    /** Devuelve cuántos niveles se subieron. */
    public int addXp(int amount) {
        if (level >= Balance.MAX_LEVEL || amount <= 0) return 0;
        xp += amount;
        int gained = 0;
        while (level < Balance.MAX_LEVEL && xp >= Balance.xpToNext(level)) {
            xp -= Balance.xpToNext(level);
            level++;
            points += Balance.POINTS_PER_LEVEL;
            gained++;
        }
        if (level >= Balance.MAX_LEVEL) xp = 0;
        return gained;
    }
}
