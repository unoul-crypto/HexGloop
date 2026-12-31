package com.samsthenerd.hexgloop.casting.wehavelociathome;

import at.petrak.hexcasting.api.casting.circles.BlockEntityAbstractImpetus;
import at.petrak.hexcasting.api.casting.circles.CircleExecutionState;
import com.samsthenerd.hexgloop.casting.wehavelociathome.modules.ILocusModule;
import com.samsthenerd.hexgloop.casting.wehavelociathome.modules.ISpeedLocus;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.util.Pair;
import net.minecraft.util.math.BlockPos;

/** Per-impetus history. Keep one provider per position even if a loop revisits it. */
public final class LocusTracker {
    private final Set<BlockPos> visited = new LinkedHashSet<>();
    private final Map<BlockPos, ILociAtHome> loci = new LinkedHashMap<>();
    private final List<BlockPos> recent = new ArrayList<>();
    private final Map<Block, Integer> counts = new HashMap<>();

    public List<BlockPos> path() { return List.copyOf(visited); }
    public Set<BlockPos> visited() { return Set.copyOf(visited); }

    public <T extends ILocusModule> List<Pair<BlockPos, T>> modules(Class<T> type) {
        var result = new ArrayList<Pair<BlockPos, T>>();
        loci.forEach((pos, locus) -> {
            if (type.isInstance(locus)) result.add(new Pair<>(pos, type.cast(locus)));
        });
        return result;
    }

    public void enter(BlockEntityAbstractImpetus impetus, CircleExecutionState state) {
        var world = impetus.getWorld();
        if (visited.isEmpty()) {
            // Recover available inventories after chunk reload without repeating wave events.
            for (BlockPos pos : state.reachedPositions) {
                visited.add(pos);
                var locus = LociRegistration.getLocus(world.getBlockState(pos), pos, world);
                if (locus != null) loci.put(pos, locus);
            }
        }
        if (!recent.isEmpty()) {
            BlockPos last = recent.get(recent.size() - 1);
            var prior = loci.get(last);
            if (prior != null) prior.waveExit(last, world.getBlockState(last), world, impetus);
        }
        BlockPos pos = state.currentPos.toImmutable();
        visited.add(pos);
        recent.add(pos);
        if (recent.size() > 11) recent.remove(0);
        var block = world.getBlockState(pos);
        counts.merge(block.getBlock(), 1, Integer::sum);
        var locus = LociRegistration.getLocus(block, pos, world);
        if (locus != null) {
            loci.put(pos, locus);
            locus.waveEnter(pos, block, world, impetus);
        } else {
            loci.remove(pos);
        }
    }

    public int delay(BlockEntityAbstractImpetus impetus, int base) {
        double modifier = 1;
        var world = impetus.getWorld();
        for (int i = 0; i < recent.size(); i++) {
            BlockPos pos = recent.get(i);
            if (loci.get(pos) instanceof ISpeedLocus speed) {
                int count = counts.getOrDefault(world.getBlockState(pos).getBlock(), 1);
                modifier *= speed.modifyTickDelay(recent.size() - 1 - i, modifier, base,
                    count, path(), world, impetus);
                if (modifier < 0) return -1;
            }
        }
        return (int)Math.round(base * modifier);
    }

    public void finish(BlockEntityAbstractImpetus impetus) {
        var world = impetus.getWorld();
        if (world != null) {
            loci.forEach((pos, locus) -> {
                var state = world.getBlockState(pos);
                if (LociRegistration.getLocus(state, pos, world) != null) {
                    locus.circleStopped(pos, state, world, impetus);
                }
            });
        }
        visited.clear();
        loci.clear();
        recent.clear();
        counts.clear();
    }
}
