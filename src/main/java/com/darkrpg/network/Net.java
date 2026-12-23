package com.darkrpg.network;

import com.darkrpg.DarkRpg;
import com.darkrpg.balance.Stat;
import com.darkrpg.client.ClientPackets;
import com.darkrpg.data.MobLevels;
import com.darkrpg.data.Modifiers;
import com.darkrpg.data.PlayerData;
import com.darkrpg.skill.Skill;
import com.darkrpg.skill.SkillHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/** El cliente solo envía intenciones (qué botón pulsó); nunca valores. */
public final class Net {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(DarkRpg.MODID, "main"), () -> VERSION, VERSION::equals, VERSION::equals);

    public record SyncPlayer(CompoundTag data) {}
    public record SyncMob(int entityId, int level) {}
    public record Allocate(int stat) {}
    public record UseSkill(int skill) {}

    private Net() {}

    public static void register() {
        CHANNEL.messageBuilder(SyncPlayer.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((SyncPlayer m, FriendlyByteBuf b) -> b.writeNbt(m.data()))
                .decoder(b -> new SyncPlayer(b.readNbt()))
                .consumerMainThread((m, ctx) -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                        () -> () -> ClientPackets.player(m.data())))
                .add();
        CHANNEL.messageBuilder(SyncMob.class, 1, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((SyncMob m, FriendlyByteBuf b) -> { b.writeVarInt(m.entityId()); b.writeVarInt(m.level()); })
                .decoder(b -> new SyncMob(b.readVarInt(), b.readVarInt()))
                .consumerMainThread((m, ctx) -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                        () -> () -> ClientPackets.mob(m.entityId(), m.level())))
                .add();
        CHANNEL.messageBuilder(Allocate.class, 2, NetworkDirection.PLAY_TO_SERVER)
                .encoder((Allocate m, FriendlyByteBuf b) -> b.writeVarInt(m.stat()))
                .decoder(b -> new Allocate(b.readVarInt()))
                .consumerMainThread((m, ctx) -> {
                    ServerPlayer p = ctx.get().getSender();
                    if (p == null || !p.isAlive() || m.stat() < 0 || m.stat() >= Stat.values().length) return;
                    PlayerData d = PlayerData.load(p);
                    Stat s = Stat.values()[m.stat()];
                    double before = d.total(s);
                    if (!d.allocate(s)) return;
                    if (s == Stat.MANA) d.mana += d.total(s) - before;
                    if (s == Stat.STAMINA) d.stamina += d.total(s) - before;
                    d.save(p);
                    Modifiers.applyPlayer(p);
                    sync(p);
                })
                .add();
        CHANNEL.messageBuilder(UseSkill.class, 3, NetworkDirection.PLAY_TO_SERVER)
                .encoder((UseSkill m, FriendlyByteBuf b) -> b.writeVarInt(m.skill()))
                .decoder(b -> new UseSkill(b.readVarInt()))
                .consumerMainThread((m, ctx) -> {
                    ServerPlayer p = ctx.get().getSender();
                    if (p != null && m.skill() >= 0 && m.skill() < Skill.values().length)
                        SkillHandler.use(p, Skill.values()[m.skill()]);
                })
                .add();
    }

    public static void sync(ServerPlayer p) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), new SyncPlayer(PlayerData.load(p).write()));
    }

    public static void sendMob(ServerPlayer to, Entity mob) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> to), new SyncMob(mob.getId(), MobLevels.get(mob)));
    }

    public static void broadcastMob(Entity mob) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> mob), new SyncMob(mob.getId(), MobLevels.get(mob)));
    }
}
