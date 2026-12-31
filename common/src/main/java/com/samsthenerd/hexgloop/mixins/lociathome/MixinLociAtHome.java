package com.samsthenerd.hexgloop.mixins.lociathome;

import at.petrak.hexcasting.api.casting.circles.BlockEntityAbstractImpetus;
import at.petrak.hexcasting.api.casting.circles.CircleExecutionState;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.samsthenerd.hexgloop.casting.wehavelociathome.ILociHandler;
import com.samsthenerd.hexgloop.casting.wehavelociathome.LocusTracker;
import com.samsthenerd.hexgloop.casting.wehavelociathome.modules.ILocusModule;
import java.util.List;
import java.util.Set;
import net.minecraft.util.Pair;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityAbstractImpetus.class)
public abstract class MixinLociAtHome implements ILociHandler {
    @Unique private final LocusTracker hexgloop$tracker = new LocusTracker();
    @Unique private int hexgloop$delay;

    @Override public List<BlockPos> getTrackedBlocks() { return hexgloop$tracker.path(); }
    @Override public Set<BlockPos> getKnownBlocks() { return hexgloop$tracker.visited(); }
    @Override public Set<BlockPos> getCastedBlocks() { return hexgloop$tracker.visited(); }
    @Override public <T extends ILocusModule> List<Pair<BlockPos, T>> getTrackedModuleBlocks(Class<T> type) {
        return hexgloop$tracker.modules(type);
    }

    @WrapOperation(method = "tickExecution", remap = false, at = @At(value = "INVOKE",
        target = "Lat/petrak/hexcasting/api/casting/circles/CircleExecutionState;tick(Lat/petrak/hexcasting/api/casting/circles/BlockEntityAbstractImpetus;)Z"))
    private boolean hexgloop$step(CircleExecutionState state, BlockEntityAbstractImpetus impetus,
                                  Operation<Boolean> original) {
        // Process chains of instant accelerators iteratively, yielding on a loop.
        int maxSteps = Math.max(1, at.petrak.hexcasting.api.mod.HexConfig.server().maxSpellCircleLength());
        for (int step = 0; step < maxSteps; step++) {
            hexgloop$tracker.enter(impetus, state);
            if (!original.call(state, impetus)) return false;
            int base = ((MixinCircleSpeed)(Object)state).hexgloop$baseTickSpeed();
            hexgloop$delay = hexgloop$tracker.delay(impetus, base);
            if (hexgloop$delay >= 0) return true;
        }
        hexgloop$delay = 1;
        return true;
    }

    @ModifyExpressionValue(method = "tickExecution", remap = false, at = @At(value = "INVOKE",
        target = "Lat/petrak/hexcasting/api/casting/circles/CircleExecutionState;getTickSpeed()I"))
    private int hexgloop$schedule(int original) {
        return hexgloop$delay;
    }

    @Inject(method = "endExecution", at = @At("HEAD"), remap = false)
    private void hexgloop$finish(CallbackInfo ci) {
        hexgloop$tracker.finish((BlockEntityAbstractImpetus)(Object)this);
    }
}
