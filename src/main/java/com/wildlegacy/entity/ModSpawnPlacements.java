package com.wildlegacy.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

public final class ModSpawnPlacements {

    private ModSpawnPlacements() {
    }

    public static void register(RegisterSpawnPlacementsEvent event) {
        event.register(
                ModEntities.ELEPHANT.get(),
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                ModSpawnPlacements::canElephantSpawn,
                RegisterSpawnPlacementsEvent.Operation.REPLACE
        );
    }

    private static boolean canElephantSpawn(
            EntityType<ElephantEntity> entityType,
            LevelAccessor level,
            EntitySpawnReason spawnReason,
            BlockPos pos,
            RandomSource random
    ) {
        boolean brightEnough = EntitySpawnReason.ignoresLightRequirements(spawnReason)
                || level.getRawBrightness(pos, 0) > 8;

        return level.getBlockState(pos.below()).is(BlockTags.ANIMALS_SPAWNABLE_ON)
                && brightEnough;
    }
}
