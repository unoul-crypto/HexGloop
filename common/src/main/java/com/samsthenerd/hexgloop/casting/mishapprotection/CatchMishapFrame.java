package com.samsthenerd.hexgloop.casting.mishapprotection;

import at.petrak.hexcasting.api.casting.eval.CastResult;
import at.petrak.hexcasting.api.casting.eval.ResolvedPatternType;
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM;
import at.petrak.hexcasting.api.casting.eval.vm.ContinuationFrame;
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation;
import at.petrak.hexcasting.api.casting.iota.BooleanIota;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.NullIota;
import at.petrak.hexcasting.common.lib.hex.HexEvalSounds;
import com.samsthenerd.hexgloop.casting.GloopAction;
import java.util.ArrayList;
import java.util.List;
import kotlin.Pair;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;

/** A separate frame type keeps the catch boundary intact across continuation saves. */
public enum CatchMishapFrame implements ContinuationFrame {
    INSTANCE;

    public static final Type<CatchMishapFrame> TYPE = (tag, world) -> INSTANCE;

    public static CastResult finish(SpellContinuation next, CastingVM vm, boolean failed) {
        var image = vm.getImage();
        var stack = new ArrayList<>(image.getStack());
        stack.add(new BooleanIota(failed));
        return new CastResult(new NullIota(), next, GloopAction.replaceStack(image, stack),
                List.of(), ResolvedPatternType.EVALUATED, HexEvalSounds.NOTHING);
    }

    @Override
    public CastResult evaluate(SpellContinuation next, ServerWorld world, CastingVM vm) {
        return finish(next, vm, false);
    }

    @Override
    public Pair<Boolean, List<Iota>> breakDownwards(List<? extends Iota> stack) {
        return new Pair<>(false, new ArrayList<>(stack));
    }

    @Override public NbtCompound serializeToNBT() { return new NbtCompound(); }
    @Override public int size() { return 0; }
    @Override public Type<?> getType() { return TYPE; }
}
