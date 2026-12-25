package com.owner.techdemo.a3industry;

import com.owner.techdemo.TechDemo;
import com.owner.techdemo.a3industry.entity.AbstractVehicleEntity;
import com.owner.techdemo.a3industry.entity.CarEntity;
import com.owner.techdemo.a3industry.entity.PlaneEntity;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.network.PacketByteBuf;

/** 1.3 Alpha 3 — 载具实体类型与服务端权威控制包。 */
public final class A3Entities {

    public static final Identifier CONTROL_PACKET = TechDemo.id("a3i_vehicle_ctrl");

    public static void register() {
        Registry.register(Registries.ENTITY_TYPE, TechDemo.id("a3i_car"), CarEntity.TYPE);
        Registry.register(Registries.ENTITY_TYPE, TechDemo.id("a3i_plane"), PlaneEntity.TYPE);

        ServerPlayNetworking.registerGlobalReceiver(CONTROL_PACKET,
                (MinecraftServer server, ServerPlayerEntity player, ServerPlayNetworkHandler handler,
                 PacketByteBuf buf, PacketSender responseSender) -> {
                    float forward = buf.readFloat();
                    float sideways = buf.readFloat();
                    boolean jump = buf.readBoolean();
                    boolean sneak = buf.readBoolean();
                    server.execute(() -> {
                        if (player.getVehicle() instanceof AbstractVehicleEntity v && v.getControllingPassenger() == player) {
                            v.setControls(forward, sideways, jump, sneak);
                        }
                    });
                });
    }

    private A3Entities() {}
}
