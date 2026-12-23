package com.darkrpg.event;

import com.darkrpg.Config;
import com.darkrpg.DarkRpg;
import com.darkrpg.balance.Balance;
import com.darkrpg.balance.Stat;
import com.darkrpg.data.MobLevels;
import com.darkrpg.data.Modifiers;
import com.darkrpg.data.PlayerData;
import com.darkrpg.network.Net;
import com.darkrpg.skill.Skill;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingConversionEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = DarkRpg.MODID)
public final class ProgressionEvents {
    private ProgressionEvents() {}

    // ---- Enemigos ----

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent e) {
        Entity entity = e.getEntity();
        if (e.getLevel().isClientSide || !MobLevels.isHostile(entity)) return;
        LivingEntity mob = (LivingEntity) entity;
        boolean fresh = MobLevels.get(mob) == 0;
        if (fresh) MobLevels.set(mob, MobLevels.fromPosition(mob));
        Modifiers.applyMob(mob, MobLevels.get(mob));
        if (fresh) mob.setHealth(mob.getMaxHealth());
    }

    @SubscribeEvent
    public static void onConversion(LivingConversionEvent.Post e) {
        int level = MobLevels.get(e.getEntity());
        LivingEntity out = e.getOutcome();
        if (level == 0 || out.level().isClientSide || !MobLevels.isHostile(out)) return;
        MobLevels.set(out, level);
        Modifiers.applyMob(out, level);
        out.setHealth(out.getMaxHealth());
        Net.broadcastMob(out);
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking e) {
        if (e.getEntity() instanceof ServerPlayer p && MobLevels.get(e.getTarget()) > 0) Net.sendMob(p, e.getTarget());
    }

    // ---- Experiencia ----

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent e) {
        LivingEntity dead = e.getEntity();
        int mobLevel = MobLevels.get(dead);
        if (dead.level().isClientSide || mobLevel == 0) return;
        Entity killer = e.getSource().getEntity();
        if (killer instanceof OwnableEntity pet && pet.getOwner() != null) killer = pet.getOwner();
        if (!(killer instanceof ServerPlayer p) || p instanceof FakePlayer) return;

        PlayerData d = PlayerData.load(p);
        double baseHealth = dead.getAttributeBaseValue(Attributes.MAX_HEALTH);
        int xp = (int) Math.round(Balance.killXp(d.level, mobLevel, baseHealth) * Config.XP_MULTIPLIER.get());
        if (xp <= 0 || d.level >= Balance.MAX_LEVEL) return;
        int gained = d.addXp(xp);
        if (gained > 0) {
            d.mana = d.total(Stat.MANA);
            d.stamina = d.total(Stat.STAMINA);
        }
        d.save(p);
        p.displayClientMessage(Component.literal("+" + xp + " XP"), true);
        if (gained > 0) {
            Modifiers.applyPlayer(p);
            p.sendSystemMessage(Component.literal("¡Has alcanzado el nivel " + d.level + "! (H para asignar puntos)"));
            p.level().playSound(null, p.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1f, 0.7f);
        }
        Net.sync(p);
    }

    // ---- Ciclo de vida del jugador ----

    private static void refresh(ServerPlayer p) {
        Modifiers.applyPlayer(p);
        Net.sync(p);
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            PlayerData.load(p).save(p);
            refresh(p);
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone e) {
        Modifiers.applyPlayer(e.getEntity());
        // Volver del End: conservar la vida que tenía.
        if (!e.isWasDeath()) e.getEntity().setHealth(e.getOriginal().getHealth());
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        if (!e.isEndConquered()) {
            PlayerData d = PlayerData.load(p);
            d.mana = d.total(Stat.MANA);
            d.stamina = d.total(Stat.STAMINA);
            d.save(p);
            Modifiers.applyPlayer(p);
            p.setHealth(p.getMaxHealth());
        }
        refresh(p);
    }

    @SubscribeEvent
    public static void onDimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) refresh(p);
    }

    // ---- Regeneración ----

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p) || !p.isAlive()) return;
        if (p.tickCount % 5 != 0) return;
        PlayerData d = PlayerData.load(p);
        double maxMana = d.total(Stat.MANA), maxStamina = d.total(Stat.STAMINA);
        double mana = d.mana, stamina = d.stamina;
        d.mana = Math.min(maxMana, d.mana + (0.5 + maxMana * 0.02) / 4);
        if (p.level().getGameTime() >= p.getPersistentData().getLong("darkrpg_stamina_wait"))
            d.stamina = Math.min(maxStamina, d.stamina + maxStamina * 0.08 / 4);
        if (d.mana != mana || d.stamina != stamina) {
            d.save(p);
            Net.sync(p);
        }
        if (d.level >= Skill.SECOND_WIND.unlockLevel && p.tickCount % 60 == 0 && p.getHealth() < p.getMaxHealth()
                && p.level().getGameTime() - p.getPersistentData().getLong("darkrpg_last_hurt") >= 100)
            p.heal(1f);
    }
}
