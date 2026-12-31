package com.samsthenerd.hexgloop.mixins.morelayers;

import org.spongepowered.asm.mixin.Mixin;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.render.model.json.ItemModelGenerator;


@OnlyIn(value=Dist.CLIENT)
@Mixin(ItemModelGenerator.class)
public class MixinPlsMoreItemLayers {
    

    // // why is this method signature so long :(
    // @Redirect(method = "create(Ljava/util/function/Function;Lnet/minecraft/client/render/model/json/JsonUnbakedModel;)Lnet/minecraft/client/render/model/json/JsonUnbakedModel;", 
    //     at = @At(value = "FIELD", 
    //     target = "Lnet/minecraft/client/render/model/json/ItemModelGenerator;LAYERS:Ljava/util/List;", opcode = Opcodes.GETSTATIC))
    // public List<String> getLongerLayers(Function<SpriteIdentifier, Sprite> textureGetter, JsonUnbakedModel blockModel) {
    //     return MoreModelLayers.MORE_LAYERS;
    // }
}
