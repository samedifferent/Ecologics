package samebutdifferent.ecologics.entity;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.function.IntFunction;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.Codec;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.Util;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.fox.Fox;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import samebutdifferent.ecologics.config.ConfigCommon;
import samebutdifferent.ecologics.entity.ai.navigation.BetterWallClimberNavigation;
import samebutdifferent.ecologics.registry.ModEntityTypes;
import samebutdifferent.ecologics.registry.ModSoundEvents;
import samebutdifferent.ecologics.registry.ModTags;

public class Squirrel extends Animal 
{
    private static final EntityDataAccessor<Byte> DATA_FLAGS_ID = SynchedEntityData.defineId(Squirrel.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> DATA_TRUSTING = SynchedEntityData.defineId(Squirrel.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_VARIANT = SynchedEntityData.defineId(Squirrel.class, EntityDataSerializers.INT);

    public Squirrel(EntityType<? extends Animal> type, Level level) {
        super(type, level);
        this.setCanPickUpLoot(true);
    }

    // ATTRIBUTES, GOALS, DATA
    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0D).add(Attributes.MOVEMENT_SPEED, 0.4F).add(Attributes.TEMPT_RANGE, 10.0F);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.0D));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.0D, itemstack -> itemstack.is(ModTags.ItemTags.SQUIRREL_FOOD), false));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.0D));
        this.goalSelector.addGoal(5, new SquirrelSearchForSaplingsGoal(this));
        this.goalSelector.addGoal(6, new SquirrelPlantSaplingGoal(this, 1.0F, 8, 4));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(9, new RandomLookAroundGoal(this));
        if (ConfigCommon.getFoxesAttackSquirrels()) {
            this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Fox.class, 6.0F, 1.1D, 1.3D));
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_FLAGS_ID, (byte)0);
        builder.define(DATA_TRUSTING, false);
        builder.define(DATA_VARIANT, Squirrel.Variant.BROWN.getId());
    }

    @Override
    public void addAdditionalSaveData(ValueOutput value) {
        super.addAdditionalSaveData(value);
        value.putBoolean("Trusting", this.isTrusting());
        value.store("Variant", Squirrel.Variant.CODEC, this.getVariant());
    }

    @Override
    public void readAdditionalSaveData(ValueInput value) {
        super.readAdditionalSaveData(value);
        this.setTrusting(value.getBooleanOr("Trusting", false));
        this.setVariant(value.read("Variant", Squirrel.Variant.CODEC).orElse(Squirrel.Variant.DEFAULT));
    }

    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, @Nullable SpawnGroupData groupData) {
        boolean isBaby = false;
        RandomSource random = level.getRandom();
        if (groupData instanceof Squirrel.SquirrelGroupData) {
            if (((Squirrel.SquirrelGroupData)groupData).getGroupSize() >= 2) {
                isBaby = true;
            }
        } else {
            groupData = new Squirrel.SquirrelGroupData(Squirrel.Variant.getCommonSpawnVariant(random), Squirrel.Variant.getCommonSpawnVariant(random));
        }
        if (level.getBiome(this.blockPosition()).is(BiomeTags.IS_TAIGA) && random.nextFloat() < 0.1F) {
            this.setVariant(Squirrel.Variant.BLACK);
        }
        else {
            this.setVariant(((Squirrel.SquirrelGroupData)groupData).getVariant(random));
        }
        if (isBaby) {
            this.setAge(-24000);
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, groupData);
    }
    
    // BREEDING & TRUSTING
    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        Squirrel baby = ModEntityTypes.SQUIRREL.create(level, EntitySpawnReason.BREEDING);
        if (baby != null) {
            Squirrel.Variant variant;
            if (useRareVariant(this.random)) {
                variant = Squirrel.Variant.getRareSpawnVariant(this.random);
            } else {
                variant = this.random.nextBoolean() ? this.getVariant() : ((Squirrel)partner).getVariant();
            }

            baby.setVariant(variant);
            baby.setPersistenceRequired();
        }
        return baby;
    }
    
    private static boolean useRareVariant(final RandomSource random) {
        return random.nextInt(100) == 0;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ModTags.ItemTags.SQUIRREL_FOOD);
    }

    boolean isTrusting() {
        return this.entityData.get(DATA_TRUSTING);
    }

    private void setTrusting(boolean pTrusting) {
        this.entityData.set(DATA_TRUSTING, pTrusting);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        if (!this.isTrusting() && itemstack.is(ModTags.ItemTags.SQUIRREL_FOOD)) {
            this.usePlayerItem(player, hand, itemstack);
            if (!this.level().isClientSide()) {
                if (this.random.nextInt(3) == 0) {
                    this.setTrusting(true);
                    this.spawnTrustingParticles(true);
                    this.level().broadcastEntityEvent(this, (byte)41);
                } else {
                    this.spawnTrustingParticles(false);
                    this.level().broadcastEntityEvent(this, (byte)40);
                }
            }
            return InteractionResult.SUCCESS;
        } else {
            return super.mobInteract(player, hand);
        }
    }

    @Override
    public void handleEntityEvent(byte pId) {
        if (pId == 41) {
            this.spawnTrustingParticles(true);
        } else if (pId == 40) {
            this.spawnTrustingParticles(false);
        } else {
            super.handleEntityEvent(pId);
        }
    }

    private void spawnTrustingParticles(boolean isTrusting) {
        ParticleOptions particleoptions = ParticleTypes.HEART;
        if (!isTrusting) {
            particleoptions = ParticleTypes.SMOKE;
        }

        for(int i = 0; i < 7; ++i) {
            double x = this.random.nextGaussian() * 0.02D;
            double y = this.random.nextGaussian() * 0.02D;
            double z = this.random.nextGaussian() * 0.02D;
            this.level().addParticle(particleoptions, this.getRandomX(1.0D), this.getRandomY() + 0.5D, this.getRandomZ(1.0D), x, y, z);
        }
    }

    /*@Override
    public boolean canTakeItem(ItemStack pItemstack) {
        EquipmentSlot equipmentslot = this.getEquipmentSlotForItem(pItemstack);
        if (!this.getItemBySlot(equipmentslot).isEmpty() || this.isBaby() || !this.isTrusting()) {
            return false;
        } else {
            return equipmentslot == EquipmentSlot.MAINHAND && super.canTakeItem(pItemstack);
        }
    }*/

    @Override
    public boolean canHoldItem(ItemStack pStack) {
        ItemStack itemstack = this.getItemBySlot(EquipmentSlot.MAINHAND);
        return itemstack.isEmpty() && pStack.is(ItemTags.SAPLINGS) && !this.isBaby() && this.isTrusting();
    }

    @Override
    protected void pickUpItem(ServerLevel level, ItemEntity pItemEntity) {
        ItemStack itemstack = pItemEntity.getItem();
        if (this.canHoldItem(itemstack)) {
            int count = itemstack.getCount();
            if (count > 1) {
                this.dropItemStack(itemstack.split(count - 1));
            }

            this.onItemPickup(pItemEntity);
            this.setItemSlot(EquipmentSlot.MAINHAND, itemstack.split(1));
            this.setGuaranteedDrop(EquipmentSlot.MAINHAND);
            this.take(pItemEntity, itemstack.getCount());
            pItemEntity.discard();
        }
    }

    private void dropItemStack(ItemStack pStack) {
        ItemEntity itementity = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), pStack);
        this.level().addFreshEntity(itementity);
    }

    // MOVEMENT

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new BetterWallClimberNavigation(this, level);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()) {
            this.setClimbing(this.horizontalCollision);
        }
    }

    @Override
    public boolean onClimbable() {
        return this.isClimbing();
    }

    public boolean isClimbing() {
        return (this.entityData.get(DATA_FLAGS_ID) & 1) != 0;
    }

    public void setClimbing(boolean pClimbing) {
        byte flag = this.entityData.get(DATA_FLAGS_ID);
        if (pClimbing) {
            flag = (byte)(flag | 1);
        } else {
            flag = (byte)(flag & -2);
        }

        this.entityData.set(DATA_FLAGS_ID, flag);
    }


    @Override
    public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource pSource) {
        return false;
    }

    @Override
    public boolean canBeLeashed() {
        return this.isTrusting();
    }

    /*@Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions size) {
        return size.height() * (this.isBaby() ? 0.6f : 0.7f);
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return super.getDimensions(pose).scale(1.0f, this.isBaby() ? 1.4f : 1.0f);
    }*/

    public Squirrel.Variant getVariant() {
        return Squirrel.Variant.byId(this.entityData.get(DATA_VARIANT));
    }

    private void setVariant(final Squirrel.Variant variant) {
        this.entityData.set(DATA_VARIANT, variant.getId());
    }

    // SOUNDS
    @Override
    protected SoundEvent getAmbientSound() {
        return ModSoundEvents.SQUIRREL_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource pDamageSource) {
        return ModSoundEvents.SQUIRREL_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSoundEvents.SQUIRREL_DEATH;
    }

    static class SquirrelSearchForSaplingsGoal extends Goal {
        private final Squirrel squirrel;

        public SquirrelSearchForSaplingsGoal(Squirrel squirrel) {
            this.setFlags(EnumSet.of(Flag.MOVE));
            this.squirrel = squirrel;
        }

        @Override
        public boolean canUse() {
            if (!squirrel.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty() || squirrel.isBaby() || !squirrel.isTrusting()) {
                return false;
            } else {
                List<ItemEntity> list = squirrel.level().getEntitiesOfClass(ItemEntity.class, squirrel.getBoundingBox().inflate(8.0D, 8.0D, 8.0D), itemEntity -> itemEntity.getItem().is(ItemTags.SAPLINGS));
                return !list.isEmpty() && squirrel.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty();
            }
        }

        @Override
        public void tick() {
            List<ItemEntity> list = squirrel.level().getEntitiesOfClass(ItemEntity.class, squirrel.getBoundingBox().inflate(8.0D, 8.0D, 8.0D), itemEntity -> itemEntity.getItem().is(ItemTags.SAPLINGS));
            ItemStack itemstack = squirrel.getItemBySlot(EquipmentSlot.MAINHAND);
            if (itemstack.isEmpty() && !list.isEmpty()) {
                squirrel.getNavigation().moveTo(list.get(0), 1.0F);
            }

        }

        @Override
        public void start() {
            List<ItemEntity> list = squirrel.level().getEntitiesOfClass(ItemEntity.class, squirrel.getBoundingBox().inflate(8.0D, 8.0D, 8.0D), itemEntity -> itemEntity.getItem().is(ItemTags.SAPLINGS));
            if (!list.isEmpty()) {
                squirrel.getNavigation().moveTo(list.get(0), 1.0F);
            }

        }
    }

    static class SquirrelPlantSaplingGoal extends MoveToBlockGoal {
        private final Squirrel squirrel;
        private boolean reachedTarget;

        public SquirrelPlantSaplingGoal(Squirrel squirrel, double pSpeedModifier, int pSearchRange, int pVerticalSearchRange) {
            super(squirrel, pSpeedModifier, pSearchRange, pVerticalSearchRange);
            this.squirrel = squirrel;
        }

        @Override
        public boolean canUse() {
            if (squirrel.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty() || squirrel.isBaby() || !squirrel.isTrusting()) {
                return false;
            } else {
                return super.canUse();
            }
        }

        @Override
        public void tick() {
            BlockPos blockpos = this.getMoveToTarget();
            if (!blockpos.closerToCenterThan(this.mob.position(), this.acceptedDistance())) {
                this.reachedTarget = false;
                ++this.tryTicks;
                if (this.shouldRecalculatePath()) {
                    this.mob.getNavigation().moveTo((double)((float)blockpos.getX()) + 0.5D, blockpos.getY(), (double)((float)blockpos.getZ()) + 0.5D, this.speedModifier);
                }
            } else {
                this.reachedTarget = true;
                --this.tryTicks;
            }

            if (reachedTarget && !squirrel.getMainHandItem().isEmpty()) {
                Level level = squirrel.level();
                if (level.getBlockState(blockPos).is(BlockTags.DIRT)) {
                    this.onReachedTarget(level);
                    reachedTarget = false;
                }
            }
        }

        @Override
        public double acceptedDistance() {
            return 1.5D;
        }

        @Override
        protected boolean isValidTarget(LevelReader level, BlockPos pos) {
            BlockState blockstate = level.getBlockState(pos);
            return blockstate.is(BlockTags.DIRT) && level.getBlockState(pos.above()).isAir();
        }

        protected void onReachedTarget(Level level) {
            if (squirrel.getMainHandItem().getItem() instanceof BlockItem item) {
                level.setBlockAndUpdate(blockPos.above(), item.getBlock().defaultBlockState());
                level.playSound(null, blockPos, SoundEvents.GRASS.placeSound().get(), SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.4F + 0.8F);
                squirrel.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            }
        }

        @Override
        protected boolean isReachedTarget() {
            return this.reachedTarget;
        }
    }
    
    public static enum Variant implements StringRepresentable {
        BROWN(0, "brown", true),
        RED(1, "red", true),
        GRAY(2, "gray", true),
        BLACK(3, "black", false);

        public static final Squirrel.Variant DEFAULT = BROWN;
        private static final IntFunction<Squirrel.Variant> BY_ID = ByIdMap.continuous(Squirrel.Variant::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        public static final StreamCodec<ByteBuf, Squirrel.Variant> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, Squirrel.Variant::getId);
        public static final Codec<Squirrel.Variant> CODEC = StringRepresentable.fromEnum(Squirrel.Variant::values);
        private final int id;
        private final String name;
        private final boolean common;

        private Variant(final int id, final String name, final boolean common) {
            this.id = id;
            this.name = name;
            this.common = common;
        }

        public int getId() {
            return this.id;
        }

        public String getName() {
            return this.name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }

        public static Squirrel.Variant byId(final int id) {
            return BY_ID.apply(id);
        }

        public static Squirrel.Variant getCommonSpawnVariant(final RandomSource random) {
            return getSpawnVariant(random, true);
        }

        public static Squirrel.Variant getRareSpawnVariant(final RandomSource random) {
            return getSpawnVariant(random, false);
        }

        private static Squirrel.Variant getSpawnVariant(final RandomSource random, final boolean common) {
            Squirrel.Variant[] validVariants = Arrays.stream(values()).filter(v -> v.common == common).toArray(Squirrel.Variant[]::new);
            return Util.getRandom(validVariants, random);
        }
    }
    
    public static class SquirrelGroupData extends AgeableMob.AgeableMobGroupData {
        public final Squirrel.Variant[] types;

        public SquirrelGroupData(final Squirrel.Variant... types) {
            super(false);
            this.types = types;
        }

        public Squirrel.Variant getVariant(final RandomSource random) {
            if (random.nextInt(100) <= 1) {
                return Squirrel.Variant.BLACK;
            }
            return this.types[random.nextInt(this.types.length)];
        }
    }
}