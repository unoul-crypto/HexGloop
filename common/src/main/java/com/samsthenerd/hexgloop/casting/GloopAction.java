package com.samsthenerd.hexgloop.casting;

import at.petrak.hexcasting.api.casting.eval.OperationResult;
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage;
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.common.lib.hex.HexEvalSounds;
import java.util.List;

public final class GloopAction {
    private GloopAction() {}

    /** Replace only the stack. Preserve escaped iotas, parenthesis state and addon data. */
    public static OperationResult withStack(CastingImage image, List<Iota> stack, SpellContinuation continuation) {
        var next = replaceStack(image, stack);
        return new OperationResult(next.withUsedOp(), List.of(), continuation, HexEvalSounds.NORMAL_EXECUTE);
    }

    public static CastingImage replaceStack(CastingImage image, List<Iota> stack) {
        return image.copy(stack, image.getParenCount(), image.getParenthesized(),
            image.getEscapeNext(), image.getOpsConsumed(), image.getUserData());
    }
}
