package com.wildlegacy.entity.ai.goal;

import com.wildlegacy.entity.ElephantEntity;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.world.entity.ai.goal.Goal;
import org.jspecify.annotations.Nullable;

public class ElephantHerdGoal extends Goal {

    private final ElephantEntity elephant;
    private final double speedModifier;
    private final double startDistanceSqr;
    private final double stopDistanceSqr;
    private final double searchDistance;
    private @Nullable ElephantEntity leader;
    private int pathUpdateDelay;

    public ElephantHerdGoal(
            ElephantEntity elephant,
            double speedModifier,
            double startDistance,
            double stopDistance,
            double searchDistance
    ) {
        this.elephant = elephant;
        this.speedModifier = speedModifier;
        this.startDistanceSqr = startDistance * startDistance;
        this.stopDistanceSqr = stopDistance * stopDistance;
        this.searchDistance = searchDistance;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.elephant.isInLove()) {
            return false;
        }

        this.leader = this.findLeader();
        return this.leader != null
                && this.elephant.distanceToSqr(this.leader) > this.startDistanceSqr;
    }

    @Override
    public boolean canContinueToUse() {
        return !this.elephant.isInLove()
                && this.leader != null
                && this.leader.isAlive()
                && this.elephant.distanceToSqr(this.leader) > this.stopDistanceSqr
                && this.elephant.distanceToSqr(this.leader) <= this.searchDistance * this.searchDistance;
    }

    @Override
    public void start() {
        this.pathUpdateDelay = 0;
    }

    @Override
    public void stop() {
        this.leader = null;
        this.elephant.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (this.leader == null) {
            return;
        }

        if (--this.pathUpdateDelay <= 0) {
            this.pathUpdateDelay = this.adjustedTickDelay(10);
            this.elephant.getNavigation().moveTo(this.leader, this.speedModifier);
        }
    }

    private @Nullable ElephantEntity findLeader() {
        List<ElephantEntity> nearbyElephants = this.elephant.level().getEntitiesOfClass(
                ElephantEntity.class,
                this.elephant.getBoundingBox().inflate(this.searchDistance),
                other -> other != this.elephant && other.isAlive()
        );

        ElephantEntity oldestNearbyElephant = null;
        for (ElephantEntity other : nearbyElephants) {
            if (other.getId() < this.elephant.getId()
                    && (oldestNearbyElephant == null || other.getId() < oldestNearbyElephant.getId())) {
                oldestNearbyElephant = other;
            }
        }

        return oldestNearbyElephant;
    }
}
