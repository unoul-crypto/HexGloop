package com.samsthenerd.hexgloop.compat.hexal;

import javax.annotation.Nullable;

import com.samsthenerd.hexgloop.misc.wnboi.LabelMaker;
import com.samsthenerd.hexgloop.misc.wnboi.LabelMaker.Label;
import com.samsthenerd.hexgloop.misc.wnboi.LabelTypes.ItemLabel;

import at.petrak.hexcasting.api.casting.iota.Iota;
import net.minecraft.item.ItemStack;
import ram.talia.hexal.api.casting.iota.MoteIota;

public class HexalLabels {
    public static void register(){
        LabelMaker.registerIotaLabelFunction(MoteIota.TYPE, HexalLabels::moteToLabel);
    }

    @Nullable
    public static Label moteToLabel(Iota iota){
        if(!(iota instanceof MoteIota)) return null;
        MoteIota moteIota = (MoteIota) iota;
        ItemStack stack = moteIota.getRecord().toStack((int)Math.min(moteIota.getCount(), 64));
        return new ItemLabel(stack);
    }

}
