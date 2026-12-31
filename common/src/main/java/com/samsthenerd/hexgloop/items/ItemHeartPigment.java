package com.samsthenerd.hexgloop.items;

import at.petrak.hexcasting.api.pigment.ColorProvider;
import java.util.UUID;

import at.petrak.hexcasting.api.addldata.ADPigment;
import at.petrak.hexcasting.api.item.PigmentItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;

public class ItemHeartPigment extends Item implements PigmentItem{
    public ItemHeartPigment(Settings properties) {
        super(properties);
    }

    @Override
    public ColorProvider provideColor(ItemStack stack, UUID owner) {
        return new ColorProvider() {
            @Override
            protected int getRawColor(float time, Vec3d position) {
                return ADPigment.morphBetweenColors(getColors(), new Vec3d(0.1, 0.1, 0.1), time / 20 / 20, position);
            }
        };
    }

    public int[] getColors(){
        return new int[]{0x69eb96, 0xeb69d7};
    }

}
