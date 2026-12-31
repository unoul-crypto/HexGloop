package com.samsthenerd.hexgloop.mixins.mirroritems;

import at.petrak.hexcasting.common.lib.HexAttributes;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.samsthenerd.hexgloop.casting.HexGloopDiscoverers;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class MixinReflectedLens {
    @ModifyReturnValue(method = "getAttributeValue(Lnet/minecraft/entity/attribute/EntityAttribute;)D", at = @At("RETURN"))
    private double hexgloop$zoom(double value, EntityAttribute attribute) {
        if (!((Object)this instanceof PlayerEntity player)) return value;
        if (attribute == HexAttributes.GRID_ZOOM) {
            float scale = HexGloopDiscoverers.getReflectedGridScaleModifier(player);
            if (HexGloopDiscoverers.isOnThinkingCarpet(player)) scale *= 0.9f;
            return value / scale;
        }
        if (attribute == HexAttributes.SCRY_SIGHT && HexGloopDiscoverers.hasReflectedLens(player)) {
            return value + 1;
        }
        return value;
    }
}
