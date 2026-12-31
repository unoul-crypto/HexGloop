package com.samsthenerd.hexgloop.loot;

import at.petrak.hexcasting.common.items.storage.ItemScroll;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;

import com.samsthenerd.hexgloop.utils.patternmatching.PatternMatching;
import at.petrak.hexcasting.common.lib.HexLootFunctions;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.condition.LootCondition;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.function.ConditionalLootFunction;
import net.minecraft.loot.function.LootFunctionType;
import net.minecraft.nbt.NbtCompound;

public class SampleHexesFunc extends ConditionalLootFunction {
    public SampleHexesFunc(LootCondition[] lootItemConditions) {
        super(lootItemConditions);
    }

    @Override
    protected ItemStack process(ItemStack stack, LootContext ctx) {
        var rand = ctx.getRandom();
        var choices = PatternMatching.worldPatterns(ctx.getWorld());
        if (choices.isEmpty()) return stack;
        var entry = choices.get(rand.nextInt(choices.size()));
        var tag = new NbtCompound();
        tag.putString(ItemScroll.TAG_OP_ID, entry.key().getValue().toString());
        tag.put(ItemScroll.TAG_PATTERN, entry.pattern().serializeToNBT());

        stack.getOrCreateNbt().copyFrom(tag);

        return stack;
    }

    @Override
    public LootFunctionType getType() {
        return HexLootFunctions.PATTERN_SCROLL;
    }

    public static class Serializer extends ConditionalLootFunction.Serializer<SampleHexesFunc> {
        @Override
        public void toJson(JsonObject json, SampleHexesFunc value, JsonSerializationContext ctx) {
            super.toJson(json, value, ctx);
        }

        @Override
        public SampleHexesFunc fromJson(JsonObject object, JsonDeserializationContext ctx,
            LootCondition[] conditions) {
            return new SampleHexesFunc(conditions);
        }
    }
}
