package com.samsthenerd.hexgloop.mixins.booktweaks;

import com.llamalad7.mixinextras.sugar.Local;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.texture.atlas.AtlasLoader;
import net.minecraft.client.texture.atlas.AtlasSource;
import net.minecraft.client.texture.atlas.SingleAtlasSource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(AtlasLoader.class)
public abstract class MixinLecternAtlas {
    // The vanilla chest atlas already includes every namespace's entity/chest directory.
    // Lectern textures may also come from other mods and resource packs.
    @ModifyArg(method = "of", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/texture/atlas/AtlasLoader;<init>(Ljava/util/List;)V"), index = 0)
    private static List<AtlasSource> hexgloop$lecterns(List<AtlasSource> original,
            @Local(argsOnly = true) ResourceManager resources, @Local(argsOnly = true) Identifier atlas) {
        if (!atlas.equals(new Identifier("minecraft", "blocks"))) return original;
        var sources = new ArrayList<>(original);
        var textures = resources.findResources("textures/entity", id ->
            id.getPath().startsWith("textures/entity/lectern_") && id.getPath().endsWith(".png"));
        for (var texture : textures.keySet()) {
            String path = texture.getPath();
            var sprite = new Identifier(texture.getNamespace(), path.substring(9, path.length() - 4));
            sources.add(new SingleAtlasSource(sprite, Optional.empty()));
        }
        return sources;
    }
}
