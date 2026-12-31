package com.samsthenerd.hexgloop.mixins.recipes;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.item.ItemStack;

@Mixin(targets="at.petrak.hexcasting.common.casting.actions.spells.OpMakePackagedSpell$Spell", remap = false)
public class MixinSplitCastingCost {

    @Shadow
    @Final
    private ItemStack stack;


    @WrapOperation(method = "cast", at = @At(value = "INVOKE",
            remap = false, target = "Lat/petrak/hexcasting/api/utils/MediaHelper;extractMedia$default"))
    private long hexgloop$splitMediaCost(ItemStack mediaStack, long cost, boolean battery, boolean simulate,
                                         int mask, Object marker, Operation<Long> original) {
        long media = original.call(mediaStack, cost, battery, simulate, mask, marker);
        return media / Math.max(1, stack.getCount());
    }
}
