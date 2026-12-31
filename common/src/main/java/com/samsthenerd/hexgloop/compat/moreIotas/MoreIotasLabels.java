package com.samsthenerd.hexgloop.compat.moreIotas;

import javax.annotation.Nullable;
import com.mojang.datafixers.util.Either;
import com.samsthenerd.hexgloop.misc.wnboi.LabelTypes.ItemLabel;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import ram.talia.moreiotas.api.casting.iota.ItemTypeIota;

import com.samsthenerd.hexgloop.misc.wnboi.LabelMaker;
import com.samsthenerd.hexgloop.misc.wnboi.LabelMaker.Label;
import com.samsthenerd.hexgloop.misc.wnboi.LabelTypes.TextLabel;

import at.petrak.hexcasting.api.casting.iota.Iota;
import net.minecraft.text.Text;
import ram.talia.moreiotas.api.casting.iota.StringIota;

public class MoreIotasLabels {
    public static void register(){
        LabelMaker.registerIotaLabelFunction(ItemTypeIota.TYPE, MoreIotasLabels::itemTypeToLabel);
        LabelMaker.registerIotaLabelFunction(StringIota.TYPE, MoreIotasLabels::stringToLabel);
    }

    @Nullable
    public static Label stringToLabel(Iota iota){
        if(!(iota instanceof StringIota)) return null;
        StringIota stringIota = (StringIota) iota;
        return new TextLabel(Text.literal(stringIota.getString()));
    }

    @Nullable
    public static Label itemTypeToLabel(Iota iota){
        if(!(iota instanceof ItemTypeIota)) return null;
        ItemTypeIota typeIota = (ItemTypeIota) iota;
        Either<Item, Block> itemOrBlock = typeIota.getEither();
        if(itemOrBlock.left().isPresent()){
            return new ItemLabel(itemOrBlock.left().get().getDefaultStack());
        } else {
            return new ItemLabel(itemOrBlock.right().get().asItem().getDefaultStack());
        }
    }
}
