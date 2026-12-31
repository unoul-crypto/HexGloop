package com.samsthenerd.hexgloop.utils;

import java.util.Map;
import java.util.UUID;

import com.mojang.authlib.GameProfile;
import com.samsthenerd.hexgloop.mixins.misc.MixinAccessClientAdvancementProgress;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.api.misc.DiscoveryHandlers;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementProgress;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientAdvancementManager;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

public class ClientUtils {
    public static PlayerEntity makeOtherClientPlayer(UUID uuid){
        return new OtherClientPlayerEntity(MinecraftClient.getInstance().world, 
                        new GameProfile(uuid, ""));
    }

    public static World getClientWorld(){
        return MinecraftClient.getInstance().world;
    }

    @OnlyIn(Dist.CLIENT)
    public static boolean shouldShowReflected(){
        return MinecraftClient.getInstance().player.getAttributeValue(at.petrak.hexcasting.common.lib.HexAttributes.SCRY_SIGHT) > 0;
    }

    // doesn't account for enlightenment modifiers, rip i guess
    public static boolean isEnlightened(){
        ClientAdvancementManager manager = MinecraftClient.getInstance().getNetworkHandler().getAdvancementHandler();
        if(manager instanceof MixinAccessClientAdvancementProgress progressHolder){
            Map<Advancement, AdvancementProgress> progresses = progressHolder.getAdvancementProgresses();
            Advancement enlightenment = manager.getManager().get(HexAPI.modLoc("enlightenment"));
            if(progresses.containsKey(enlightenment)){
                return progresses.get(enlightenment).isDone();
            }
        }
        return false;
    }

    public static float getClientTime(){
        return MinecraftClient.getInstance().getTickDelta() + MinecraftClient.getInstance().player.getWorld().getTime();
    }
}
