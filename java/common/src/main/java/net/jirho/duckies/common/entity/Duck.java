package net.jirho.duckies.common.entity;

import java.util.UUID;

import net.jirho.duckies.common.advancement.DuckiesAdvancements;
import net.jirho.duckies.init.DuckiesEntities;
import net.jirho.duckies.init.DuckiesItems;
import net.jirho.duckies.init.DuckiesSounds;
import net.jirho.duckies.init.DuckiesTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class Duck extends TamableAnimal implements NeutralMob {
    private static final EntityDataAccessor<Integer> DATA_COLOR = SynchedEntityData.defineId(Duck.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> DATA_ANGER_END_TIME = SynchedEntityData.defineId(Duck.class,
            EntityDataSerializers.LONG);
    private static final UniformInt PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(20, 39);
    private static final SoundEvent STEP_SOUND = SoundEvent.createVariableRangeEvent(Identifier.withDefaultNamespace("entity.chicken.step"));
    private static final int HELD_ITEM_CONSUME_DELAY = 100;
    private static final float WATER_SWIM_SPEED_SCALE = 0.5F;
    private @Nullable EntityReference<LivingEntity> persistentAngerTarget;
    private int ticksSinceEaten;
    private @Nullable UUID consumableProvider;

    public Duck(EntityType<? extends TamableAnimal> entityType, Level level) {
        super(entityType, level);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(2, new DuckSwimGoal(this));
        this.goalSelector.addGoal(3, new FollowOwnerGoal(this, 1.0D, 10.0F, 2.0F));
        this.goalSelector.addGoal(4, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(5, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(6, new LeapAtTargetGoal(this, 0.4F));
        this.goalSelector.addGoal(7,
                new DuckTemptGoal(this, 1.0D, stack -> stack.is(DuckiesTags.DUCK_EDIBLE), false));
        this.goalSelector.addGoal(8, new FollowParentGoal(this, 1.1D));
        this.goalSelector.addGoal(9, new RandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(11, new RandomLookAroundGoal(this));
        this.goalSelector.addGoal(12, new DuckSearchForItemsGoal(this));
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(3, new DuckHurtByTargetGoal(this));
        this.targetSelector.addGoal(4,
                new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, this::isAngryAt));
        this.targetSelector.addGoal(5, new ResetUniversalAngerTargetGoal<>(this, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, 4.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 10.0D)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putByte("Color", (byte) this.getColor().getId());
        this.addPersistentAngerSaveData(output);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        input.getInt("Color").ifPresent(color -> this.setColor(DyeColor.byId(color)));
        this.readPersistentAngerSaveData(this.level(), input);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_COLOR, DyeColor.RED.getId());
        builder.define(DATA_ANGER_END_TIME, -1L);
    }

    public DyeColor getColor() {
        return DyeColor.byId(this.entityData.get(DATA_COLOR));
    }

    public void setColor(DyeColor color) {
        this.entityData.set(DATA_COLOR, color.getId());
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            this.updatePersistentAnger((ServerLevel) this.level(), true);
            ++this.ticksSinceEaten;
            this.tryConsumeHeldItem();
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.onGround()) {
            Vec3 movement = this.getDeltaMovement();
            if (movement.y < 0.0D) {
                this.setDeltaMovement(movement.multiply(1.0D, 0.6D, 1.0D));
            }
        }
    }

    public boolean canMove() {
        return !this.isOrderedToSit();
    }

    /** Always, also when it is summoned: Minecraft reads this from the saved data of a mob, and turns it off if it is not in there. */
    @Override
    public boolean canPickUpLoot() {
        return true;
    }

    public boolean canTakeItem(ItemStack stack) {
        EquipmentSlot slot = this.getEquipmentSlotForItem(stack);
        if (slot != EquipmentSlot.MAINHAND) {
            return false;
        }
        return this.canHoldItem(stack);
    }

    @Override
    public boolean canHoldItem(ItemStack stack) {
        if (this.isDuckweed(stack)) {
            return !this.isHoldingDuckweed();
        }
        ItemStack heldItem = this.getItemBySlot(EquipmentSlot.MAINHAND);
        if (heldItem.isEmpty()) {
            return true;
        }
        return this.getPickupPriority(stack) > this.getPickupPriority(heldItem);
    }

    public int getPickupPriority(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        if (this.isDuckweed(stack)) {
            return 3;
        }
        if (this.isDuckEdible(stack) || this.isDrinkablePotion(stack)) {
            return 2;
        }
        return 1;
    }

    public boolean isDuckEdible(ItemStack stack) {
        return !this.isDuckweed(stack) && stack.is(DuckiesTags.DUCK_EDIBLE);
    }

    public boolean isDrinkablePotion(ItemStack stack) {
        return stack.is(Items.POTION) && this.hasEffectivePotionEffects(stack);
    }

    private boolean hasEffectivePotionEffects(ItemStack stack) {
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        return contents != null && contents.hasEffects();
    }

    public boolean isHoldingConsumable() {
        ItemStack heldItem = this.getItemBySlot(EquipmentSlot.MAINHAND);
        return this.isConsumable(heldItem);
    }

    private boolean isConsumable(ItemStack stack) {
        return this.isDuckweed(stack) || this.isDuckEdible(stack) || this.isDrinkablePotion(stack);
    }

    private boolean isDuckweed(ItemStack stack) {
        return stack.is(DuckiesItems.DUCKWEED);
    }

    private boolean isHoldingDuckweed() {
        return this.isDuckweed(this.getItemBySlot(EquipmentSlot.MAINHAND));
    }

    private void tryConsumeHeldItem() {
        ItemStack heldItem = this.getItemBySlot(EquipmentSlot.MAINHAND);
        if (heldItem.isEmpty() || this.ticksSinceEaten < HELD_ITEM_CONSUME_DELAY) {
            return;
        }
        if (this.isDuckweed(heldItem) || this.isDuckEdible(heldItem)) {
            this.consumeHeldFood(heldItem);
        } else if (this.isDrinkablePotion(heldItem)) {
            this.drinkHeldPotion(heldItem);
        }
    }

    private void consumeHeldFood(ItemStack heldItem) {
        ItemStack eatenItem = heldItem.copy();
        this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        this.playSound(SoundEvents.GENERIC_EAT.value(), 1.0F, 1.0F);
        this.spawnEatParticles(eatenItem);
        if (this.getHealth() < this.getMaxHealth()) {
            this.heal(2.0F);
        }
        this.ticksSinceEaten = 0;
    }

    private void drinkHeldPotion(ItemStack heldItem) {
        ItemStack drunkItem = heldItem.copy();
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.GLASS_BOTTLE));
        this.playSound(SoundEvents.GENERIC_DRINK.value(), 1.0F, 1.0F);
        PotionContents contents = drunkItem.get(DataComponents.POTION_CONTENTS);
        if (contents != null) {
            for (MobEffectInstance effect : contents.getAllEffects()) {
                if (effect.getEffect().value().isInstantaneous()) {
                    effect.getEffect().value().applyInstantaneousEffect(
                            (ServerLevel) this.level(), this, this, this, effect.getAmplifier(), 1.0D);
                } else {
                    this.addEffect(new MobEffectInstance(effect));
                }
            }
        }
        if (this.consumableProvider != null && this.level().getPlayerByUUID(this.consumableProvider) instanceof ServerPlayer player) {
            DuckiesAdvancements.grant(player, DuckiesAdvancements.LEMONADE_STAND, "fed_potion");
        }
        this.consumableProvider = null;
        this.ticksSinceEaten = 0;
    }

    private void spawnEatParticles(ItemStack stack) {
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    new ItemParticleOption(ParticleTypes.ITEM, ItemStackTemplate.fromNonEmptyStack(stack)),
                    this.getX(),
                    this.getY() + (double) this.getBbHeight() * 0.5D,
                    this.getZ(),
                    7,
                    0.2D,
                    0.1D,
                    0.2D,
                    0.05D);
        }
    }

    @Override
    protected void pickUpItem(ServerLevel level, ItemEntity itemEntity) {
        ItemStack stack = itemEntity.getItem();
        if (!this.canHoldItem(stack)) {
            return;
        }

        ItemStack pickedUpItem = stack.copy();
        pickedUpItem.setCount(1);

        int count = stack.getCount();
        if (count > 1) {
            this.dropItemStack(stack.split(count - 1));
        }

        this.spitOutItem(this.getItemBySlot(EquipmentSlot.MAINHAND));
        this.onItemPickup(itemEntity);
        this.setItemSlot(EquipmentSlot.MAINHAND, stack.split(1));
        this.setGuaranteedDrop(EquipmentSlot.MAINHAND);
        this.take(itemEntity, pickedUpItem.getCount());
        itemEntity.discard();
        this.ticksSinceEaten = 0;

        if (itemEntity.getOwner() instanceof ServerPlayer player) {
            if (pickedUpItem.is(ItemTags.SWORDS)) {
                DuckiesAdvancements.grant(player, DuckiesAdvancements.PEACE_WAS_NEVER_AN_OPTION, "gave_sword");
            } else if (this.isDrinkablePotion(pickedUpItem)) {
                this.consumableProvider = player.getUUID();
            }
        }
    }

    private void spitOutItem(ItemStack stack) {
        if (stack.isEmpty() || this.level().isClientSide()) {
            return;
        }

        if (stack.is(Items.POTION)) {
            this.consumableProvider = null;
        }

        ItemEntity itemEntity = new ItemEntity(this.level(), this.getX() + this.getLookAngle().x, this.getY() + 1.0D,
                this.getZ() + this.getLookAngle().z, stack);
        itemEntity.setPickUpDelay(40);
        itemEntity.setThrower(this);
        this.playSound(SoundEvents.FOX_SPIT, 1.0F, 1.0F);
        this.level().addFreshEntity(itemEntity);
    }

    private void dropItemStack(ItemStack stack) {
        ItemEntity itemEntity = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), stack);
        this.level().addFreshEntity(itemEntity);
    }

    @Override
    public boolean isPushable() {
        return true;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(DuckiesItems.DUCKWEED);
    }

    @Override
    public boolean canMate(Animal otherAnimal) {
        return otherAnimal instanceof Duck other
                && this.isTame()
                && other.isTame()
                && super.canMate(otherAnimal);
    }

    private void feedDuckEdible(ItemStack food) {
        this.playSound(SoundEvents.GENERIC_EAT.value(), 1.0F, 1.0F);
        this.spawnEatParticles(food);
        if (this.getHealth() < this.getMaxHealth()) {
            this.heal(2.0F);
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        if (this.level().isClientSide()) {
            if ((this.isFood(itemStack) || this.isDuckEdible(itemStack)) && this.getHealth() < this.getMaxHealth()) {
                return InteractionResult.SUCCESS;
            }
            if (this.isTame() && itemStack.has(DataComponents.DYE)) {
                return InteractionResult.SUCCESS;
            }
            if (this.isTame() && this.isOwnedBy(player) && !this.isFood(itemStack)) {
                return InteractionResult.SUCCESS;
            }
            if (!this.isTame() && this.isFood(itemStack)) {
                return InteractionResult.SUCCESS;
            }
            return super.mobInteract(player, hand);
        }

        if (this.isTame()) {
            if ((this.isFood(itemStack) || this.isDuckEdible(itemStack)) && this.getHealth() < this.getMaxHealth()) {
                this.feedDuckEdible(itemStack);
                itemStack.consume(1, player);
                return InteractionResult.CONSUME;
            }

            DyeColor dyeColor = itemStack.get(DataComponents.DYE);
            if (dyeColor != null) {
                if (dyeColor != this.getColor()) {
                    this.setColor(dyeColor);
                    itemStack.consume(1, player);
                }
                return InteractionResult.SUCCESS;
            }

            InteractionResult interactionResult = super.mobInteract(player, hand);
            if (!interactionResult.consumesAction() && this.isOwnedBy(player)) {
                this.setOrderedToSit(!this.isOrderedToSit());
                return InteractionResult.SUCCESS;
            }
            return interactionResult;
        }

        if (this.isFood(itemStack)) {
            itemStack.consume(1, player);
            if (this.random.nextInt(3) == 0) {
                this.tame(player);
                this.navigation.stop();
                this.setTarget(null);
                this.setOrderedToSit(true);
                this.level().broadcastEntityEvent(this, (byte) 7);
            } else {
                this.level().broadcastEntityEvent(this, (byte) 6);
            }
            return InteractionResult.SUCCESS;
        }

        if ((this.isFood(itemStack) || this.isDuckEdible(itemStack)) && this.getHealth() < this.getMaxHealth()) {
            this.feedDuckEdible(itemStack);
            itemStack.consume(1, player);
            return InteractionResult.CONSUME;
        }

        return super.mobInteract(player, hand);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        this.setOrderedToSit(false);
        return super.hurtServer(level, source, amount);
    }

    @Override
    public boolean isAngryAt(LivingEntity entity, ServerLevel level) {
        return !this.isTame() && NeutralMob.super.isAngryAt(entity, level);
    }

    @Override
    public boolean isAggressive() {
        return this.isAngry() || this.getTarget() != null;
    }

    @Override
    public EntityDimensions getDefaultDimensions(Pose pose) {
        EntityDimensions dimensions = super.getDefaultDimensions(pose);
        return dimensions.withEyeHeight(dimensions.height() * (this.isBaby() ? 0.85F : 0.92F));
    }

    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob parent) {
        Duck duck = DuckiesEntities.DUCK.create(level, EntitySpawnReason.BREEDING);
        if (this.isTame()) {
            duck.setOwnerReference(this.getOwnerReference());
            duck.setTame(true, true);
        }
        duck.setColor(DyeColor.getMixedColor(level, this.getColor(), ((Duck) parent).getColor()));
        return duck;
    }

    /** Like that of other animals, but at a speed that depends on how fast the duck walks. */
    @Override
    protected void travelInWater(Vec3 input, double baseGravity, boolean isFalling, double oldY) {
        float waterSlowDown = this.getWaterSlowDown();
        this.moveRelative(this.getSpeed() * WATER_SWIM_SPEED_SCALE, input);
        this.move(MoverType.SELF, this.getDeltaMovement());
        Vec3 movement = this.getDeltaMovement();
        if (this.horizontalCollision && this.onClimbable()) {
            movement = new Vec3(movement.x, 0.2D, movement.z);
        }
        movement = movement.multiply(waterSlowDown, 0.8D, waterSlowDown);
        movement = this.getFluidFallingAdjustedMovement(baseGravity, isFalling, movement);
        // Onto the bank.
        if (this.horizontalCollision && this.isFree(movement.x, movement.y + 0.6D - this.getY() + oldY, movement.z)) {
            movement = new Vec3(movement.x, 0.3D, movement.z);
        }
        this.setDeltaMovement(movement);
    }

    @Override
    public long getPersistentAngerEndTime() {
        return this.entityData.get(DATA_ANGER_END_TIME);
    }

    @Override
    public void setPersistentAngerEndTime(long time) {
        this.entityData.set(DATA_ANGER_END_TIME, time);
    }

    @Override
    public @Nullable EntityReference<LivingEntity> getPersistentAngerTarget() {
        return this.persistentAngerTarget;
    }

    @Override
    public void setPersistentAngerTarget(@Nullable EntityReference<LivingEntity> target) {
        this.persistentAngerTarget = target;
    }

    @Override
    public void startPersistentAngerTimer() {
        this.setTimeToRemainAngry(PERSISTENT_ANGER_TIME.sample(this.random));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isAggressive() ? DuckiesSounds.DUCK_ATTACK : DuckiesSounds.DUCK_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return DuckiesSounds.DUCK_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return DuckiesSounds.DUCK_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(STEP_SOUND, 0.15F, 1.0F);
    }

    public static boolean canSpawn(EntityType<Duck> entity, LevelAccessor level, EntitySpawnReason spawnType, BlockPos pos,
            RandomSource random) {
        return Animal.checkAnimalSpawnRules(entity, level, spawnType, pos, random);
    }
}
