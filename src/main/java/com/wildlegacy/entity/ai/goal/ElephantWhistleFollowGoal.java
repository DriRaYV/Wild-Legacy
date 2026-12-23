package com.wildlegacy.entity.ai.goal;

import com.wildlegacy.entity.ElephantEntity;
import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import org.jspecify.annotations.Nullable;

public class ElephantWhistleFollowGoal extends Goal {

    private final ElephantEntity elephant;
    private final double speedModifier;
    private final double startDistanceSqr;
    private final double stopDistanceSqr;
    private @Nullable LivingEntity owner;
    private int pathRecalculationDelay;

    public ElephantWhistleFollowGoal(
            ElephantEntity elephant,
            double speedModifier,
            double startDistance,
            double stopDistance
    ) {
        this.elephant = elephant;
        this.speedModifier = speedModifier;
        this.startDistanceSqr = startDistance * startDistance;
        this.stopDistanceSqr = stopDistance * stopDistance;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity currentOwner = this.elephant.getOwner();
        if (!this.elephant.isFollowingWhistle()
                || currentOwner == null
                || this.elephant.distanceToSqr(currentOwner) < this.startDistanceSqr) {
            return false;
        }

        this.owner = currentOwner;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return this.elephant.isFollowingWhistle()
                && this.owner != null
                && this.owner.isAlive()
                && this.elephant.distanceToSqr(this.owner) > this.stopDistanceSqr;
    }

    @Override
    public void start() {
        this.pathRecalculationDelay = 0;
    }

    @Override
    public void stop() {
        this.owner = null;
        this.elephant.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (this.owner == null) {
            return;
        }

        this.elephant.getLookControl().setLookAt(
                this.owner,
                10.0F,
                this.elephant.getMaxHeadXRot()
        );

        if (--this.pathRecalculationDelay <= 0) {
            this.pathRecalculationDelay = this.adjustedTickDelay(10);
            this.elephant.getNavigation().moveTo(this.owner, this.speedModifier);
        }
    }
}
