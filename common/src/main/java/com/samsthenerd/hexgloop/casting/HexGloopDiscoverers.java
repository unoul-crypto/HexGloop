package com.samsthenerd.hexgloop.casting;

import java.util.ArrayList;
import java.util.List;

import com.samsthenerd.hexgloop.blocks.BlockThinkingCarpet;
import com.samsthenerd.hexgloop.casting.mirror.SyncedItemHandling;
import com.samsthenerd.hexgloop.casting.wehavelociathome.ILociHandler;
import com.samsthenerd.hexgloop.casting.wehavelociathome.modules.IItemProviderLocus;

import at.petrak.hexcasting.api.misc.DiscoveryHandlers;
import at.petrak.hexcasting.api.casting.eval.env.CircleCastEnv;
import at.petrak.hexcasting.common.items.ItemLens;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.Pair;

public class HexGloopDiscoverers {
    public static void init(){
        DiscoveryHandlers.addExtraEquipmentDiscoverer(player -> {
            if (!(player instanceof ServerPlayerEntity)) return List.of();
            var items = new ArrayList<ItemStack>(2);
            for (Hand hand : Hand.values()) {
                var reflected = SyncedItemHandling.getAlternateHandStack(player, hand, null);
                if (reflected != null && !reflected.isEmpty() && !items.contains(reflected)) items.add(reflected);
            }
            return items;
        });
    }

    public static List<ItemStack> getItemLoci(CircleCastEnv env) {
        var items = new ArrayList<ItemStack>();
        var impetus = env.getImpetus();
        if (impetus == null) return items;
        var providers = ILociHandler.get(impetus).getTrackedModuleBlocks(IItemProviderLocus.class);
        for (var entry : providers) {
            for (var stack : entry.getRight().getProvidedItems(entry.getLeft(), env.getWorld(), impetus)) {
                if (!stack.isEmpty()) items.add(stack);
            }
        }
        return items;
    }

    public static boolean hasReflectedLens(PlayerEntity player){
        return getReflectedGridScaleModifier(player) < 1;
    }

    public static float getReflectedGridScaleModifier(PlayerEntity player){
        ItemStack mainAlt = ItemStack.EMPTY;
        ItemStack offAlt = ItemStack.EMPTY;
        if(player instanceof ServerPlayerEntity sPlayer){
            mainAlt = SyncedItemHandling.getAlternateHandStack(sPlayer, Hand.MAIN_HAND, null);
            offAlt = SyncedItemHandling.getAlternateHandStack(sPlayer, Hand.OFF_HAND, null);
        } else {
            Pair<ItemStack, Boolean> mainRes = SyncedItemHandling.getAlternateStackClient(player, Hand.MAIN_HAND);
            mainAlt = mainRes == null ? ItemStack.EMPTY : mainRes.getLeft();
            Pair<ItemStack, Boolean> offRes = SyncedItemHandling.getAlternateStackClient(player, Hand.OFF_HAND);
            offAlt = offRes == null ? ItemStack.EMPTY : offRes.getLeft();
        }
        mainAlt = mainAlt == null ? ItemStack.EMPTY : mainAlt;
        offAlt = offAlt == null ? ItemStack.EMPTY : offAlt;
        float scale = 1;
        if(mainAlt.getItem() instanceof ItemLens){
            scale *= 0.75;
        }
        if(mainAlt != offAlt && offAlt.getItem() instanceof ItemLens){
            scale *= 0.75;
        }
        return scale;
    }

    
    public static boolean isOnThinkingCarpet(PlayerEntity player){
        return player.getWorld().getBlockState(player.getBlockPos()).getBlock() instanceof BlockThinkingCarpet;
    }
}
