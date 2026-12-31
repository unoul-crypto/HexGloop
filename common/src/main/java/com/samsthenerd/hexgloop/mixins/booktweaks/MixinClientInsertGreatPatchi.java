package com.samsthenerd.hexgloop.mixins.booktweaks;

import at.petrak.hexcasting.api.casting.iota.PatternIota;
import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.interop.patchouli.AbstractPatternComponent;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.samsthenerd.hexgloop.misc.clientgreatbook.GreatBook;
import com.samsthenerd.hexgloop.misc.clientgreatbook.PatternCompGetter;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import vazkii.patchouli.api.ICustomComponent;
import vazkii.patchouli.api.IComponentRenderContext;

@Mixin(value = AbstractPatternComponent.class, remap = false)
public abstract class MixinClientInsertGreatPatchi implements PatternCompGetter, ICustomComponent {
    @Shadow private transient List<HexPattern> patterns;
    @Shadow public abstract boolean showStrokeOrder();

    @Unique
    private HexPattern hexgloop$knownPattern() {
        if ((Object) this instanceof MixinClientAccessLookupPatternComp lookup && !lookup.getStrokeOrder()) {
            return GreatBook.INSTANCE.getPattern(lookup.getOpName());
        }
        return null;
    }

    @ModifyExpressionValue(method = "render", at = @At(value = "FIELD",
            target = "Lat/petrak/hexcasting/interop/patchouli/AbstractPatternComponent;patterns:Ljava/util/List;"))
    private List<HexPattern> hexgloop$renderKnownPattern(List<HexPattern> original) {
        HexPattern known = hexgloop$knownPattern();
        return known == null ? original : List.of(known);
    }

    @ModifyExpressionValue(method = "render", at = @At(value = "INVOKE",
            target = "Lat/petrak/hexcasting/interop/patchouli/AbstractPatternComponent;showStrokeOrder()Z"))
    private boolean hexgloop$showKnownOrder(boolean original) {
        return original || hexgloop$knownPattern() != null;
    }

    public List<HexPattern> getCopyablePatterns() {
        HexPattern known = hexgloop$knownPattern();
        if (known != null) return List.of(known);
        return showStrokeOrder() ? patterns : List.of();
    }

    @Override
    public boolean mouseClicked(IComponentRenderContext context, double mouseX, double mouseY, int button) {
        String text = getCopyablePatterns().stream().map(p -> new PatternIota(p).display().getString())
                .collect(Collectors.joining(" "));
        if (!text.isEmpty()) MinecraftClient.getInstance().keyboard.setClipboard(text);
        return ICustomComponent.super.mouseClicked(context, mouseX, mouseY, button);
    }
}
