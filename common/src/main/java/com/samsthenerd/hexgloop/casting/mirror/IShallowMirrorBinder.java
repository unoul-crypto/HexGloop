package com.samsthenerd.hexgloop.casting.mirror;

import net.minecraft.item.ItemStack;

public interface IShallowMirrorBinder {
    ItemStack getTrackedStack();

    interface PlayerTracker extends IShallowMirrorBinder {
        void hexgloop$setTrackedStack(ItemStack stack);
    }
}
