package com.samsthenerd.hexgloop.casting.dimensions;

import at.petrak.hexcasting.api.casting.OperatorUtils;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import java.util.List;

import at.petrak.hexcasting.api.casting.castables.ConstMediaAction;
import at.petrak.hexcasting.api.casting.iota.BooleanIota;
import at.petrak.hexcasting.api.casting.iota.Iota;
import net.minecraft.entity.Entity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.world.World;

public class OpIsInDimension implements ConstMediaAction {
    private RegistryKey<World> worldRef;

    public OpIsInDimension(RegistryKey<World> worldRef){
        this.worldRef = worldRef;
    }

    @Override
    public int getArgc(){ return 1;}

    @Override
    public long getMediaCost(){
        return 0;
    }

    @Override
    public List<Iota> execute(List<? extends Iota> args, CastingEnvironment context){
        Entity entity = OperatorUtils.getEntity(args, 0, getArgc());
        // entity should be nonnull from getEntity
        Boolean isInDim = entity.getWorld().getRegistryKey() == worldRef;

        return List.of(new BooleanIota(isInDim));
    }

}
