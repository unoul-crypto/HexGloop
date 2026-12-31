package com.samsthenerd.hexgloop.mixins.lociathome;

import at.petrak.hexcasting.api.casting.eval.env.CircleCastEnv;
import com.samsthenerd.hexgloop.casting.wehavelociathome.ILociHandler;
import com.samsthenerd.hexgloop.casting.wehavelociathome.LociUtils;
import com.samsthenerd.hexgloop.casting.wehavelociathome.modules.IMediaProviderLocus;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.samsthenerd.hexgloop.casting.HexGloopDiscoverers;
import net.minecraft.item.ItemStack;
import java.util.ArrayList;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CircleCastEnv.class)
public abstract class MixinCircleMedia {
    @ModifyReturnValue(method = "getUsableStacks", at = @At("RETURN"), remap = false)
    private List<ItemStack> hexgloop$includeChestContents(List<ItemStack> original) {
        var extras = HexGloopDiscoverers.getItemLoci((CircleCastEnv)(Object)this);
        if (extras.isEmpty()) return original;
        var result = new ArrayList<>(original);
        result.addAll(extras);
        return result;
    }

    @Inject(method = "extractMediaEnvironment", at = @At("HEAD"), cancellable = true, remap = false)
    private void hexgloop$useLocusMedia(long cost, boolean simulate, CallbackInfoReturnable<Long> cir) {
        var impetus = ((CircleCastEnv)(Object)this).getImpetus();
        if (impetus != null && !ILociHandler.get(impetus).getTrackedModuleBlocks(IMediaProviderLocus.class).isEmpty()) {
            cir.setReturnValue(LociUtils.withdrawCircleMedia(impetus, cost, true, simulate));
        }
    }
}
