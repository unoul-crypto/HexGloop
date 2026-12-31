package com.samsthenerd.hexgloop.mixins.lociathome;

import at.petrak.hexcasting.api.casting.circles.BlockEntityAbstractImpetus;
import at.petrak.hexcasting.api.casting.circles.CircleExecutionState;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.samsthenerd.hexgloop.casting.wehavelociathome.modules.IRedirectLocus;
import java.util.List;
import java.util.Set;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CircleExecutionState.class)
public interface MixinCirclePath {
    @org.spongepowered.asm.mixin.gen.Invoker(value = "getTickSpeed", remap = false)
    int hexgloop$baseTickSpeed();

    // The preflight scan must include remote exits in the circle's bounding box.
    @WrapOperation(method = "createNew", remap = false, at = @At(value = "INVOKE", remap = true,
        target = "Lnet/minecraft/util/math/BlockPos;offset(Lnet/minecraft/util/math/Direction;)Lnet/minecraft/util/math/BlockPos;",
        ordinal = 1))
    private static BlockPos hexgloop$scanExit(BlockPos pos, Direction dir, Operation<BlockPos> original,
                                             BlockEntityAbstractImpetus impetus) {
        var world = impetus.getWorld();
        var state = world.getBlockState(pos);
        if (state.getBlock() instanceof IRedirectLocus redirect) {
            BlockPos target = redirect.forceNextPos(pos, state, world, List.of(), Set.of());
            if (target != null) return target;
        }
        return original.call(pos, dir);
    }
}
