package com.darkrpg.event;

import com.darkrpg.DarkRpg;
import com.darkrpg.balance.Balance;
import com.darkrpg.balance.Stat;
import com.darkrpg.data.MobLevels;
import com.darkrpg.data.PlayerData;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.UseAnim;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = DarkRpg.MODID)
public final class CombatEvents {
    private CombatEvents() {}

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent e) {
        LivingEntity target = e.getEntity();
        if (target.level().isClientSide) return;
        DamageSource src = e.getSource();
        double amount = e.getAmount();

        // Ofensiva
        if (src.getEntity() instanceof Player p) {
            PlayerData d = PlayerData.load(p);
            if (src.is(DamageTypes.MAGIC) || src.is(DamageTypes.INDIRECT_MAGIC)) amount *= d.factor(Stat.MAGIC_DAMAGE);
            else if (src.getDirectEntity() instanceof Projectile) amount *= d.factor(Stat.RANGED_DAMAGE);
            else if (src.is(DamageTypes.PLAYER_ATTACK)) amount *= d.factor(Stat.MELEE_DAMAGE);
        } else if (src.getEntity() != null && MobLevels.get(src.getEntity()) > 0) {
            amount *= Balance.mobDamageMultiplier(MobLevels.get(src.getEntity()));
        }

        // Defensa
        if (!src.is(DamageTypeTags.BYPASSES_ARMOR)) {
            double defense = 0;
            if (target instanceof Player p) defense = PlayerData.load(p).total(Stat.DEFENSE);
            else if (MobLevels.get(target) > 0) defense = Balance.mobDefense(MobLevels.get(target));
            amount *= 1 - Balance.defenseReduction(defense);
        }

        if (target instanceof Player) target.getPersistentData().putLong("darkrpg_last_hurt", target.level().getGameTime());
        e.setAmount((float) amount);
    }

    @SubscribeEvent
    public static void onKnockback(LivingKnockBackEvent e) {
        LivingEntity t = e.getEntity();
        if (t.getLastHurtByMob() instanceof Player p && t.tickCount - t.getLastHurtByMobTimestamp() <= 1)
            e.setStrength((float) (e.getStrength() * PlayerData.load(p).factor(Stat.KNOCKBACK)));
    }

    /** El salto se calcula en el cliente. La altura crece con el cuadrado de la velocidad. */
    @SubscribeEvent
    public static void onJump(LivingEvent.LivingJumpEvent e) {
        if (!(e.getEntity() instanceof Player p)) return;
        double f = Math.sqrt(PlayerData.load(p).factor(Stat.JUMP_HEIGHT));
        var v = p.getDeltaMovement();
        p.setDeltaMovement(v.x, v.y * f, v.z);
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent e) {
        if (e.getEntity() instanceof Player p) {
            double extra = 1.25 * (PlayerData.load(p).factor(Stat.JUMP_HEIGHT) - 1);
            e.setDistance((float) Math.max(0, e.getDistance() - extra));
        }
    }

    /** Carga de arcos, ballestas y tridentes. */
    @SubscribeEvent
    public static void onUseTick(LivingEntityUseItemEvent.Tick e) {
        if (!(e.getEntity() instanceof Player p)) return;
        UseAnim anim = e.getItem().getUseAnimation();
        if (anim != UseAnim.BOW && anim != UseAnim.CROSSBOW && anim != UseAnim.SPEAR) return;
        double extra = PlayerData.load(p).factor(Stat.RANGED_SPEED) - 1;
        int ticks = (int) Math.floor(p.tickCount * extra) - (int) Math.floor((p.tickCount - 1) * extra);
        if (ticks > 0) e.setDuration(Math.max(1, e.getDuration() - ticks));
    }
}
