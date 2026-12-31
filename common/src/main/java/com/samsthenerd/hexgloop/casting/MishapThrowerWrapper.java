package com.samsthenerd.hexgloop.casting;

import at.petrak.hexcasting.api.casting.mishaps.Mishap;

public final class MishapThrowerWrapper {
    private MishapThrowerWrapper() {}

    public static void throwMishap(Mishap mishap) {
        throw mishap;
    }
}
