package com.samsthenerd.hexgloop.mixins.vibrations;

import at.petrak.hexcasting.api.casting.eval.vm.CastingVM;
import com.samsthenerd.hexgloop.misc.HexGloopGameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = CastingVM.class, remap = false)
public class MixinCustomCastingEvent {
    @Inject(method = "queueExecuteAndWrapIotas", at = @At("RETURN"))
    private void hexgloop$emitCastingVibration(CallbackInfoReturnable<?> cir) {
        var env = ((CastingVM) (Object) this).getEnv();
        var caster = env.getCastingEntity();
        if (caster != null) {
            env.getWorld().emitGameEvent(caster, HexGloopGameEvents.CASTING_EVENT.get(), caster.getPos());
        }
    }
}
