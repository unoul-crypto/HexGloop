// Adapted from SamsTheNerd/wnboi cc8269e (LGPL-3.0-only) for Forge 1.20.1.
package com.samsthenerd.hexgloop.wheel.interfaces;

import com.samsthenerd.hexgloop.wheel.screen.AbstractContextWheelScreen;
import com.samsthenerd.hexgloop.keybinds.HexGloopKeybinds;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;

//
public interface KeyboundItem{
    // override this if you want to use a different keybinding
    // see HexGloopKeybinds.IOTA_WHEEL_KEYBIND for an example of how to make a new one
    @OnlyIn(Dist.CLIENT)
    public default KeyBinding getKeyBinding(){
        return HexGloopKeybinds.IOTA_WHEEL_KEYBIND;
    }

    // needs to return the relevant instance of the screen. so make a new one or grab the current one if it's already open
    // can check with (MinecraftClient.getInstance().currentScreen instanceof YourContextWheelScreen)
    @OnlyIn(Dist.CLIENT)
    public AbstractContextWheelScreen getScreen();

    // checks if the screen is open. the default impl may not work depending on how you implement getScreen()
    @OnlyIn(Dist.CLIENT)
    public default boolean screenIsOpen(){
        return MinecraftClient.getInstance().currentScreen == getScreen();
    }

    @OnlyIn(Dist.CLIENT)
    public default void openScreen(){
        MinecraftClient.getInstance().setScreen(getScreen());
    }
}
