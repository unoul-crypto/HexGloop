package com.samsthenerd.hexgloop.mixins.mirroritems;

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.samsthenerd.hexgloop.casting.mirror.SyncedItemHandling;

import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import java.util.function.Predicate;
import net.minecraft.util.Hand;

@Mixin(targets = "at.petrak.hexcasting.common.casting.actions.spells.OpMakeBattery$Spell", remap = false)
public class MixinPhialToEnt {
    @WrapOperation(method = "cast", at = @At(value = "INVOKE",
            target = "Lat/petrak/hexcasting/api/casting/eval/CastingEnvironment;replaceItem(Ljava/util/function/Predicate;Lnet/minecraft/item/ItemStack;Lnet/minecraft/util/Hand;)Z"))
    private boolean hexgloop$replacePhial(CastingEnvironment env, Predicate<ItemStack> matches,
                                         ItemStack stack, Hand hand, Operation<Boolean> original) {
        var caster = env.getCastingEntity();
        if (caster != null && hand != null) {
            ItemEntity entity = SyncedItemHandling.getAlternateEntity(caster, hand, env);
            if (entity != null && matches.test(entity.getStack())) {
                entity.setStack(stack);
                return true;
            }
        }
        return original.call(env, matches, stack, hand);
    }
}
