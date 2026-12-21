package com.wildlegacy.entity.ai.goal;

import com.wildlegacy.entity.ElephantEntity;
import java.util.Comparator;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class ElephantSeparationGoal extends Goal {

    private final ElephantEntity elephant;
    private final double minimumDistance;
    private final double minimumDistanceSqr;
    private final double speedModifier;
    private @Nullable ElephantEntity nearestElephant;
    private int pathUpdateDelay;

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

        return this.nearestElephant != null
                && this.elephant.distanceToSqr(this.nearestElephant) < this.minimumDistanceSqr;
    }

    @Override
    public boolean canContinueToUse() {
        return !this.elephant.isInLove()
                && this.nearestElephant != null
                && this.nearestElephant.isAlive()
                && this.elephant.distanceToSqr(this.nearestElephant) < this.minimumDistanceSqr;
    }

    @Override
    public void start() {
        this.pathUpdateDelay = 0;
    }

    @Override
    public void tick() {
        if (this.nearestElephant == null) {
            return;
        }

        if (--this.pathUpdateDelay > 0) {
            return;
        }
        this.pathUpdateDelay = this.adjustedTickDelay(10);

        Vec3 away = this.elephant.position().subtract(this.nearestElephant.position());
        if (away.horizontalDistanceSqr() < 0.01) {
            away = new Vec3(
                    this.elephant.getRandom().nextDouble() - 0.5,
                    0.0,
                    this.elephant.getRandom().nextDouble() - 0.5
            );
        }

        Vec3 destination = this.elephant.position()
                .add(away.normalize().scale(this.minimumDistance));
        this.elephant.getNavigation().moveTo(
                destination.x,
                this.elephant.getY(),
                destination.z,
                this.speedModifier
        );
    }

    @Override
    public void stop() {
        this.nearestElephant = null;
        this.elephant.getNavigation().stop();
    }
}
