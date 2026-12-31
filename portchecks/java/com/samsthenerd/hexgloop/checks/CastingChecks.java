package com.samsthenerd.hexgloop.checks;

import at.petrak.hexcasting.api.casting.PatternShapeMatch;
import at.petrak.hexcasting.api.casting.circles.BlockEntityAbstractImpetus;
import com.samsthenerd.hexgloop.blocks.HexGloopBlocks;
import com.samsthenerd.hexgloop.casting.wehavelociathome.ILociHandler;
import com.samsthenerd.hexgloop.compat.moreIotas.MoreIotasMaybeIotas;
import com.samsthenerd.hexgloop.items.ItemMultiFocus;
import net.minecraft.entity.ItemEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.Direction;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.eval.env.PackagedItemCastEnv;
import at.petrak.hexcasting.api.casting.eval.env.StaffCastEnv;
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM;
import at.petrak.hexcasting.api.casting.iota.*;
import at.petrak.hexcasting.api.mod.HexTags;
import at.petrak.hexcasting.api.utils.HexUtils;
import at.petrak.hexcasting.common.casting.PatternRegistryManifest;
import at.petrak.hexcasting.common.lib.HexBlocks;
import at.petrak.hexcasting.xplat.IXplatAbstractions;
import com.mojang.authlib.GameProfile;
import com.samsthenerd.hexgloop.casting.GloopAction;
import com.samsthenerd.hexgloop.casting.mishapprotection.IMishapStorage;
import com.samsthenerd.hexgloop.items.HexGloopItems;
import java.util.*;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Only compiled with -PportChecks. Run on a disposable, loopback-only server. */
@Mod.EventBusSubscriber(modid = "hexgloop")
public final class CastingChecks {
    private final ServerWorld world;
    private final ServerPlayerEntity player;
    private final Map<String, PatternIota> patterns = new TreeMap<>();
    private int passed, failed;

    private CastingChecks(ServerWorld world) {
        this.world = world;
        player = FakePlayerFactory.get(world, new GameProfile(
                UUID.fromString("24aa70d2-8a24-4e31-b46a-6c77e9ec9237"), "GloopChecks"));
    }

    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST)
    public static void onStart(ServerStartedEvent event) {
        if (!Boolean.getBoolean("hexgloop.portcheck")) return;
        var server = event.getServer();
        if (!"127.0.0.1".equals(server.getServerIp())) throw new IllegalStateException("Local tests only");
        new CastingChecks(server.getOverworld()).run();
    }

    private void check(String name, Runnable test) {
        try {
            test.run();
            System.out.println("PORTCHECK PASS " + name);
            passed++;
        } catch (Throwable ex) {
            System.out.println("PORTCHECK FAIL " + name + " " + ex);
            ex.printStackTrace();
            failed++;
        }
    }

    private static void expect(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    private StaffCastEnv staff() {
        return new StaffCastEnv(player, Hand.MAIN_HAND);
    }

    private List<Iota> cast(CastingEnvironment env, String action, Iota... stack) {
        var vm = CastingVM.empty(env);
        vm.setImage(GloopAction.replaceStack(vm.getImage(), new ArrayList<>(Arrays.asList(stack))));
        var view = vm.queueExecuteAndWrapIota(patterns.get(action), world);
        expect(view.getResolutionType().getSuccess(), action + " failed: " +
                ((IMishapStorage) env).getLastMishap());
        return vm.getImage().getStack();
    }

    private static Iota only(List<Iota> stack) {
        expect(stack.size() == 1, "expected one result, got " + stack);
        return stack.get(0);
    }

    private static void bool(List<Iota> stack, boolean expected) {
        expect(only(stack) instanceof BooleanIota b && b.getBool() == expected, "expected " + expected);
    }

    private static void number(List<Iota> stack, double expected) {
        expect(only(stack) instanceof DoubleIota n && n.getDouble() == expected, "expected " + expected);
    }

    private void registry() {
        var registry = IXplatAbstractions.INSTANCE.getActionRegistry();
        var env = staff();
        var bad = new ArrayList<String>();
        for (var key : registry.getKeys()) {
            Identifier id = key.getValue();
            if (!id.getNamespace().equals("hexgloop")) continue;
            var entry = Objects.requireNonNull(registry.get(key));
            var pattern = HexUtils.isOfTag(registry, key, HexTags.Actions.PER_WORLD_PATTERN)
                    ? PatternRegistryManifest.getCanonicalStrokesPerWorld(key, world) : entry.prototype();
            var matched = PatternRegistryManifest.matchPattern(pattern, env);
            if (!(matched instanceof PatternShapeMatch.Normal normal && normal.key.equals(key))
                    && !(matched instanceof PatternShapeMatch.PerWorld great && great.key.equals(key))) {
                bad.add(id.getPath());
            }
            patterns.put(id.getPath(), new PatternIota(pattern));
        }
        expect(patterns.size() == 67 && bad.isEmpty(), "registered=" + patterns.size() + " mismatches=" + bad);
    }

    private void circle(BlockPos origin) {
        var wave = origin.east();
        var speed = wave.south();
        var back = origin.south();
        var path = List.of(origin, wave, speed, back);
        var original = path.stream().map(world::getBlockState).toList();
        try {
            world.setBlockState(origin, HexBlocks.IMPETUS_RIGHTCLICK.getDefaultState()
                    .with(Properties.FACING, Direction.EAST));
            var locus = HexGloopBlocks.REDSTONE_WAVE_LOCUS_BLOCK.get();
            world.setBlockState(wave, locus.getDefaultState());
            world.setBlockState(speed, HexGloopBlocks.ACCELERATOR_BLOCK.get().getDefaultState()
                    .with(Properties.FACING, Direction.UP));
            world.setBlockState(back, locus.getDefaultState());
            var impetus = (BlockEntityAbstractImpetus) world.getBlockEntity(origin);
            impetus.setMedia(1_000_000L);
            long start = impetus.getMedia();
            impetus.startExecution(player);
            var execution = Objects.requireNonNull(impetus.getExecutionState(), "open circuit");
            impetus.tickExecution();
            expect(world.getBlockState(wave).get(Properties.POWERED), "first wave inactive");
            expect(ILociHandler.get(impetus).getKnownBlocks().contains(wave), "wave not tracked");
            for (int i = 0; i < 10 && impetus.getExecutionState() != null; i++) impetus.tickExecution();
            expect(impetus.getExecutionState() == null, "did not finish");
            expect(execution.reachedPositions.containsAll(List.of(wave, speed, back)), "incomplete path");
            expect(impetus.getMedia() < start, "no acceleration charge");
            expect(!world.getBlockState(wave).get(Properties.POWERED) &&
                    !world.getBlockState(back).get(Properties.POWERED), "wave still active");
            expect(ILociHandler.get(impetus).getKnownBlocks().isEmpty(), "stale locus data");
        } finally {
            for (int i = 0; i < path.size(); i++) world.setBlockState(path.get(i), original.get(i));
        }
    }

    private void run() {
        var pos = new BlockPos(32, 90, 32);
        var point = new Vec3Iota(Vec3d.ofCenter(pos));
        player.refreshPositionAndAngles(32, 90, 34, 0, 0);
        player.changeGameMode(GameMode.CREATIVE);
        player.getInventory().clear();
        check("registry", this::registry);
        check("dimension", () -> {
            bool(cast(staff(), "in_overworld", new EntityIota(player)), true);
            bool(cast(staff(), "in_nether", new EntityIota(player)), false);
        });
        check("ambit", () -> {
            bool(cast(staff(), "check_ambit", point), true);
            bool(cast(staff(), "check_ambit", new EntityIota(player)), true);
        });
        check("nop", () -> number(cast(staff(), "opnop_useless", new DoubleIota(19)), 19));
        check("orchard", () -> {
            expect(only(cast(staff(), "read_orchard")) instanceof DoubleIota, "orchard value");
            expect(only(cast(staff(), "read_orchard_list")) instanceof ListIota, "orchard list");
        });
        check("catch-return", () -> bool(cast(staff(), "catchy_eval",
                new ListIota(List.of(patterns.get("opnop_useless")))), false));
        check("catch-error", () -> {
            var env = staff();
            var mismatch = new ListIota(List.of(patterns.get("assert")));
            var stack = cast(env, "catchy_eval", new BooleanIota(false), mismatch);
            expect(stack.get(stack.size() - 1) instanceof BooleanIota result && result.getBool(), "caught");
            expect(((IMishapStorage) env).getLastMishap() != null, "stored message");
            expect(!only(cast(env, "stringify_mishap")).display().getString().isBlank(), "message");
        });
        check("assert", () -> expect(cast(staff(), "assert", new BooleanIota(true)).isEmpty(), "stack"));
        check("hotbar", () -> {
            cast(staff(), "set_hotbar_slot", new DoubleIota(4));
            number(cast(staff(), "get_hotbar_slot"), 4);
            player.setStackInHand(Hand.MAIN_HAND, new ItemStack(Items.STICK));
            player.setStackInHand(Hand.OFF_HAND, new ItemStack(Items.DIAMOND));
            cast(staff(), "swap_hotbar_slot");
            expect(player.getMainHandStack().isOf(Items.DIAMOND) &&
                    player.getOffHandStack().isOf(Items.STICK), "swap");
        });
        check("gloopifact", () -> {
            var stack = new ItemStack(HexGloopItems.GLOOPIFACT_ITEM.get());
            HexGloopItems.GLOOPIFACT_ITEM.get().writeHex(stack, List.of(patterns.get("opnop_useless")), null, 100000L);
            player.setStackInHand(Hand.MAIN_HAND, stack);
            var env = new PackagedItemCastEnv(player, Hand.MAIN_HAND);
            var value = new DoubleIota(37);
            bool(cast(env, "gloopifact_check_write", value), true);
            cast(env, "gloopifact_write", value);
            bool(cast(env, "gloopifact_check_read"), true);
            number(cast(env, "gloopifact_read"), 37);
        });
        player.getInventory().clear();
        check("curios", () -> {
            for (String slot : List.of("ring", "pendant")) {
                bool(cast(staff(), "check_read_" + slot), false);
                var stack = cast(staff(), "check_write_" + slot, new DoubleIota(2));
                expect(stack.size() == 2 && stack.get(1) instanceof BooleanIota b && !b.getBool(), slot);
            }
        });
        check("mirror", () -> {
            var drop = new ItemEntity(world, 32, 90, 32, new ItemStack(Items.DIAMOND));
            expect(world.spawnEntity(drop), "item not spawned");
            try {
                var mirror = HexGloopItems.HAND_MIRROR_ITEM.get();
                var stack = new ItemStack(mirror);
                mirror.writeDatum(stack, new EntityIota(drop));
                player.setStackInHand(Hand.OFF_HAND, stack);
                var env = staff();
                var primary = env.getHeldItemToOperateOn(item -> item.isOf(Items.DIAMOND));
                expect(primary != null && primary.hand() == Hand.OFF_HAND, "mirror lookup");
                expect(env.replaceItem(item -> item.isOf(Items.DIAMOND), new ItemStack(Items.STICK),
                        primary.hand()), "mirror write");
                expect(drop.getStack().isOf(Items.STICK) && player.getOffHandStack().isOf(mirror), "wrong destination");
            } finally {
                drop.discard();
                player.getInventory().clear();
            }
        });
        check("multi-focus", () -> {
            var focus = HexGloopItems.MULTI_FOCUS_ITEM.get();
            var stack = new ItemStack(focus);
            focus.writeDatum(stack, new DoubleIota(17));
            ItemMultiFocus.setPageIdx(stack, 2);
            focus.writeDatum(stack, new DoubleIota(23));
            var restored = ItemStack.fromNbt(stack.writeNbt(new NbtCompound()));
            number(List.of(focus.readIota(restored, world)), 23);
            ItemMultiFocus.setPageIdx(restored, 1);
            number(List.of(focus.readIota(restored, world)), 17);
        });
        check("circle", () -> circle(pos.add(2, 0, 0)));
        var old = world.getBlockState(pos);
        try {
            check("slate", () -> {
                world.setBlockState(pos, HexBlocks.SLATE.getDefaultState());
                var pattern = patterns.get("check_ambit");
                bool(cast(staff(), "can_block_write", point, pattern), true);
                bool(cast(staff(), "can_block_write", point, new DoubleIota(1)), false);
                cast(staff(), "block_write", point, pattern);
                bool(cast(staff(), "can_block_read", point), true);
                expect(only(cast(staff(), "block_read", point)) instanceof PatternIota read &&
                        read.getPattern().sigsEqual(pattern.getPattern()), "round trip");
                cast(staff(), "block_write", point, new NullIota());
            });
            check("moreiotas-tags", () -> {
                world.setBlockState(pos, Blocks.STONE.getDefaultState());
                expect(only(cast(staff(), "get_tags", point)) instanceof ListIota, "no tags");
                bool(cast(staff(), "check_tag", point, MoreIotasMaybeIotas.makeStringIota("modid:minecraft")), true);
                bool(cast(staff(), "check_tag", point, MoreIotasMaybeIotas.makeStringIota("modid:hexgloop")), false);
            });
            check("redstone", () -> {
                world.setBlockState(pos, Blocks.STONE.getDefaultState());
                number(cast(staff(), "read_redstone", point), 0);
                number(cast(staff(), "read_comparator", point), 0);
                expect(only(cast(staff(), "get_block_color", point)) instanceof Vec3Iota, "block color");
                world.setBlockState(pos, Blocks.AIR.getDefaultState());
                cast(staff(), "conjure_redstone", point, new DoubleIota(9));
                expect(!world.isAir(pos), "redstone not placed");
            });
        } finally {
            world.setBlockState(pos, old);
        }
        System.out.println("PORTCHECK SUMMARY passed=" + passed + " failed=" + failed);
    }
}
