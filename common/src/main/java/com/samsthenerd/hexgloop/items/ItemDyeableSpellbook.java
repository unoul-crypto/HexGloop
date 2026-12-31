package com.samsthenerd.hexgloop.items;


import com.samsthenerd.hexgloop.misc.wnboi.LabelMaker;

import at.petrak.hexcasting.api.HexAPI;
import com.samsthenerd.hexgloop.utils.patternmatching.PatternMatching;
import at.petrak.hexcasting.api.casting.iota.PatternIota;
import at.petrak.hexcasting.common.items.storage.ItemSpellbook;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.DyeableItem;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class ItemDyeableSpellbook extends ItemSpellbook implements DyeableItem{
    public ItemDyeableSpellbook(Settings properties) {
        super(properties);
    }
    
    // silly silly
    @Override
    public int getColor(ItemStack stack){
        return DyeableItem.super.getColor(stack);
    }

    public ItemStack ancientSpellbook() {
        ItemStack stack = new ItemStack(this);
        stack.getOrCreateNbt().putBoolean(GREAT_HOLDER_TAG, true);
        setColor(stack, 0x837b67);
        stack.setCustomName(Text.translatable("item.hexgloop.ancient_spellbook"));
        return stack;
    }


    // gets the iota color -- ok guess this doesn't work either. just hard crashes. just use the one in utils
    // this will be staying as a monument to our failures though
    // public int getIotaColor(ItemStack stack){
    //     return super.getColor(stack);
    // }

    public static final String GREAT_HOLDER_TAG = "great_holder";

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if(!(stack.getItem() instanceof LabelyItem lItem)) return super.use(world, user, hand);
        if(world instanceof ServerWorld sWorld && stack.getNbt() != null 
        && stack.getNbt().contains(GREAT_HOLDER_TAG) && stack.getNbt().getBoolean(GREAT_HOLDER_TAG)){
            var allGreatSpells = PatternMatching.worldPatterns(sWorld);
            for (var greatSpell : allGreatSpells) {
                PatternIota thisIotaPattern = new PatternIota(greatSpell.pattern());
                writeDatum(stack, thisIotaPattern);
                stack.setCustomName(HexAPI.instance().getActionI18n(greatSpell.key(), true));
                lItem.putLabel(stack, LabelMaker.fromIota(thisIotaPattern).toNbt());
                setSealed(stack, true);
                inventoryTick(stack, world, user, hand == Hand.MAIN_HAND ? user.getInventory().selectedSlot : PlayerInventory.OFF_HAND_SLOT, false);
                rotatePageIdx(stack, true);
            }
            for(int i = 0; i < allGreatSpells.size(); i++){
                rotatePageIdx(stack, false);
            }
            stack.getNbt().putBoolean(GREAT_HOLDER_TAG, false); // just do it once i guess idk
        }
        return super.use(world, user, hand);
    }
}
