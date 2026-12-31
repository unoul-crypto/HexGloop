package com.samsthenerd.hexgloop.mixins.mirroritems;

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment.HeldItemInfo;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment.StackDiscoveryMode;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.samsthenerd.hexgloop.casting.mirror.SyncedItemHandling;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = CastingEnvironment.class, remap = false)
public abstract class MixinMirrorStacks {
    @ModifyReturnValue(method = "getPrimaryStacksForPlayer", at = @At("RETURN"))
    private List<HeldItemInfo> hexgloop$reflectHands(List<HeldItemInfo> items, Hand castingHand,
                                                    ServerPlayerEntity caster) {
        var env = (CastingEnvironment) (Object) this;
        var reflected = new ArrayList<HeldItemInfo>(items.size());
        for (var item : items) {
            var stack = item.hand() == null ? null : SyncedItemHandling.getAlternateHandStack(caster, item.hand(), env);
            reflected.add(stack == null ? item : new HeldItemInfo(stack, item.hand()));
        }
        return reflected;
    }

    @ModifyReturnValue(method = "getUsableStacksForPlayer", at = @At("RETURN"))
    private List<ItemStack> hexgloop$includeReflectedItems(List<ItemStack> items, StackDiscoveryMode mode,
                                                         Hand castingHand, ServerPlayerEntity caster) {
        var env = (CastingEnvironment) (Object) this;
        var result = new ArrayList<>(items);
        for (var hand : Hand.values()) {
            var stack = SyncedItemHandling.getAlternateHandStack(caster, hand, env);
            if (stack != null && !stack.isEmpty() && !result.contains(stack)) result.add(0, stack);
        }
        return result;
    }

    @Inject(method = "replaceItemForPlayer", at = @At("HEAD"), cancellable = true)
    private void hexgloop$replaceReflectedItem(Predicate<ItemStack> matches, ItemStack replacement, Hand hand,
                                               ServerPlayerEntity caster, CallbackInfoReturnable<Boolean> cir) {
        if (caster == null || hand == null) return;
        var entity = SyncedItemHandling.getAlternateEntity(caster, hand, (CastingEnvironment) (Object) this);
        if (entity != null && matches.test(entity.getStack())) {
            entity.setStack(replacement);
            cir.setReturnValue(true);
        }
    }
}
