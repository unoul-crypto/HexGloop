package com.samsthenerd.hexgloop.casting.mishapprotection;

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import java.util.ArrayList;
import java.util.List;

import com.samsthenerd.hexgloop.casting.MishapThrowerWrapper;

import at.petrak.hexcasting.api.casting.castables.Action;
import at.petrak.hexcasting.api.casting.eval.OperationResult;
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage;
import com.samsthenerd.hexgloop.casting.GloopAction;
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation;
import at.petrak.hexcasting.api.casting.iota.BooleanIota;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota;
import at.petrak.hexcasting.api.casting.mishaps.MishapNotEnoughArgs;
import net.minecraft.text.Text;

public class OpHahaFunnyAssertQEDGetItLikeTheMathProofLol implements Action {

    public OpHahaFunnyAssertQEDGetItLikeTheMathProofLol(){
    }

    @Override
    public OperationResult operate(CastingEnvironment castingContext, CastingImage image, SpellContinuation continuation) {
        List<Iota> stack = new ArrayList<>(image.getStack());
        if(stack.size() < 1){
            // need to mishap about not enough args
            MishapThrowerWrapper.throwMishap(new MishapNotEnoughArgs(1, 0));
            return GloopAction.withStack(image, stack, continuation);
        }
        Iota firstArg = stack.get(stack.size()-1);
        stack.remove(stack.size()-1); // remove the first iota, whatever it is
        Text mishapLabelText = null;
        boolean shouldMishap = false;
        if(firstArg instanceof BooleanIota bIota){
            shouldMishap = !bIota.getBool();
        } else {
            mishapLabelText = firstArg.display();
            if(stack.size() < 1){
                // need to mishap about lack of second arg
                MishapThrowerWrapper.throwMishap(new MishapNotEnoughArgs(2, 1));
                return GloopAction.withStack(image, stack, continuation);
            }
            Iota secondArg = stack.get(stack.size()-1);
            stack.remove(stack.size()-1); // remove the second iota too if we're checking it
            if(secondArg instanceof BooleanIota bIota2){
                shouldMishap = !bIota2.getBool();
            } else {
                // need to mishap about wrong iota type
                MishapThrowerWrapper.throwMishap(MishapInvalidIota.ofType(secondArg, stack.size()-2, "boolean"));
                return GloopAction.withStack(image, stack, continuation);
            }
        }
        if(shouldMishap){
            MishapThrowerWrapper.throwMishap(new MishapAssertion(mishapLabelText));
        }
        return GloopAction.withStack(image, stack, continuation);
    }
}
