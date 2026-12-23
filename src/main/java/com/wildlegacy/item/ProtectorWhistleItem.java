package com.wildlegacy.item;

import com.wildlegacy.entity.ElephantEntity;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;

public class ProtectorWhistleItem extends Item {

    private static final double CALL_RADIUS = 48.0;
    private static final int FOLLOW_DURATION_TICKS = 20 * 30;
    private static final int COOLDOWN_TICKS = 20 * 10;

    public ProtectorWhistleItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NonNull InteractionResult use(
            @NonNull Level level,
            @NonNull Player player,
            @NonNull InteractionHand hand
    ) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel) {
            List<ElephantEntity> elephants = serverLevel.getEntitiesOfClass(
                    ElephantEntity.class,
                    player.getBoundingBox().inflate(CALL_RADIUS),
                    elephant -> elephant.isTame() && elephant.isOwnedBy(player)
            );

            elephants.forEach(elephant -> elephant.followWhistle(FOLLOW_DURATION_TICKS));
            player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
            serverLevel.playSound(
                    null,
                    player.blockPosition(),
                    SoundEvents.NOTE_BLOCK_FLUTE.value(),
                    SoundSource.PLAYERS,
                    1.0F,
                    1.4F
            );
            player.sendOverlayMessage(
                    Component.translatable(
                            elephants.isEmpty()
                                    ? "message.wildlegacy.protector_whistle_none"
                                    : "message.wildlegacy.protector_whistle_called",
                            elephants.size()
                    )
            );
        }

        return level.isClientSide()
                ? InteractionResult.SUCCESS
                : InteractionResult.SUCCESS_SERVER;
    }
}
