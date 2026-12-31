package com.samsthenerd.hexgloop.mixins.mishapprotection;
import at.petrak.hexcasting.api.casting.eval.CastResult;
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM;
import at.petrak.hexcasting.api.casting.eval.vm.ContinuationFrame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.samsthenerd.hexgloop.casting.mishapprotection.IMishapStorage;
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation;
import at.petrak.hexcasting.api.casting.eval.sideeffects.OperatorSideEffect;
import net.minecraft.server.world.ServerWorld;
import com.samsthenerd.hexgloop.casting.mishapprotection.CatchMishapFrame;

@Mixin(value = CastingVM.class, remap = false)
public class MixinRedirectMishaps {
    @WrapOperation(method = "queueExecuteAndWrapIotas", at = @At(value = "INVOKE",
            target = "Lat/petrak/hexcasting/api/casting/eval/vm/ContinuationFrame;evaluate(Lat/petrak/hexcasting/api/casting/eval/vm/SpellContinuation;Lnet/minecraft/server/world/ServerWorld;Lat/petrak/hexcasting/api/casting/eval/vm/CastingVM;)Lat/petrak/hexcasting/api/casting/eval/CastResult;"))
    private CastResult hexgloop$catchMishaps(ContinuationFrame frame, SpellContinuation next,
            ServerWorld world, CastingVM vm, Operation<CastResult> original) {
        CastResult result = original.call(frame, next, world, vm);
        for (var effect : result.getSideEffects()) {
            if (!(effect instanceof OperatorSideEffect.DoMishap failure)) continue;
            var env = vm.getEnv();
            ((IMishapStorage) env).setLastMishap(failure.getMishap().errorMessageWithName(env, failure.getErrorCtx()));
            while (next instanceof SpellContinuation.NotDone step) {
                next = step.getNext();
                if (step.getFrame() == CatchMishapFrame.INSTANCE) {
                    return CatchMishapFrame.finish(next, vm, true);
                }
            }
            break;
        }
        // Uncaught failures must still run their normal Hex Casting side effects.
        return result;
    }
}
