package com.samsthenerd.hexgloop.casting.gloopifact;

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import at.petrak.hexcasting.common.lib.hex.HexEvalSounds;
import java.util.List;

import at.petrak.hexcasting.api.casting.castables.Action;
import at.petrak.hexcasting.api.casting.eval.OperationResult;
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.mishaps.MishapOthersName;
import at.petrak.hexcasting.xplat.IXplatAbstractions;
import net.minecraft.entity.player.PlayerEntity;

public class OpSyncRavenmindGloopifact implements Action {
    private boolean toOrFromStaff; //true if it's syncing gloopifact -> staff, false if it's syncing staff -> gloopifact

    public OpSyncRavenmindGloopifact(boolean toOrFromStaff){
        this.toOrFromStaff = toOrFromStaff;
    }

    @Override
    public OperationResult operate(CastingEnvironment context, CastingImage image, SpellContinuation continuation) {
        GloopifactUtils.assertGloopcasting(context);
        var caster = context.getCaster();
        var platform = IXplatAbstractions.INSTANCE;
        CastingImage staff = platform.getStaffcastVM(caster, context.getOtherHand()).getImage();
        var source = (toOrFromStaff ? image : staff).getUserData();
        var destination = (toOrFromStaff ? staff : image).getUserData();
        String key = HexAPI.RAVENMIND_USERDATA;
        if (source.contains(key)) {
            var data = source.getCompound(key);
            Iota value = IotaType.deserialize(data, context.getWorld());
            PlayerEntity named = MishapOthersName.getTrueNameFromDatum(value, caster);
            if (named != null && named != caster) throw new MishapOthersName(named);
            destination.put(key, data.copy());
        } else {
            destination.remove(key);
        }
        if (toOrFromStaff) platform.setStaffcastImage(caster, staff);
        return new OperationResult(image.withUsedOp(), List.of(), continuation, HexEvalSounds.NORMAL_EXECUTE);
    }
}
