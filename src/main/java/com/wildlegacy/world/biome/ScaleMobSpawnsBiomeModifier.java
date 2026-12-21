package com.wildlegacy.world.biome;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.wildlegacy.world.ModBiomeModifiers;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.MobSpawnSettingsBuilder;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;

public record ScaleMobSpawnsBiomeModifier(
        HolderSet<Biome> biomes,
        HolderSet<EntityType<?>> entityTypes,
        double scale
) implements BiomeModifier {

    public static final MapCodec<ScaleMobSpawnsBiomeModifier> CODEC =
            RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Biome.LIST_CODEC.fieldOf("biomes")
                            .forGetter(ScaleMobSpawnsBiomeModifier::biomes),
                    RegistryCodecs.holderSet(Registries.ENTITY_TYPE).fieldOf("entity_types")
                            .forGetter(ScaleMobSpawnsBiomeModifier::entityTypes),
                    Codec.doubleRange(0.0, 1.0).fieldOf("scale")
                            .forGetter(ScaleMobSpawnsBiomeModifier::scale)
            ).apply(instance, ScaleMobSpawnsBiomeModifier::new));

    @Override
    public void modify(
            RegistryAccess registries,
            Holder<Biome> biome,
            Phase phase,
            ModifiableBiomeInfo.BiomeInfo.Builder builder
    ) {
        if (phase != Phase.MODIFY || !this.biomes.contains(biome)) {
            return;
        }

        MobSpawnSettingsBuilder spawnSettings = builder.getMobSpawnSettings();
        for (MobCategory category : List.copyOf(spawnSettings.getSpawnerTypes())) {
            WeightedList.Builder<MobSpawnSettings.SpawnerData> spawner =
                    spawnSettings.getSpawner(category);
            if (spawner == null) {
                continue;
            }

            List<Weighted<MobSpawnSettings.SpawnerData>> entries =
                    new ArrayList<>(spawner.getList());
            for (Weighted<MobSpawnSettings.SpawnerData> entry : entries) {
                Holder<EntityType<?>> entityType = BuiltInRegistries.ENTITY_TYPE
                        .wrapAsHolder(entry.value().type());
                if (!this.entityTypes.contains(entityType)) {
                    continue;
                }

                spawner.remove(entry);
                int scaledWeight = Math.max(1, (int)Math.round(entry.weight() * this.scale));
                spawner.add(entry.value(), scaledWeight);
            }
        }
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
        return ModBiomeModifiers.SCALE_MOB_SPAWNS.get();
    }
}
