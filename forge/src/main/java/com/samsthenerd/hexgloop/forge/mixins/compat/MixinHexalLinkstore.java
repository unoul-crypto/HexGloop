package com.samsthenerd.hexgloop.forge.mixins.compat;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import ram.talia.hexal.api.linkable.PlayerLinkstore;

/** Mohist can fire a final player tick after Hexal 0.3.1 has removed the player's linkstore. */
@Pseudo
@Mixin(targets = "ram.talia.hexal.forge.eventhandlers.PlayerLinkstoreEventHandler", remap = false)
public abstract class MixinHexalLinkstore {
    @WrapWithCondition(method = "serverTick", require = 0, at = @At(value = "INVOKE",
            target = "Lram/talia/hexal/api/linkable/PlayerLinkstore;checkLinks()V"))
    private static boolean hexgloop$hasLinkstore(PlayerLinkstore store) {
        return store != null;
    }
}
