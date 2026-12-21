package com.wildlegacy.world.spawn;

import com.wildlegacy.entity.ElephantEntity;
import com.wildlegacy.entity.ModEntities;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

public final class WildlifeNaturalSpawner {

    private static final int ATTEMPT_INTERVAL_TICKS = 200;
    private static final int SUCCESS_COOLDOWN_TICKS = 1200;
    private static final int CANDIDATE_ATTEMPTS = 12;
    private static final int MIN_DISTANCE_FROM_PLAYER = 40;
    private static final int MAX_DISTANCE_FROM_PLAYER = 64;
    private static final int LOCAL_SEARCH_RADIUS = 256;
    private static final int LOCAL_ELEPHANT_LIMIT = 6;
    private static final int EXISTING_HERD_DISTANCE = 64;
    private static final Map<UUID, Long> NEXT_SPAWN_TIME_BY_PLAYER = new HashMap<>();

    private WildlifeNaturalSpawner() {
    }

    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)
                || level.getGameTime() % ATTEMPT_INTERVAL_TICKS != 0
                || !level.getGameRules().get(GameRules.SPAWN_MOBS)) {
            return;
        }

        RandomSource random = level.getRandom();
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator()
                    || level.getGameTime() < NEXT_SPAWN_TIME_BY_PLAYER.getOrDefault(
                            player.getUUID(),
                            0L
                    )) {
                continue;
            }

            AABB localArea = player.getBoundingBox().inflate(LOCAL_SEARCH_RADIUS);
            int nearbyElephants = level.getEntitiesOfClass(
                    ElephantEntity.class,
                    localArea,
                    ElephantEntity::isAlive
            ).size();
            if (nearbyElephants >= LOCAL_ELEPHANT_LIMIT) {
                continue;
            }

            if (trySpawnHerdNearPlayer(level, player, nearbyElephants, random)) {
                NEXT_SPAWN_TIME_BY_PLAYER.put(
                        player.getUUID(),
                        level.getGameTime() + SUCCESS_COOLDOWN_TICKS
                );
            }
        }
    }

    private static boolean trySpawnHerdNearPlayer(
            ServerLevel level,
            ServerPlayer player,
            int nearbyElephants,
            RandomSource random
    ) {
        for (int attempt = 0; attempt < CANDIDATE_ATTEMPTS; attempt++) {
            BlockPos center = findLoadedSavannaCandidate(level, player, random);
            if (center == null) {
                continue;
            }
            if (!level.getEntitiesOfClass(
                            ElephantEntity.class,
                            AABB.ofSize(Vec3.atCenterOf(center),
                                    EXISTING_HERD_DISTANCE * 2.0,
                                    16.0,
                                    EXISTING_HERD_DISTANCE * 2.0),
                            ElephantEntity::isAlive
                    ).isEmpty()) {
                continue;
            }

            int availableSlots = LOCAL_ELEPHANT_LIMIT - nearbyElephants;
            int herdSize = Math.min(2 + random.nextInt(3), availableSlots);
            if (herdSize >= 2 && spawnHerd(level, center, herdSize, random)) {
                return true;
            }
        }

        return false;
    }

    private static BlockPos findLoadedSavannaCandidate(
            ServerLevel level,
            ServerPlayer player,
            RandomSource random
    ) {
        double angle = random.nextDouble() * Math.PI * 2.0;
        int distance = MIN_DISTANCE_FROM_PLAYER
                + random.nextInt(MAX_DISTANCE_FROM_PLAYER - MIN_DISTANCE_FROM_PLAYER + 1);
        int x = (int) Math.floor(player.getX() + Math.cos(angle) * distance);
        int z = (int) Math.floor(player.getZ() + Math.sin(angle) * distance);
        BlockPos loadedCheck = new BlockPos(x, player.blockPosition().getY(), z);
        if (!level.isLoaded(loadedCheck)) {
            return null;
        }

        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        BlockPos surface = new BlockPos(x, y, z);
        return level.getBiome(surface).is(BiomeTags.IS_SAVANNA) ? surface : null;
    }

    private static boolean spawnHerd(
            ServerLevel level,
            BlockPos center,
            int herdSize,
            RandomSource random
    ) {
        List<BlockPos> validPositions = findValidHerdPositions(
                level,
                center,
                herdSize,
                random
        );
        if (validPositions.size() < 2) {
            return false;
        }

        SpawnGroupData groupData = null;
        int spawnedElephants = 0;
        for (BlockPos spawnPos : validPositions) {
            ElephantEntity elephant = ModEntities.ELEPHANT.get().create(
                    level,
                    EntitySpawnReason.NATURAL
            );
            if (elephant == null) {
                continue;
            }

            elephant.snapTo(
                    spawnPos.getX() + 0.5,
                    spawnPos.getY(),
                    spawnPos.getZ() + 0.5,
                    random.nextFloat() * 360.0F,
                    0.0F
            );
            groupData = elephant.finalizeSpawn(
                    level,
                    level.getCurrentDifficultyAt(spawnPos),
                    EntitySpawnReason.NATURAL,
                    groupData
            );
            level.addFreshEntityWithPassengers(elephant);
            spawnedElephants++;
        }

        return spawnedElephants >= 2;
    }

    private static List<BlockPos> findValidHerdPositions(
            ServerLevel level,
            BlockPos center,
            int herdSize,
            RandomSource random
    ) {
        List<BlockPos> positions = new ArrayList<>(herdSize);
        for (int member = 0; member < herdSize; member++) {
            for (int attempt = 0; attempt < 12; attempt++) {
                int x = center.getX() + random.nextInt(13) - 6;
                int z = center.getZ() + random.nextInt(13) - 6;
                BlockPos horizontalCandidate = new BlockPos(x, center.getY(), z);
                if (!level.isLoaded(horizontalCandidate)) {
                    continue;
                }

                int y = level.getHeight(
                        Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                        x,
                        z
                );
                BlockPos spawnPos = new BlockPos(x, y, z);
                boolean tooCloseToAnotherMember = positions.stream()
                        .anyMatch(other -> other.distSqr(spawnPos) < 9.0);
                if (!tooCloseToAnotherMember && isValidElephantSpawn(level, spawnPos, random)) {
                    positions.add(spawnPos);
                    break;
                }
            }
        }

        return positions;
    }

    private static boolean isValidElephantSpawn(
            ServerLevel level,
            BlockPos spawnPos,
            RandomSource random
    ) {
        return level.getBiome(spawnPos).is(BiomeTags.IS_SAVANNA)
                && SpawnPlacements.isSpawnPositionOk(
                        ModEntities.ELEPHANT.get(),
                        level,
                        spawnPos
                )
                && SpawnPlacements.checkSpawnRules(
                        ModEntities.ELEPHANT.get(),
                        level,
                        EntitySpawnReason.NATURAL,
                        spawnPos,
                        random
                )
                && level.noCollision(ModEntities.ELEPHANT.get().getSpawnAABB(
                        spawnPos.getX() + 0.5,
                        spawnPos.getY(),
                        spawnPos.getZ() + 0.5
                ));
    }
}
