package com.wildlegacy.world;

import com.mojang.serialization.MapCodec;
import com.wildlegacy.WildLegacy;
import com.wildlegacy.world.biome.ScaleMobSpawnsBiomeModifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModBiomeModifiers {

    private static final DeferredRegister<MapCodec<? extends BiomeModifier>> SERIALIZERS =
            DeferredRegister.create(
                    NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS,
                    WildLegacy.MODID
            );

    public static final DeferredHolder<
            MapCodec<? extends BiomeModifier>,
            MapCodec<ScaleMobSpawnsBiomeModifier>
            > SCALE_MOB_SPAWNS = SERIALIZERS.register(
                    "scale_mob_spawns",
                    () -> ScaleMobSpawnsBiomeModifier.CODEC
            );

    private ModBiomeModifiers() {
    }

    public static void register(IEventBus modEventBus) {
        SERIALIZERS.register(modEventBus);
    }
}
