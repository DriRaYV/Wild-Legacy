package com.wildlegacy.entity.ai.goal;

import com.wildlegacy.entity.ElephantEntity;
import java.util.EnumSet;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.Goal;

public class ElephantCaptiveStayGoal extends Goal {

    private final ElephantEntity elephant;

    public ElephantCaptiveStayGoal(ElephantEntity elephant) {
        this.elephant = elephant;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        return this.elephant.isCircusCaptive()
                && this.elephant.isLeashed()
                && !(this.elephant.getLeashHolder() instanceof Player);
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public void start() {
        this.elephant.getNavigation().stop();
    }

    @Override
    public void tick() {
        this.elephant.getNavigation().stop();
    }
}
