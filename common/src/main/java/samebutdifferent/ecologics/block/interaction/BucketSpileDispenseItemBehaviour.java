package samebutdifferent.ecologics.block.interaction;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.EmptyBucketDispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import samebutdifferent.ecologics.block.SpileBlock;
import samebutdifferent.ecologics.registry.ModBlocks;
import samebutdifferent.ecologics.registry.ModItems;

public class BucketSpileDispenseItemBehaviour implements DispenseBehavior
{
    public static final BucketSpileDispenseItemBehaviour INSTANCE = new BucketSpileDispenseItemBehaviour();
    public static final MapCodec<BucketSpileDispenseItemBehaviour> MAP_CODEC = MapCodec.unit(INSTANCE);
    
    public BucketSpileDispenseItemBehaviour() {
    	super();
    }
    
	@Override
	public MapCodec<? extends DispenseBehavior> codec() {
		return MAP_CODEC;
	}
    
    @Override
    public DispenseBehavior.DispenseResult execute(BlockSource blockSource, ItemStack stack) {
        ServerLevel level = blockSource.level();
        Direction facing = blockSource.state().getValue(DispenserBlock.FACING);
        BlockPos targetPos = blockSource.pos().relative(facing);
        BlockState targetState = level.getBlockState(targetPos);

        if (targetState.getBlock() instanceof SpileBlock) {
            boolean hasBucketOnSpile = targetState.hasProperty(SpileBlock.HAS_BUCKET) && targetState.getValue(SpileBlock.HAS_BUCKET);
            int fullness = targetState.hasProperty(SpileBlock.FULLNESS) ? targetState.getValue(SpileBlock.FULLNESS) : 0;
            if (stack.is(Items.BUCKET) && hasBucketOnSpile && fullness >= 3) {
                ItemStack rewardItem = tryExtractSpileBucket(blockSource, level, targetPos, true);
                stack.shrink(1);
                if (stack.isEmpty()) {
                    return DispenseBehavior.DispenseResult.success(rewardItem);
                }
                else {
                    DispenserBlockEntity dispenser = blockSource.blockEntity();
                    ItemStack remaining = dispenser.insertItem(rewardItem);
                    if (!remaining.isEmpty()) {
                        DispenseBehavior.dispense(null, blockSource, remaining);
                    }
                    return DispenseBehavior.DispenseResult.success(stack);
                }
            }
            if (stack.is(Items.BUCKET) && !hasBucketOnSpile) {
                boolean placed = tryPlaceSpileBucket(blockSource, level, targetPos);
                if (placed) {
                    stack.shrink(1);
                }
                return DispenseBehavior.DispenseResult.success(stack);
            }
        }
        return EmptyBucketDispenseBehavior.INSTANCE.execute(blockSource, stack);
    }
    
    private static ItemStack tryExtractSpileBucket(BlockSource blockSource, ServerLevel level, BlockPos pos, boolean chainedSwap) {
        BlockState blockState = level.getBlockState(pos);
        if (blockState.is(ModBlocks.SPILE)) {
            boolean hasBucket = blockState.getValue(SpileBlock.HAS_BUCKET);
            if (hasBucket) {
                boolean isFull = blockState.getValue(SpileBlock.FULLNESS) >= 3;
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                BlockState newState = blockState.setValue(SpileBlock.FULLNESS, 0);
                if (!chainedSwap) {
                    newState = newState.setValue(SpileBlock.HAS_BUCKET, false);
                }
                level.setBlockAndUpdate(pos, newState);
                level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);
                return isFull ? new ItemStack(ModItems.MAPLE_SAP_BUCKET) : new ItemStack(Items.BUCKET);
            }
        }
        return ItemStack.EMPTY;
    }
    
    private static boolean tryPlaceSpileBucket(BlockSource blockSource, ServerLevel level, BlockPos pos) {
        BlockState blockState = level.getBlockState(pos);
        if (blockState.is(ModBlocks.SPILE)) {
            boolean hasBucket = blockState.getValue(SpileBlock.HAS_BUCKET);
            if (!hasBucket) {
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.setBlockAndUpdate(pos, blockState.setValue(SpileBlock.HAS_BUCKET, true));
                level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);
                return true;
            }
        }
        return false;
    }
}
