package com.wildlegacy.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import com.wildlegacy.entity.ElephantEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.LeadItem;
import org.jspecify.annotations.NonNull;

public class StrongLeadItem extends LeadItem {

    public StrongLeadItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NonNull InteractionResult interactLivingEntity(
            @NonNull ItemStack stack,
            @NonNull Player player,
            @NonNull LivingEntity target,
            @NonNull InteractionHand hand
    ) {
        if (!(target instanceof Leashable leashable)
                || !leashable.canHaveALeashAttachedTo(player)) {
            return InteractionResult.PASS;
        }

        if (!target.level().isClientSide()) {
            if (leashable.isLeashed()) {
                leashable.dropLeash();
            }

            if (target instanceof ElephantEntity elephant) {
                elephant.markStrongLeash();
            }
            leashable.setLeashedTo(player, true);
            target.playSound(SoundEvents.LEAD_TIED);
            stack.consume(1, player);

            if (target instanceof ElephantEntity elephant
                    && player instanceof ServerPlayer serverPlayer) {
                elephant.rescueFromCircus(serverPlayer);
            }
        }

        return target.level().isClientSide()
                ? InteractionResult.SUCCESS
                : InteractionResult.SUCCESS_SERVER;
    }
}
