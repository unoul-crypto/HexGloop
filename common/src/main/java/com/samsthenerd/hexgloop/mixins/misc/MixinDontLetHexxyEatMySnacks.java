package com.samsthenerd.hexgloop.mixins.misc;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.api.addldata.ADMediaHolder;
import at.petrak.hexcasting.api.utils.MediaHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.samsthenerd.hexgloop.items.ItemSimpleMediaProvider;

import net.minecraft.item.ItemStack;

@Mixin(value = MediaHelper.class, remap = false)
public abstract class MixinDontLetHexxyEatMySnacks {
    @WrapOperation(method = "scanPlayerForMediaStuff", at = @At(value = "INVOKE",
            remap = false, target = "Lat/petrak/hexcasting/api/HexAPI;findMediaHolder"))
    private static ADMediaHolder hexgloop$filterSnacks(HexAPI api, ItemStack stack, Operation<ADMediaHolder> original) {
        if (stack.getItem() instanceof ItemSimpleMediaProvider provider && !provider.shouldGrabFromInventory(stack)) {
            return null;
        }
        return original.call(api, stack);
    }
}
