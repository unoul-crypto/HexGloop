package com.samsthenerd.hexgloop.casting.truenameclassaction;

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import ram.talia.hexal.api.casting.eval.env.WispCastEnv;

public class HexalWispWrapper {
    public static boolean isWisp(CastingEnvironment ctx){
        return ctx instanceof WispCastEnv;
    }
}
