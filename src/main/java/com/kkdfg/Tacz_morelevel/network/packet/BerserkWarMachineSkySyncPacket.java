package com.kkdfg.Tacz_morelevel.network.packet;

import com.kkdfg.Tacz_morelevel.client.effect.BerserkWarMachineSkyEffects;
import com.kkdfg.Tacz_morelevel.network.ModNetwork;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

public final class BerserkWarMachineSkySyncPacket {
    private final UUID bossId;
    private final ResourceLocation dimension;
    private final boolean active;

    public BerserkWarMachineSkySyncPacket(UUID bossId, ResourceLocation dimension, boolean active) {
        this.bossId = bossId;
        this.dimension = dimension;
        this.active = active;
    }

    public static void encode(BerserkWarMachineSkySyncPacket msg, FriendlyByteBuf buf) {
        buf.writeUUID(msg.bossId);
        buf.writeResourceLocation(msg.dimension);
        buf.writeBoolean(msg.active);
    }

    public static BerserkWarMachineSkySyncPacket decode(FriendlyByteBuf buf) {
        return new BerserkWarMachineSkySyncPacket(buf.readUUID(), buf.readResourceLocation(), buf.readBoolean());
    }

    public static void handle(BerserkWarMachineSkySyncPacket msg, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context ctx = supplier.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(
                Dist.CLIENT,
                () -> () -> BerserkWarMachineSkyEffects.setActive(msg.bossId, msg.dimension, msg.active)));
        ctx.setPacketHandled(true);
    }

    public static void sendToPlayer(ServerPlayer player, Entity boss, boolean active) {
        ModNetwork.CHANNEL.send(
                PacketDistributor.PLAYER.with(() -> player),
                new BerserkWarMachineSkySyncPacket(boss.getUUID(), boss.level().dimension().location(), active));
    }
}
