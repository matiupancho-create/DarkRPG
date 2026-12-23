package com.darkrpg.balance;

/** Todas las fórmulas del mod. Sin dependencias de Minecraft, para poder probarlas. */
public final class Balance {
    public static final int MAX_LEVEL = 100;
    public static final int POINTS_PER_LEVEL = 3;

    private Balance() {}

    public static int xpToNext(int level) {
        return (int) Math.round(40 + 60 * Math.pow(level, 1.7));
    }

    public static int mobLevel(double distance, double blocksPerLevel, int max) {
        return (int) Math.min(max, 1 + Math.floor(Math.max(0, distance) / blocksPerLevel));
    }

    /** Multiplicador por diferencia de nivel: hasta x2,5 arriba; 0 desde 10 niveles abajo. */
    public static double levelDiffFactor(int playerLevel, int mobLevel) {
        int d = mobLevel - playerLevel;
        if (d >= 0) return 1 + 0.10 * Math.min(d, 15);
        if (d >= -2) return 1;
        return Math.max(0, 1 - (-d - 2) / 8.0);
    }

    public static int killXp(int playerLevel, int mobLevel, double mobBaseHealth) {
        double base = 10 + 5 * Math.pow(mobLevel, 1.1);
        double type = Math.max(0.5, Math.min(5, Math.sqrt(mobBaseHealth / 20)));
        double xp = base * type * levelDiffFactor(playerLevel, mobLevel);
        // Una sola muerte nunca da más que un nivel entero.
        return (int) Math.min(xpToNext(playerLevel), Math.round(xp));
    }

    /** Reducción de daño por defensa, con rendimientos decrecientes y tope del 60 %. */
    public static double defenseReduction(double defense) {
        return Math.min(0.60, Math.max(0, defense) / (defense + 100));
    }

    public static double mobHealthMultiplier(int l) { return 1 + 0.06 * (l - 1); }
    public static double mobDamageMultiplier(int l) { return 1 + 0.035 * (l - 1); }
    public static double mobDefense(int l) { return 0.6 * (l - 1); }
    public static double mobSpeedBonus(int l) { return Math.min(0.15, 0.002 * (l - 1)); }
    public static double mobKnockbackResist(int l) { return Math.min(0.4, 0.004 * (l - 1)); }
}
