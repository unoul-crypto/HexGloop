package com.samsthenerd.hexgloop.mixins.mirroritems;

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import javax.annotation.Nullable;

import org.spongepowered.asm.mixin.Mixin;

import com.samsthenerd.hexgloop.casting.mirror.BoundMirror;
import com.samsthenerd.hexgloop.casting.mirror.IMirrorBinder;

import net.minecraft.item.ItemStack;

@Mixin(CastingEnvironment.class)
public class MixinMirrorContext implements IMirrorBinder{
    BoundMirror tempMirror = null;



    public void bindTo(@Nullable BoundMirror mirror, boolean temp){
        if(temp){
            tempMirror = mirror;
        } else {
            if(((CastingEnvironment) (Object) this).getCastingEntity() instanceof IMirrorBinder casterBinder){
                casterBinder.bindTo(mirror);
            }
        }
    }

    @Nullable
    public BoundMirror getBoundMirror(){
        if(tempMirror != null) return tempMirror;
        if(((CastingEnvironment) (Object) this).getCastingEntity() instanceof IMirrorBinder casterBinder){
            return casterBinder.getBoundMirror();
        }
        return null;
    }

    public ItemStack getTrackedStack(){
        if(((CastingEnvironment) (Object) this).getCastingEntity() instanceof IMirrorBinder casterBinder){
            return casterBinder.getTrackedStack();
        }
        return ItemStack.EMPTY;
    }
}
