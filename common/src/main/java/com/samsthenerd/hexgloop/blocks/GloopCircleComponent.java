package com.samsthenerd.hexgloop.blocks;

import at.petrak.hexcasting.api.block.circle.BlockCircleComponent;
import at.petrak.hexcasting.api.casting.eval.env.CircleCastEnv;
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage;
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.PatternIota;
import at.petrak.hexcasting.api.casting.math.HexPattern;
import com.mojang.datafixers.util.Pair;
import com.samsthenerd.hexgloop.casting.wehavelociathome.ILociAtHome;
import com.samsthenerd.hexgloop.casting.wehavelociathome.modules.IIotaProviderLocus;
import com.samsthenerd.hexgloop.casting.wehavelociathome.modules.IRedirectLocus;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

/** Shared 0.11 control flow for passive loci, pattern pedestals and remote exits. */
public abstract class GloopCircleComponent extends BlockCircleComponent {
    protected GloopCircleComponent(Settings settings) {
        super(settings);
    }

    public abstract HexPattern getPattern(BlockPos pos, BlockState state, World world);

    @Override
    public ControlFlow acceptControlFlow(CastingImage image, CircleCastEnv env, Direction entered,
                                         BlockPos pos, BlockState state, ServerWorld world) {
        var vm = new CastingVM(image, env);
        if (this instanceof ILociAtHome locus) {
            locus.rawLociCall(pos, state, world, vm);
            if (locus.shouldStopCircle()) {
                var impetus = env.getImpetus();
                if (impetus != null) impetus.postMishap(locus.getStopCircleError());
                return new ControlFlow.Stop();
            }
        }
        Iota value = this instanceof IIotaProviderLocus provider
            ? provider.provideIota(pos, state, world, vm) : null;
        if (!(value instanceof PatternIota)) {
            if (value != null) {
                var current = vm.getImage();
                if (current.getParenCount() > 0) {
                    vm.setImage(current.withNewParenthesized(value, false));
                } else {
                    var stack = new java.util.ArrayList<>(current.getStack());
                    stack.add(value);
                    vm.setImage(current.copy(stack, current.getParenCount(), current.getParenthesized(),
                        current.getEscapeNext(), current.getOpsConsumed(), current.getUserData()));
                }
            }
            HexPattern pattern = getPattern(pos, state, world);
            value = pattern == null ? null : new PatternIota(pattern);
        }
        if (value != null && !vm.queueExecuteAndWrapIota(value, world).getResolutionType().getSuccess()) {
            return new ControlFlow.Stop();
        }
        if (this instanceof IRedirectLocus redirect) {
            var reached = env.circleState().reachedPositions;
            BlockPos target = redirect.forceNextPos(pos, state, world, List.copyOf(reached), reached);
            if (target == null) return new ControlFlow.Continue(vm.getImage(), List.of());
            return new ControlFlow.Continue(vm.getImage(), List.of(Pair.of(target, normalDir(pos, state, world))));
        }
        var exits = possibleExitDirections(pos, state, world);
        exits.remove(entered.getOpposite());
        return new ControlFlow.Continue(vm.getImage(),
            exits.stream().map(dir -> exitPositionFromDirection(pos, dir)).toList());
    }
}
