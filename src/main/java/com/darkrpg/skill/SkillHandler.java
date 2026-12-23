package com.darkrpg.skill;

import com.darkrpg.data.PlayerData;
import com.darkrpg.network.Net;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/** Se ejecuta siempre en el servidor, que valida nivel, recursos y enfriamiento. */
public final class SkillHandler {
    private SkillHandler() {}

    public static void use(ServerPlayer p, Skill skill) {
        if (!skill.active || !p.isAlive() || p.isSpectator()) return;
        PlayerData d = PlayerData.load(p);
        long now = p.level().getGameTime();
        String cd = "darkrpg_cd_" + skill.name();
        if (d.level < skill.unlockLevel || d.mana < skill.manaCost || d.stamina < skill.staminaCost) return;
        if (now < p.getPersistentData().getLong(cd)) return;

        d.mana -= skill.manaCost;
        d.stamina -= skill.staminaCost;
        d.save(p);
        p.getPersistentData().putLong(cd, now + skill.cooldownTicks);
        if (skill.staminaCost > 0) p.getPersistentData().putLong("darkrpg_stamina_wait", now + 40);

        switch (skill) {
            case ARCANE_BOLT -> arcaneBolt(p);
            case DASH -> dash(p);
            default -> { }
        }
        Net.sync(p);
    }

    private static void arcaneBolt(ServerPlayer p) {
        Vec3 start = p.getEyePosition();
        Vec3 look = p.getLookAngle();
        Vec3 end = p.pick(16, 1f, false).getLocation(); // los bloques frenan el rayo
        AABB box = p.getBoundingBox().expandTowards(look.scale(16)).inflate(1);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(p, start, end, box,
                (Entity e) -> e instanceof LivingEntity && e.isPickable() && !e.isSpectator(),
                start.distanceToSqr(end));
        Vec3 to = hit != null ? hit.getEntity().getBoundingBox().getCenter() : end;
        for (int i = 1; i <= 24; i++) {
            Vec3 v = start.lerp(to, i / 24.0);
            p.serverLevel().sendParticles(ParticleTypes.WITCH, v.x, v.y - 0.2, v.z, 2, 0.02, 0.02, 0.02, 0);
        }
        p.level().playSound(null, p.blockPosition(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS, 0.7f, 1.4f);
        // El multiplicador de daño mágico se aplica en CombatEvents.
        if (hit != null) hit.getEntity().hurt(p.damageSources().indirectMagic(p, p), 5f);
    }

    private static void dash(ServerPlayer p) {
        Vec3 look = p.getLookAngle();
        Vec3 dir = new Vec3(look.x, 0, look.z).normalize().scale(1.2);
        p.setDeltaMovement(dir.x, 0.35, dir.z);
        p.hurtMarked = true; // envía la velocidad al cliente
        p.level().playSound(null, p.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.PLAYERS, 0.5f, 1.6f);
    }
}
