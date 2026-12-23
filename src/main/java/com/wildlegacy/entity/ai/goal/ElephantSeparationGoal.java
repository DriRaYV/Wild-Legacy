package com.wildlegacy.entity.ai.goal;

import com.wildlegacy.entity.ElephantEntity;
import java.util.Comparator;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class ElephantSeparationGoal extends Goal {

    private final ElephantEntity elephant;
    private final double minimumDistance;
    private final double minimumDistanceSqr;
    private final double speedModifier;
    private @Nullable ElephantEntity nearestElephant;
    private @Nullable Vec3 destination;

    public ElephantSeparationGoal(
            ElephantEntity elephant,
            double minimumDistance,
            double speedModifier
    ) {
        this.elephant = elephant;
        this.minimumDistance = minimumDistance;
        this.minimumDistanceSqr = minimumDistance * minimumDistance;
        this.speedModifier = speedModifier;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.elephant.isInLove()) {
            return false;
        }

        this.nearestElephant = this.elephant.level().getEntitiesOfClass(
                        ElephantEntity.class,
                        this.elephant.getBoundingBox().inflate(this.minimumDistance),
                        other -> other != this.elephant && other.isAlive()
                ).stream()
                .min(Comparator.comparingDouble(this.elephant::distanceToSqr))
                .orElse(null);

        if (this.nearestElephant == null
                || this.elephant.distanceToSqr(this.nearestElephant) >= this.minimumDistanceSqr) {
            return false;
        }

        this.destination = DefaultRandomPos.getPosAway(
                this.elephant,
                8,
                4,
                this.nearestElephant.position()
        );
        return this.destination != null;
    }

    @Override
    public boolean canContinueToUse() {
        return !this.elephant.isInLove()
                && this.nearestElephant != null
                && this.nearestElephant.isAlive()
                && !this.elephant.getNavigation().isDone()
                && this.elephant.distanceToSqr(this.nearestElephant)
                < (this.minimumDistance + 0.75) * (this.minimumDistance + 0.75);
    }

    @Override
    public void start() {
        if (this.destination != null) {
            this.elephant.getNavigation().moveTo(
                    this.destination.x,
                    this.destination.y,
                    this.destination.z,
                    this.speedModifier
            );
        }
    }

    @Override
    public void stop() {
        this.nearestElephant = null;
        this.destination = null;
        this.elephant.getNavigation().stop();
    }
}
