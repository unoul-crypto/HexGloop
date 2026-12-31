package com.samsthenerd.hexgloop.utils.patternmatching;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.api.casting.ActionRegistryEntry;
import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.api.mod.HexTags;
import at.petrak.hexcasting.api.utils.HexUtils;
import at.petrak.hexcasting.common.casting.PatternRegistryManifest;
import at.petrak.hexcasting.interop.inline.InlinePatternData;
import at.petrak.hexcasting.xplat.IXplatAbstractions;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class PatternMatching {
    private PatternMatching() {}

    public record WorldPattern(RegistryKey<ActionRegistryEntry> key, HexPattern pattern) {}

    /** Always read the world's saved stroke order, including for loot in other dimensions. */
    public static List<WorldPattern> worldPatterns(ServerWorld world) {
        var overworld = world.getServer().getOverworld();
        var actions = IXplatAbstractions.INSTANCE.getActionRegistry();
        var patterns = new ArrayList<WorldPattern>();
        for (var key : actions.getKeys()) {
            if (!HexUtils.isOfTag(actions, key, HexTags.Actions.PER_WORLD_PATTERN)) continue;
            var pattern = PatternRegistryManifest.getCanonicalStrokesPerWorld(key, overworld);
            if (pattern != null) patterns.add(new WorldPattern(key, pattern));
        }
        patterns.sort(Comparator.comparing(p -> p.key().getValue()));
        return patterns;
    }

    public static boolean match(HexPattern first, HexPattern second) {
        return HexLine.parse(first.anglesSignature())
            .equalModStrokes(HexLine.parse(second.anglesSignature())).isPresent();
    }

    @Nullable
    private static RegistryKey<ActionRegistryEntry> find(HexPattern pattern, boolean perWorld) {
        // Client tooltips have no casting environment. Never open a server save to label a pattern.
        var actions = IXplatAbstractions.INSTANCE.getActionRegistry();
        for (var key : actions.getKeys()) {
            var entry = actions.get(key);
            if (entry == null || (!perWorld && !entry.prototype().sigsEqual(pattern))) continue;
            if (HexUtils.isOfTag(actions, key, HexTags.Actions.PER_WORLD_PATTERN) != perWorld) continue;
            if (!perWorld || match(pattern, entry.prototype())) return key;
        }
        return null;
    }

    @Nullable
    public static Identifier matchGreatSpell(HexPattern pattern) {
        var key = find(pattern, true);
        return key == null ? null : key.getValue();
    }

    @Nullable
    public static Identifier getIdentifier(HexPattern pattern) {
        var key = find(pattern, false);
        return key == null ? matchGreatSpell(pattern) : key.getValue();
    }

    public static Text getName(HexPattern pattern) {
        var key = find(pattern, false);
        if (key != null) return HexAPI.instance().getActionI18n(key, false);
        key = find(pattern, true);
        return key == null ? InlinePatternData.getPatternName(pattern) : HexAPI.instance().getActionI18n(key, true);
    }
}
