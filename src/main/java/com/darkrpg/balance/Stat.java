package com.darkrpg.balance;

/** Los doce atributos. Los porcentuales parten de 100. Sin dependencias de Minecraft. */
public enum Stat {
    MAX_HEALTH("Vida máxima", 20, 0.2, 1, 30, ""),
    DEFENSE("Defensa", 0, 0.3, 1.5, 40, ""),
    MELEE_DAMAGE("Daño cuerpo a cuerpo", 100, 0.4, 2, 40, "%"),
    RANGED_DAMAGE("Daño a distancia", 100, 0.4, 2, 40, "%"),
    MAGIC_DAMAGE("Daño mágico", 100, 0.4, 2.5, 40, "%"),
    ATTACK_SPEED("Vel. de ataque", 100, 0.1, 1, 30, "%"),
    RANGED_SPEED("Vel. a distancia", 100, 0.1, 1, 30, "%"),
    MOVE_SPEED("Vel. de movimiento", 100, 0.05, 0.75, 30, "%"),
    JUMP_HEIGHT("Altura de salto", 100, 0.1, 2, 25, "%"),
    KNOCKBACK("Empuje", 100, 0.2, 2, 30, "%"),
    MANA("Maná", 50, 2, 8, 40, ""),
    STAMINA("Estamina", 100, 1, 6, 40, "");

    public final String label, unit;
    public final double base, perLevel, perPoint;
    public final int maxPoints;

    Stat(String label, double base, double perLevel, double perPoint, int maxPoints, String unit) {
        this.label = label; this.base = base; this.perLevel = perLevel;
        this.perPoint = perPoint; this.maxPoints = maxPoints; this.unit = unit;
    }

    public double levelBonus(int level) { return perLevel * (level - 1); }
    public double pointBonus(int points) { return perPoint * points; }
    public double total(int level, int points) { return base + levelBonus(level) + pointBonus(points); }
}
