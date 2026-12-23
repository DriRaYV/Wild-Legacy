package com.wildlegacy.entity;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.util.GeckoLibUtil;
import com.wildlegacy.entity.ai.goal.ElephantHerdGoal;
import com.wildlegacy.entity.ai.goal.ElephantSeparationGoal;
import com.wildlegacy.entity.ai.goal.ElephantWhistleFollowGoal;
import com.wildlegacy.entity.ai.goal.ElephantCaptiveStayGoal;
import com.wildlegacy.tag.ModItemTags;
import com.wildlegacy.item.ModItems;
import com.wildlegacy.WildLegacy;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PlayerRideable;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;

public class ElephantEntity extends TamableAnimal implements GeoEntity, PlayerRideable {

    private static final String MAIN_CONTROLLER = "main";
    private static final String ATTACK_TRIGGER = "attack";
    private static final String FEED_TRIGGER = "feed";
    private static final float FOOD_HEAL_AMOUNT = 6.0F;
    private static final int BABY_GROWTH_SECONDS_PER_FEED = 120;
    private static final int TAME_MAX_ATTEMPTS = 12;
    private static final String TAME_TRUST_DATA_KEY = "TameTrust";
    private static final String BLANKET_DATA_KEY = "HasElephantBlanket";
    private static final String STRONG_LEASH_DATA_KEY = "HasStrongLeash";
    private static final String CIRCUS_CAPTIVE_TAG = "wildlegacy_circus_captive";
    private static final String CIRCUS_RESCUED_TAG = "wildlegacy_circus_rescued";
    private static final Identifier RESCUE_ADVANCEMENT =
            Identifier.fromNamespaceAndPath("wildlegacy", "rescue_elephant");
    private static final EntityDataAccessor<Boolean> DATA_HAS_ELEPHANT_BLANKET =
            SynchedEntityData.defineId(
                    ElephantEntity.class,
                    EntityDataSerializers.BOOLEAN
            );

    private int tameTrust;
    private int whistleFollowTicks;
    private boolean hasStrongLeash;

    private final AnimatableInstanceCache cache =
            GeckoLibUtil.createInstanceCache(this);

    private static final RawAnimation IDLE =
            RawAnimation.begin()
                    .thenLoop("animation.elephant.idle");

    private static final RawAnimation WALK =
            RawAnimation.begin()
                    .thenLoop("animation.elephant.walk");

    private static final RawAnimation RUN =
            RawAnimation.begin()
                    .thenLoop("animation.elephant.run");

    private static final RawAnimation ATTACK =
            RawAnimation.begin()
                    .thenPlay("animation.elephant.attack");

    private static final RawAnimation FEED =
            RawAnimation.begin()
                    .thenPlay("animation.elephant.drink");

    private static final RawAnimation TRUNK_SWAY =
            RawAnimation.begin()
                    .thenLoop("animation.elephant.trunk_sway");

    private static final RawAnimation EAR_FLAP =
            RawAnimation.begin()
                    .thenPlay("animation.elephant.ear_flap");

    private static final RawAnimation TAIL_SWAY =
            RawAnimation.begin()
                    .thenLoop("animation.elephant.tail_sway");

    public ElephantEntity(
            EntityType<? extends TamableAnimal> type,
            Level level
    ) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return TamableAnimal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 60.0)
                .add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.STEP_HEIGHT, 1.25)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 0.8)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.TEMPT_RANGE, 12.0)
                .add(Attributes.ATTACK_DAMAGE, 8.0);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        GroundPathNavigation navigation = new GroundPathNavigation(this, level);
        navigation.setCanFloat(true);
        return navigation;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_HAS_ELEPHANT_BLANKET, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2, true));
        this.goalSelector.addGoal(2, new ElephantCaptiveStayGoal(this));
        this.goalSelector.addGoal(3, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(4, new ElephantWhistleFollowGoal(this, 1.2, 5.0, 2.5));
        this.goalSelector.addGoal(5, new ElephantSeparationGoal(this, 4.5, 0.9));
        this.goalSelector.addGoal(6, new TemptGoal(this, 1.1, this::isFood, false));
        this.goalSelector.addGoal(7, new ElephantHerdGoal(this, 1.0, 10.0, 7.0, 14.0));
        this.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 1.0));
        this.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
    }

    @Override
    public boolean doHurtTarget(@NonNull ServerLevel level, @NonNull Entity target) {
        boolean successfulAttack = super.doHurtTarget(level, target);
        if (successfulAttack) {
            this.triggerAnim(MAIN_CONTROLLER, ATTACK_TRIGGER);
        }

        return successfulAttack;
    }

    public boolean isFood(ItemStack stack) {
        return stack.is(ModItemTags.ELEPHANT_FOOD);
    }

    @Override
    public ElephantEntity getBreedOffspring(@NonNull ServerLevel level, @NonNull AgeableMob partner) {
        return ModEntities.ELEPHANT.get().create(level, EntitySpawnReason.BREEDING);
    }

    @Override
    public float getAgeScale() {
        return this.isBaby() ? 0.5F : 1.0F;
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return !this.isOwnedBy(target) && super.canAttack(target);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.whistleFollowTicks > 0) {
            this.whistleFollowTicks--;
        }

        if (!this.level().isClientSide()) {
            ServerLevel serverLevel = (ServerLevel) this.level();
            if (!this.isCircusCaptive()
                    && !this.entityTags().contains(CIRCUS_RESCUED_TAG)
                    && !this.isTame()
                    && this.isPersistenceRequired()
                    && this.tickCount % 20 == 0
                    && this.findNearestFence(serverLevel) != null) {
                this.addTag(CIRCUS_CAPTIVE_TAG);
            }

            if (!this.isCircusCaptive()) {
                return;
            }

            if (this.getLeashHolder() instanceof ServerPlayer rescuer) {
                this.completeCircusRescue(rescuer);
            } else if (!this.isLeashed() && this.tickCount % 20 == 0) {
                this.attachCaptiveToNearestFence(serverLevel);
            }
        }
    }

    public void followWhistle(int durationTicks) {
        this.whistleFollowTicks = Math.max(this.whistleFollowTicks, durationTicks);
    }

    public boolean isFollowingWhistle() {
        return this.whistleFollowTicks > 0;
    }

    public boolean isCircusCaptive() {
        return this.entityTags().contains(CIRCUS_CAPTIVE_TAG);
    }

    private void completeCircusRescue(ServerPlayer rescuer) {
        this.removeTag(CIRCUS_CAPTIVE_TAG);
        this.addTag(CIRCUS_RESCUED_TAG);

        ItemStack reward = new ItemStack(ModItems.PROTECTOR_WHISTLE.get());
        if (!rescuer.addItem(reward)) {
            this.spawnAtLocation((ServerLevel) this.level(), reward);
        }

        AdvancementHolder advancement = ((ServerLevel) rescuer.level())
                .getServer()
                .getAdvancements()
                .get(RESCUE_ADVANCEMENT);
        if (advancement != null) {
            boolean awarded = false;
            for (String criterion : advancement.value().criteria().keySet()) {
                awarded |= rescuer.getAdvancements().award(advancement, criterion);
            }
            WildLegacy.LOGGER.info(
                    "Circus elephant rescued by {}. Advancement newly awarded: {}",
                    rescuer.getGameProfile().name(),
                    awarded
            );
        } else {
            WildLegacy.LOGGER.error(
                    "Could not find advancement {} while rescuing circus elephant",
                    RESCUE_ADVANCEMENT
            );
        }

        rescuer.sendOverlayMessage(
                Component.translatable("message.wildlegacy.elephant_rescued")
        );
        rescuer.sendSystemMessage(
                Component.translatable("message.wildlegacy.elephant_rescued")
        );
    }

    private void attachCaptiveToNearestFence(ServerLevel level) {
        BlockPos nearestFence = this.findNearestFence(level);

        if (nearestFence != null) {
            this.hasStrongLeash = true;
            this.setLeashedTo(
                    LeashFenceKnotEntity.getOrCreateKnot(level, nearestFence),
                    true
            );
        }
    }

    private BlockPos findNearestFence(ServerLevel level) {
        BlockPos nearestFence = null;
        double nearestDistance = Double.MAX_VALUE;

        for (BlockPos candidate : BlockPos.withinManhattan(this.blockPosition(), 10)) {
            if (!level.getBlockState(candidate).is(BlockTags.FENCES)) {
                continue;
            }

            double distance = candidate.distToCenterSqr(
                    this.getX(),
                    this.getY(),
                    this.getZ()
            );
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearestFence = candidate.immutable();
            }
        }

        return nearestFence;
    }

    public void rescueFromCircus(ServerPlayer rescuer) {
        if (!this.isCircusCaptive()
                && !this.entityTags().contains(CIRCUS_RESCUED_TAG)
                && !this.isTame()
                && this.isPersistenceRequired()) {
            this.addTag(CIRCUS_CAPTIVE_TAG);
        }

        if (this.isCircusCaptive()) {
            this.completeCircusRescue(rescuer);
        }
    }

    public void markStrongLeash() {
        this.hasStrongLeash = true;
    }

    @Override
    public void dropLeash() {
        boolean dropStrongLead = this.hasStrongLeash;
        this.removeLeash();
        if (this.level() instanceof ServerLevel serverLevel) {
            this.spawnAtLocation(
                    serverLevel,
                    dropStrongLead
                            ? ModItems.STRONG_LEAD.get()
                            : Items.LEAD
            );
        }
    }

    @Override
    public void onLeashRemoved() {
        super.onLeashRemoved();
        this.hasStrongLeash = false;
    }

    @Override
    public boolean canBeLeashed() {
        return true;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt(TAME_TRUST_DATA_KEY, this.tameTrust);
        output.putBoolean(BLANKET_DATA_KEY, this.hasElephantBlanket());
        output.putBoolean(STRONG_LEASH_DATA_KEY, this.hasStrongLeash);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.tameTrust = input.getIntOr(TAME_TRUST_DATA_KEY, 0);
        this.setHasElephantBlanket(input.getBooleanOr(BLANKET_DATA_KEY, false));
        this.hasStrongLeash = input.getBooleanOr(STRONG_LEASH_DATA_KEY, false);
    }

    @Override
    public @NonNull InteractionResult interact(
            Player player,
            @NonNull InteractionHand hand,
            @NonNull Vec3 location
    ) {
        if (player.getItemInHand(hand).is(Items.LEAD)) {
            return InteractionResult.PASS;
        }

        return super.interact(player, hand, location);
    }

    @Override
    public @NonNull InteractionResult mobInteract(Player player, @NonNull InteractionHand hand) {
        ItemStack heldItem = player.getItemInHand(hand);
        if (heldItem.is(ModItems.ELEPHANT_BLANKET.get())) {
            return this.equipElephantBlanket(player, hand, heldItem);
        }

        if (heldItem.isEmpty()
                && player.isSecondaryUseActive()
                && this.isTame()
                && this.hasElephantBlanket()
                && this.isOwnedBy(player)
                && !this.isVehicle()) {
            if (!this.level().isClientSide()) {
                this.setHasElephantBlanket(false);
                ItemStack returnedBlanket = new ItemStack(ModItems.ELEPHANT_BLANKET.get());
                if (!player.addItem(returnedBlanket)) {
                    this.spawnAtLocation((ServerLevel) this.level(), returnedBlanket);
                }
                player.sendOverlayMessage(
                        Component.translatable("message.wildlegacy.elephant_blanket_removed")
                );
            }
            return this.level().isClientSide()
                    ? InteractionResult.SUCCESS
                    : InteractionResult.SUCCESS_SERVER;
        }

        if (heldItem.isEmpty()
                && this.isTame()
                && this.hasElephantBlanket()
                && this.isOwnedBy(player)
                && !this.isBaby()) {
            if (!this.level().isClientSide()) {
                player.startRiding(this);
            }
            return this.level().isClientSide()
                    ? InteractionResult.SUCCESS
                    : InteractionResult.SUCCESS_SERVER;
        }

        if (!this.isFood(heldItem)) {
            return super.mobInteract(player, hand);
        }

        if (this.isBaby()) {
            if (this.level().isClientSide()) {
                return InteractionResult.SUCCESS;
            }

            this.usePlayerItem(player, hand, heldItem);
            this.ageUp(BABY_GROWTH_SECONDS_PER_FEED, true);
            this.heal(FOOD_HEAL_AMOUNT);
            this.playEatingSound();
            this.triggerAnim(MAIN_CONTROLLER, FEED_TRIGGER);
            return InteractionResult.SUCCESS_SERVER;
        }

        if (!this.isTame()) {
            if (this.level().isClientSide()) {
                return InteractionResult.SUCCESS;
            }

            this.usePlayerItem(player, hand, heldItem);
            this.heal(FOOD_HEAL_AMOUNT);
            this.triggerAnim(MAIN_CONTROLLER, FEED_TRIGGER);
            if (this.getAge() == 0 && this.canFallInLove()) {
                this.setInLove(player);
            }
            this.tameTrust = Math.min(this.tameTrust + 1, TAME_MAX_ATTEMPTS);

            ServerLevel serverLevel = (ServerLevel) this.level();
            serverLevel.sendParticles(
                    ParticleTypes.HAPPY_VILLAGER,
                    this.getX(),
                    this.getY() + this.getBbHeight() * 0.75,
                    this.getZ(),
                    5,
                    0.6,
                    0.5,
                    0.6,
                    0.0
            );

            if (this.getRandom().nextFloat() < this.getTameChance()) {
                this.tame(player);
                this.setTarget(null);
                this.level().broadcastEntityEvent(this, (byte) 7);
                player.sendOverlayMessage(
                        Component.translatable("message.wildlegacy.elephant_tamed")
                );
            } else {
                player.sendOverlayMessage(
                        Component.translatable("message.wildlegacy.elephant_trust")
                );
            }

            return InteractionResult.SUCCESS_SERVER;
        }

        InteractionResult animalInteraction = super.mobInteract(player, hand);
        if (animalInteraction.consumesAction()) {
            if (!this.level().isClientSide()) {
                this.heal(FOOD_HEAL_AMOUNT);
                this.triggerAnim(MAIN_CONTROLLER, FEED_TRIGGER);
            }
            return animalInteraction;
        }

        if (this.level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        this.usePlayerItem(player, hand, heldItem);
        this.heal(FOOD_HEAL_AMOUNT);
        this.triggerAnim(MAIN_CONTROLLER, FEED_TRIGGER);
        return InteractionResult.SUCCESS_SERVER;
    }

    private InteractionResult equipElephantBlanket(
            Player player,
            InteractionHand hand,
            ItemStack blanketStack
    ) {
        if (this.isBaby() || !this.isTame() || !this.isOwnedBy(player)) {
            return InteractionResult.PASS;
        }

        if (this.hasElephantBlanket()) {
            if (!this.level().isClientSide()) {
                player.sendOverlayMessage(
                        Component.translatable("message.wildlegacy.elephant_already_equipped")
                );
            }
            return this.level().isClientSide()
                    ? InteractionResult.SUCCESS
                    : InteractionResult.SUCCESS_SERVER;
        }

        if (!this.level().isClientSide()) {
            this.usePlayerItem(player, hand, blanketStack);
            this.setHasElephantBlanket(true);
            player.sendOverlayMessage(
                    Component.translatable("message.wildlegacy.elephant_blanket_equipped")
            );
        }

        return this.level().isClientSide()
                ? InteractionResult.SUCCESS
                : InteractionResult.SUCCESS_SERVER;
    }

    @Override
    public LivingEntity getControllingPassenger() {
        Entity passenger = this.getFirstPassenger();
        if (this.hasElephantBlanket()
                && passenger instanceof Player player
                && this.isOwnedBy(player)) {
            return player;
        }
        return super.getControllingPassenger();
    }

    public boolean hasElephantBlanket() {
        return this.entityData.get(DATA_HAS_ELEPHANT_BLANKET);
    }

    private void setHasElephantBlanket(boolean hasBlanket) {
        this.entityData.set(DATA_HAS_ELEPHANT_BLANKET, hasBlanket);
    }

    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travelVector) {
        float sideways = player.xxa * 0.5F;
        float forward = player.zza;
        if (forward <= 0.0F) {
            forward *= 0.25F;
        }
        return new Vec3(sideways, 0.0, forward);
    }

    @Override
    protected void tickRidden(Player player, Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        this.setYRot(player.getYRot());
        this.setXRot(player.getXRot() * 0.5F);
        this.yRotO = this.getYRot();
        this.yBodyRot = this.getYRot();
        this.yHeadRot = this.getYRot();
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        return (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED) * 0.9F;
    }

    private float getTameChance() {
        return switch (this.tameTrust) {
            case 1 -> 0.03F;
            case 2 -> 0.05F;
            case 3 -> 0.08F;
            case 4 -> 0.12F;
            case 5 -> 0.18F;
            case 6 -> 0.25F;
            case 7 -> 0.35F;
            case 8 -> 0.45F;
            case 9 -> 0.60F;
            case 10 -> 0.75F;
            case 11 -> 0.90F;
            default -> 1.0F;
        };
    }

    @Override
    public void registerControllers(
            AnimatableManager.ControllerRegistrar controllers
    ) {
        controllers.add(
                new AnimationController<ElephantEntity>(MAIN_CONTROLLER, 4, this::selectMainAnimation)
                        .triggerableAnim(ATTACK_TRIGGER, ATTACK)
                        .triggerableAnim(FEED_TRIGGER, FEED),
                new AnimationController<ElephantEntity>("trunk", 5, this::selectTrunkAnimation)
                        .additiveAnimations(),
                new AnimationController<ElephantEntity>("ears", 3, this::selectEarAnimation)
                        .additiveAnimations(),
                new AnimationController<ElephantEntity>("tail", 5, this::selectTailAnimation)
                        .additiveAnimations()
        );
    }

    private PlayState selectMainAnimation(AnimationTest<ElephantEntity> test) {
        if (!test.isMoving()) {
            return test.setAndContinue(IDLE);
        }

        return test.setAndContinue(this.isAggressive() ? RUN : WALK);
    }

    private PlayState selectTrunkAnimation(AnimationTest<ElephantEntity> test) {
        return canPlayAmbientAnimation(test)
                ? test.setAndContinue(TRUNK_SWAY)
                : PlayState.STOP;
    }

    private PlayState selectEarAnimation(AnimationTest<ElephantEntity> test) {
        boolean earFlapWindow = this.tickCount % 240 < 30;
        return canPlayAmbientAnimation(test) && earFlapWindow
                ? test.setAndContinue(EAR_FLAP)
                : PlayState.STOP;
    }

    private PlayState selectTailAnimation(AnimationTest<ElephantEntity> test) {
        return canPlayAmbientAnimation(test)
                ? test.setAndContinue(TAIL_SWAY)
                : PlayState.STOP;
    }

    private boolean canPlayAmbientAnimation(AnimationTest<ElephantEntity> test) {
        return !test.isMoving() && !this.isAggressive();
    }

    @Override
    public @NonNull AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
