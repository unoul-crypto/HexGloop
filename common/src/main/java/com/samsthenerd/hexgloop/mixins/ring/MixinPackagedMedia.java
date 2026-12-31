package com.samsthenerd.hexgloop.mixins.ring;

import at.petrak.hexcasting.api.casting.eval.env.PackagedItemCastEnv;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.samsthenerd.hexgloop.casting.IContextHelper;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PackagedItemCastEnv.class)
public abstract class MixinPackagedMedia {
    @ModifyExpressionValue(method = "extractMediaEnvironment", remap = false,
            at = @At(value = "INVOKE", remap = true,
                    target = "Lnet/minecraft/server/network/ServerPlayerEntity;getStackInHand(Lnet/minecraft/util/Hand;)Lnet/minecraft/item/ItemStack;"))
    private ItemStack hexgloop$castingStack(ItemStack original) {
        var helper = (IContextHelper) this;
        if (helper.isKitty()) return helper.getKitty();
        if (helper.isFrogCasting()) return helper.getFrog();
        return original;
    }
}
