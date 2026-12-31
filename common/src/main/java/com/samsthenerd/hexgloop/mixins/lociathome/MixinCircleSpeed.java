package com.samsthenerd.hexgloop.mixins.lociathome;

import at.petrak.hexcasting.api.casting.circles.CircleExecutionState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(CircleExecutionState.class)
public interface MixinCircleSpeed {
    @Invoker(value = "getTickSpeed", remap = false)
    int hexgloop$baseTickSpeed();
}
