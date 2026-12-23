package com.darkrpg.skill;

/** Para añadir una habilidad: una entrada aquí y su efecto en SkillHandler. */
public enum Skill {
    ARCANE_BOLT("Descarga arcana", "Activa (R). 5 de daño mágico a 16 bloques.", 5, true, 20, 0, 40),
    DASH("Impulso", "Activa (V). Te lanza hacia delante.", 8, true, 0, 35, 60),
    SECOND_WIND("Segundo aliento", "Pasiva. Curas 1 cada 3 s tras 5 s sin daño.", 10, false, 0, 0, 0);

    public final String label, description;
    public final int unlockLevel, manaCost, staminaCost, cooldownTicks;
    public final boolean active;

    Skill(String label, String description, int unlockLevel, boolean active, int mana, int stamina, int cooldown) {
        this.label = label; this.description = description; this.unlockLevel = unlockLevel;
        this.active = active; this.manaCost = mana; this.staminaCost = stamina; this.cooldownTicks = cooldown;
    }
}
