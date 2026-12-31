package com.samsthenerd.hexgloop.casting.redstone;

import at.petrak.hexcasting.api.casting.OperatorUtils;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import java.util.List;

import at.petrak.hexcasting.api.casting.castables.ConstMediaAction;
import at.petrak.hexcasting.api.casting.iota.DoubleIota;
import at.petrak.hexcasting.api.casting.iota.Iota;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;

public class OpGetComparator implements ConstMediaAction {
    private boolean onlyRedstone;

    // if onlyRedstone it will only read actual redstone power, not comparator values
    public OpGetComparator(boolean onlyRedstone){
        this.onlyRedstone = onlyRedstone;
    }

    @Override
    public int getArgc(){ return 1;}

    @Override
    public long getMediaCost(){
        return 0;
    }

    @Override
    public List<Iota> execute(List<? extends Iota> args, CastingEnvironment context){
        BlockPos pos = OperatorUtils.getBlockPos(args, 0, getArgc());
        context.assertPosInRange(pos);
        int power = context.getWorld().getReceivedRedstonePower(pos);
        if(!onlyRedstone){
            BlockState state = context.getWorld().getBlockState(pos);
            if(state.hasComparatorOutput()){
                power = state.getComparatorOutput(context.getWorld(), pos);
            }
        }
        return List.of(new DoubleIota(power));
    }

}
