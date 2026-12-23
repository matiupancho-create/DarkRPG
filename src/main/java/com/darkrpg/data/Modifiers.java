package com.darkrpg.data;

import com.darkrpg.balance.Balance;
import com.darkrpg.balance.Stat;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

/** Aplica estadísticas sobre los atributos nativos. Reaplicar nunca acumula. */
public final class Modifiers {
    private Modifiers() {}

    private static void set(LivingEntity e, Attribute attribute, String name, double value, Operation op) {
        AttributeInstance inst = e.getAttribute(attribute);
        if (inst == null) return;
        UUID id = UUID.nameUUIDFromBytes(("darkrpg:" + name).getBytes(StandardCharsets.UTF_8));
        inst.removeModifier(id);
        if (value != 0) inst.addPermanentModifier(new AttributeModifier(id, "darkrpg " + name, value, op));
    }

    public static void applyPlayer(Player p) {
        PlayerData d = PlayerData.load(p);
        set(p, Attributes.MAX_HEALTH, "health", d.total(Stat.MAX_HEALTH) - Stat.MAX_HEALTH.base, Operation.ADDITION);
        set(p, Attributes.ATTACK_SPEED, "attack_speed", d.factor(Stat.ATTACK_SPEED) - 1, Operation.MULTIPLY_TOTAL);
        set(p, Attributes.MOVEMENT_SPEED, "move_speed", d.factor(Stat.MOVE_SPEED) - 1, Operation.MULTIPLY_TOTAL);
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }

    public static void applyMob(LivingEntity m, int level) {
        set(m, Attributes.MAX_HEALTH, "health", Balance.mobHealthMultiplier(level) - 1, Operation.MULTIPLY_TOTAL);
        set(m, Attributes.MOVEMENT_SPEED, "move_speed", Balance.mobSpeedBonus(level), Operation.MULTIPLY_TOTAL);
        set(m, Attributes.KNOCKBACK_RESISTANCE, "kb_resist", Balance.mobKnockbackResist(level), Operation.ADDITION);
    }
}
