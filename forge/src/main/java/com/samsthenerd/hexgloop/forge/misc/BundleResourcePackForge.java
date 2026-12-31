package com.samsthenerd.hexgloop.forge.misc;

import java.nio.file.Path;

import com.samsthenerd.hexgloop.HexGloop;

import net.minecraft.resource.ResourcePackProfile;
import net.minecraft.resource.ResourcePackSource;
import net.minecraft.resource.ResourceType;
import net.minecraft.text.Text;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.resource.PathPackResources;

public class BundleResourcePackForge {
    // yoinked from https://github.com/TelepathicGrunt/Bumblezone/blob/3b3c1527bdc8681450f3687a0a0833faafa3047d/src/main/java/com/telepathicgrunt/the_bumblezone/Bumblezone.java#L201
    public static void setupBuiltInResourcePack(final AddPackFindersEvent event) {
        if (event.getPackType() != ResourceType.CLIENT_RESOURCES) return;
        Path root = ModList.get().getModFileById(HexGloop.MOD_ID).getFile()
                .findResource("resourcepacks/dyeablestaffs");
        event.addRepositorySource(consumer -> {
            ResourcePackProfile profile = ResourcePackProfile.create(
                    "builtin/" + HexGloop.MOD_ID, Text.of("Dyeable Staffs"), true,
                    name -> new PathPackResources(name, true, root), ResourceType.CLIENT_RESOURCES,
                    ResourcePackProfile.InsertionPosition.BOTTOM, ResourcePackSource.BUILTIN);
            if (profile != null) consumer.accept(profile);
        });
    }
}
