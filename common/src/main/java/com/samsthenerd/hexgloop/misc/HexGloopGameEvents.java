package com.samsthenerd.hexgloop.misc;

import com.samsthenerd.hexgloop.HexGloop;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.world.event.Vibrations;
import net.minecraft.util.Identifier;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.world.event.GameEvent;

public class HexGloopGameEvents {
    public static final DeferredRegister<GameEvent> gameEvents = DeferredRegister.create(HexGloop.MOD_ID, RegistryKeys.GAME_EVENT);

    public static final RegistrySupplier<GameEvent> CASTING_EVENT = gameEvent("casting_event", 16, 2);

    public static void register(){
        gameEvents.register();
    }

    public static RegistrySupplier<GameEvent> gameEvent(String id, int range){
        return gameEvent(id, range, 1);
    }

    public static RegistrySupplier<GameEvent> gameEvent(String id, int range, int freq){
		RegistrySupplier<GameEvent> ourEvent = gameEvents.register(new Identifier(HexGloop.MOD_ID, id), 
				() -> new GameEvent(new Identifier(HexGloop.MOD_ID, id).toString(), range));
        // Minecraft 1.20.1 exposes this mutable fastutil map as a ToIntFunction.
        ourEvent.listen(event -> {
            if (Vibrations.FREQUENCIES instanceof Object2IntMap<?> frequencies) {
                @SuppressWarnings("unchecked")
                var map = (Object2IntMap<GameEvent>) frequencies;
                map.put(event, freq);
            } else {
                throw new IllegalStateException("Unsupported vibration frequency table");
            }
        });
        return ourEvent;
    }
}
