package com.samsthenerd.hexgloop.casting.mishapprotection;

import at.petrak.hexcasting.api.casting.eval.vm.CastingImage;
import at.petrak.hexcasting.common.casting.actions.eval.OpEval;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.eval.vm.FrameFinishEval;

import org.jetbrains.annotations.NotNull;

import at.petrak.hexcasting.api.casting.castables.Action;
import at.petrak.hexcasting.api.casting.eval.OperationResult;
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation;

public class OpEvalCatchMishap implements Action {
   @NotNull
   public static final OpEvalCatchMishap INSTANCE = new OpEvalCatchMishap();

   public static FrameFinishEval CATCHY_INSTANCE = ((ICatchyFrameEval)(Object)
        ((ICatchyFrameEval)(Object)(FrameFinishEval.INSTANCE)).initFromInstance()).setCatchy(true);

   private OpEvalCatchMishap() {
   }

   @Override
   public OperationResult operate(CastingEnvironment env, CastingImage image, SpellContinuation continuation) {
       // Preserve Hex Casting's instruction conversion, operation cost and tail calls.
       OperationResult result = OpEval.INSTANCE.operate(env, image, continuation);
       SpellContinuation.NotDone evaluation = (SpellContinuation.NotDone) result.getNewContinuation();
       SpellContinuation guarded = evaluation.getNext().pushFrame(CATCHY_INSTANCE).pushFrame(evaluation.getFrame());
       return new OperationResult(result.getNewImage(), result.getSideEffects(), guarded, result.getSound());
   }
}
