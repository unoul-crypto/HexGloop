package com.samsthenerd.hexgloop.casting;

import at.petrak.hexcasting.api.casting.ActionRegistryEntry;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.common.lib.HexRegistries;
import at.petrak.hexcasting.api.casting.eval.vm.ContinuationFrame;
import com.samsthenerd.hexgloop.casting.mishapprotection.CatchMishapFrame;
import com.samsthenerd.hexgloop.HexGloop;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import java.util.List;
import java.util.function.Function;

import com.samsthenerd.hexgloop.casting.canvas.OpGetBlockColor;
import com.samsthenerd.hexgloop.casting.canvas.OpPutColor;
import com.samsthenerd.hexgloop.casting.dimensions.OpIsInDimension;
import com.samsthenerd.hexgloop.casting.gloopifact.OpReadGloopifact;
import com.samsthenerd.hexgloop.casting.gloopifact.OpSyncRavenmindGloopifact;
import com.samsthenerd.hexgloop.casting.gloopifact.OpWriteGloopifact;
import com.samsthenerd.hexgloop.casting.inventorty.OpGetInventoryLore;
import com.samsthenerd.hexgloop.casting.inventorty.OpGetTypeInSlot;
import com.samsthenerd.hexgloop.casting.inventorty.OpSlotCount;
import com.samsthenerd.hexgloop.casting.inventorty.OpStackTransfer;
import com.samsthenerd.hexgloop.casting.ioticblocks.OpReadBlock;
import com.samsthenerd.hexgloop.casting.ioticblocks.OpWriteBlock;
import com.samsthenerd.hexgloop.casting.mirror.OpBindMirror;
import com.samsthenerd.hexgloop.casting.mishapprotection.OpEvalCatchMishap;
import com.samsthenerd.hexgloop.casting.mishapprotection.OpHahaFunnyAssertQEDGetItLikeTheMathProofLol;
import com.samsthenerd.hexgloop.casting.mishapprotection.OpRevealLastMishap;
import com.samsthenerd.hexgloop.casting.orchard.OpReadOrchard;
import com.samsthenerd.hexgloop.casting.redstone.OpConjureRedstone;
import com.samsthenerd.hexgloop.casting.redstone.OpGetComparator;
import com.samsthenerd.hexgloop.casting.tags.OpCheckTag;
import com.samsthenerd.hexgloop.casting.tags.OpGetTags;
import com.samsthenerd.hexgloop.casting.trinketyfocii.OpTrinketyReadIota;
import com.samsthenerd.hexgloop.casting.trinketyfocii.OpTrinketyWriteIota;
import com.samsthenerd.hexgloop.casting.truenameclassaction.OpAgreeTruenameEULA;
import com.samsthenerd.hexgloop.casting.truenameclassaction.OpGetCoinBinder;
import com.samsthenerd.hexgloop.casting.truenameclassaction.OpRefreshTruename;
import com.samsthenerd.hexgloop.items.HexGloopItems;

import at.petrak.hexcasting.api.misc.MediaConstants;
import at.petrak.hexcasting.api.casting.math.HexDir;
import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.common.casting.actions.spells.OpMakePackagedSpell;
import dev.architectury.platform.Platform;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.item.Item;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class HexGloopRegisterPatterns {

    private static final DeferredRegister<ActionRegistryEntry> ACTIONS =
        DeferredRegister.create(HexRegistries.ACTION, HexGloop.MOD_ID);

    public static void registerPatterns(IEventBus modBus) {
        DeferredRegister<ContinuationFrame.Type<?>> frames =
                DeferredRegister.create(HexRegistries.CONTINUATION_TYPE, HexGloop.MOD_ID);
        frames.register("catch_mishap", () -> CatchMishapFrame.TYPE);
        frames.register(modBus);
        ACTIONS.register(modBus);
        registerItemDependentPatterns();
        registerTrinketyFociiPatterns();
        registerRedstonePatterns();
        registerItemTypePattern();
        maybeRegisterMoreIotas();
        // non item dependent stuff:
        // orchard patterns
        ACTIONS.register("read_orchard", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("dqqqqq", HexDir.SOUTH_EAST),
            new OpReadOrchard(false)));

        ACTIONS.register("read_orchard_list", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("dqqqqqdeeeqdqeee", HexDir.SOUTH_EAST),
            new OpReadOrchard(true)));

        // dimension checks
        ACTIONS.register("in_overworld", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("aqawqadaqdeeweweweew", HexDir.SOUTH_EAST),
            new OpIsInDimension(World.OVERWORLD)));
        ACTIONS.register("in_nether", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("eaqawqadaqdeewewewe", HexDir.EAST),
            new OpIsInDimension(World.NETHER)));

        ACTIONS.register("opnop_useless", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("ddeaqq", HexDir.NORTH_EAST),
            new OpNop()));

        ACTIONS.register("check_ambit", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("wawaw", HexDir.EAST),
            new OpCheckAmbit()));

        // catchy eval
        ACTIONS.register("catchy_eval", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("dweaqqw", HexDir.SOUTH_EAST),
            OpEvalCatchMishap.INSTANCE));
        ACTIONS.register("reveal_mishap", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("dweaqqqqa", HexDir.SOUTH_EAST),
            new OpRevealLastMishap(true)));

        ACTIONS.register("assert", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("qed", HexDir.NORTH_EAST),
            new OpHahaFunnyAssertQEDGetItLikeTheMathProofLol()));

        ACTIONS.register("gloopimind_upload", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("qewdweeddw", HexDir.NORTH_EAST),
            new OpSyncRavenmindGloopifact(true)));
        ACTIONS.register("gloopimind_download", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("qedadewdde", HexDir.NORTH_EAST),
            new OpSyncRavenmindGloopifact(false)));

        // bound mirror pedestal stuff:
        // normal bind: deeeedwwdwdw, north east
        ACTIONS.register("bind_mirror", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("deeeedwwdwdw", HexDir.NORTH_EAST),
            new OpBindMirror(false)));
        // temp bind  : aqqqqawwawaw, north west
        ACTIONS.register("temp_bind_mirror", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("aqqqqawwawaw", HexDir.NORTH_WEST),
            new OpBindMirror(true)));

        // hotbar patterns
        ACTIONS.register("set_hotbar_slot", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("dwewdwe", HexDir.WEST),
            new OpHotbar(false, false)));

        ACTIONS.register("get_hotbar_slot", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("qwawqwa", HexDir.EAST),
            new OpHotbar(false, true)));

        ACTIONS.register("swap_hotbar_slot", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("qwawqwadawqwa", HexDir.EAST),
            new OpHotbar(true, false)));

        // inventorty patterns
        ACTIONS.register("torty_transfer", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("wawqwaqewdwwdade", HexDir.SOUTH_WEST),
            new OpStackTransfer()));
        ACTIONS.register("torty_count", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("awewdqdwewaaw", HexDir.EAST),
            new OpSlotCount(true)));
        ACTIONS.register("torty_max_count", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("ewdqdwewaqae", HexDir.NORTH_WEST),
            new OpSlotCount(false)));

        ACTIONS.register("torty_inv_sizes", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("qaeaqeaq", HexDir.EAST),
            new OpGetInventoryLore(true)));

        // gloopifact patterns
        ACTIONS.register("gloopifact_read", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("aqqqqqeqadaqw", HexDir.NORTH_EAST),
            new OpReadGloopifact(false)));
        ACTIONS.register("gloopifact_write", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("deeeeeqqadaqw", HexDir.NORTH_EAST),
            new OpWriteGloopifact(false)));
        ACTIONS.register("gloopifact_check_read", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("wwqadaqwwaqqqqq", HexDir.NORTH_EAST),
            new OpReadGloopifact(true)));
        ACTIONS.register("gloopifact_check_write", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("wwqadaqwwdeeeee", HexDir.NORTH_EAST),
            new OpWriteGloopifact(true)));


        // qwawqwadawqwqwqwqwqw <- simpler sign write with hexagon
        ACTIONS.register("set_label", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("wwedwewdweqawqwqwqwqwqw", HexDir.SOUTH_WEST),
            new OpSetLabel()));

        // snack
        ACTIONS.register("conjure_tasty_treat", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("eeewdw", HexDir.SOUTH_WEST),
            new OpConjureTastyTreat()));

        // for coins really, i mean i guess could be expanded to other stuff later though ?
        ACTIONS.register("get_item_bound_caster", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("qaqqaqqqqq", HexDir.NORTH_EAST),
            new OpGetCoinBinder(false)));
        ACTIONS.register("compare_item_bound_caster", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("qaqqaqqqqqead", HexDir.NORTH_EAST),
            new OpGetCoinBinder(true)));
        ACTIONS.register("cooler_get_item_bound_caster", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("qaqqwawqwqwqwqwqw", HexDir.NORTH_EAST),
            new OpGetCoinBinder(false, true)));
        ACTIONS.register("cooler_compare_item_bound_caster", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("qaqqwawqwqwqwqwqwead", HexDir.NORTH_EAST),
            new OpGetCoinBinder(true, true)));

        ACTIONS.register("truename_agree_eula", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("awwqaq", HexDir.SOUTH_EAST),
            new OpAgreeTruenameEULA()));

        // op dispense
        ACTIONS.register("dispense", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("wqwaeqqqeddqeqd", HexDir.SOUTH_WEST),
            new OpDispense()));

        // op frog eat
        ACTIONS.register("frog_eat", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("wawadawaewqaw", HexDir.EAST),
            new OpFrogEat()));

        // iotic block read and writes
        ACTIONS.register("block_read", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("aqqqqqeawqwaw", HexDir.EAST),
            new OpReadBlock(false)));
        ACTIONS.register("block_write", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("deeeeeqdwewewewdw", HexDir.EAST),
            new OpWriteBlock(false)));
        ACTIONS.register("can_block_read", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("aqqqqqeawqwawe", HexDir.EAST),
            new OpReadBlock(true)));
        ACTIONS.register("can_block_write", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("deeeeeqdwewewewdwe", HexDir.EAST),
            new OpWriteBlock(true)));

        ACTIONS.register("stonecut", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("edwdqeeeeaaeaeaeaea", HexDir.EAST),
            new OpStoneCut()));

        ACTIONS.register("put_canvas_color", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("edeaeeeweee", HexDir.SOUTH_EAST),
            new OpPutColor()));
        ACTIONS.register("get_block_color", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("qqqqeqwawqwa", HexDir.NORTH_WEST),
            new OpGetBlockColor()));
    }

    private static void registerItemDependentPatterns() {
        registerCraft("craft/potion", "wawwedewwqqq", HexDir.EAST,
            HexGloopItems.CASTING_POTION_ITEM, MediaConstants.SHARD_UNIT);
        registerCraft("craft/gloopifact", "wwaadaqwaweqqwaweewawqwwwwadeeeeeqww", HexDir.EAST,
            HexGloopItems.GLOOPIFACT_ITEM, MediaConstants.CRYSTAL_UNIT * 16);
        registerCraft("craft/inventorty", "waqqqqqwqawqedeqwaq", HexDir.EAST,
            HexGloopItems.INVENTORTY_ITEM, MediaConstants.CRYSTAL_UNIT * 4);
        registerCraft("craft/hex_blade", "waqqqqqwwwaqwwwwaq", HexDir.EAST,
            HexGloopItems.HEX_BLADE_ITEM, MediaConstants.CRYSTAL_UNIT * 4);
        registerCraft("craft/hex_pickaxe", "wwaqqqqqeaqdewaqweaewqawedqqqeaeq", HexDir.EAST,
            HexGloopItems.HEX_PICKAXE_ITEM, MediaConstants.CRYSTAL_UNIT * 4);
        registerCraft("craft/casting_frog", "wwaqqqqqeaqdqaqedeqaqdqqeaqwdwqae", HexDir.EAST,
            HexGloopItems.CASTING_FROG_ITEM, MediaConstants.CRYSTAL_UNIT * 4);
    }

    private static void registerCraft(String id, String angles, HexDir start,
                                      RegistrySupplier<? extends Item> item, long cost) {
        ACTIONS.register(id, () -> new ActionRegistryEntry(HexPattern.fromAngles(angles, start),
            new OpMakePackagedSpell(stack -> stack.isOf(item.get()), () -> item.get().getName(), cost)));
    }

    private static void registerRedstonePatterns(){
        // redstone stuff
        ACTIONS.register("read_comparator", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("ddwwdwwdd", HexDir.SOUTH_EAST),
            new OpGetComparator(false)));
        ACTIONS.register("read_redstone", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("aawwawwaa", HexDir.SOUTH_WEST),
            new OpGetComparator(true)));

        ACTIONS.register("conjure_redstone", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("qqadd", HexDir.NORTH_EAST),
            new OpConjureRedstone()));
    }

    private static void registerTrinketyFociiPatterns(){
        // pendant read/write
        ACTIONS.register("read_pendant", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("waaqqqqqe", HexDir.SOUTH_EAST),
            new OpTrinketyReadIota((ctx) -> List.of("necklace"), false)));
        ACTIONS.register("write_pendant", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("wadeeeeeq", HexDir.SOUTH_EAST),
            new OpTrinketyWriteIota((ctx) -> List.of("necklace"), false)));
        // pendant checks
        ACTIONS.register("check_read_pendant", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("waaqqqqqee", HexDir.SOUTH_EAST),
            new OpTrinketyReadIota((ctx) -> List.of("necklace"), true)));
        ACTIONS.register("check_write_pendant", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("wadeeeeeqe", HexDir.SOUTH_EAST),
            new OpTrinketyWriteIota((ctx) -> List.of("necklace"), true)));

        // ring basics
        Function<CastingEnvironment, List<String>> standardRingFunc = (ctx) -> {
            if(ctx.getCastingHand() == Hand.MAIN_HAND) {
                return List.of("offhandring", "mainhandring");
            }
            return List.of("mainhandring", "offhandring");
        };
        ACTIONS.register("read_ring", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("aqqqqqeawqwqwqwqwqw", HexDir.EAST),
            new OpTrinketyReadIota(standardRingFunc, false)));
        ACTIONS.register("write_ring", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("deeeeeqdwewewewewew", HexDir.EAST),
            new OpTrinketyWriteIota(standardRingFunc, false)));

        // left hand ring
        ACTIONS.register("read_left_ring", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("aqqweeeeewqq", HexDir.EAST),
            new OpTrinketyReadIota((ctx) -> List.of("offhandring", "mainhandring"), false)));
        ACTIONS.register("write_left_ring", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("deewqqqqqwee", HexDir.EAST),
            new OpTrinketyWriteIota((ctx) -> List.of("offhandring", "mainhandring"), false)));

        // right hand ring
        ACTIONS.register("read_right_ring", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("aqqqqqweeeee", HexDir.EAST),
            new OpTrinketyReadIota((ctx) -> List.of("mainhandring", "offhandring"), false)));
        ACTIONS.register("write_right_ring", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("deeeeewqqqqq", HexDir.EAST),
            new OpTrinketyWriteIota((ctx) -> List.of("mainhandring", "offhandring"), false)));

        // ring checks
        ACTIONS.register("check_read_ring", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("aqqqqqeawqwqwqwqwqwe", HexDir.EAST),
            new OpTrinketyReadIota(standardRingFunc, true)));
        ACTIONS.register("check_write_ring", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("deeeeeqdwewewewewewq", HexDir.EAST),
            new OpTrinketyWriteIota(standardRingFunc, true)));

        ACTIONS.register("clear_truename", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("wwwdwwwdwqqaqwedeewawwwawww", HexDir.SOUTH_WEST),
            new OpRefreshTruename()));
    }

    private static void registerItemTypePattern(){
        if(!Platform.isModLoaded("moreiotas")) return;
        ACTIONS.register("torty_get_type", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("qwaeawqaqded", HexDir.NORTH_EAST),
            new OpGetTypeInSlot()));
    }

    private static void maybeRegisterMoreIotas(){
        if(!Platform.isModLoaded("moreiotas")) return;
        ACTIONS.register("stringify_mishap", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("dweaqqqqd", HexDir.SOUTH_EAST),
            new OpRevealLastMishap(false)));

        ACTIONS.register("torty_inv_names", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("waeaeaeawa", HexDir.EAST),
            new OpGetInventoryLore(false)));
        // tag stuff
        ACTIONS.register("get_tags", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("wwedwe", HexDir.NORTH_EAST),
            new OpGetTags()));
        ACTIONS.register("check_tag", () -> new ActionRegistryEntry(
            HexPattern.fromAngles("wwedwew", HexDir.NORTH_EAST),
            new OpCheckTag()));
    }

}
