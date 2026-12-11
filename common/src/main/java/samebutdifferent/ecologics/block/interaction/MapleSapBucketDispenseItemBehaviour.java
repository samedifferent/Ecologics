package samebutdifferent.ecologics.block.interaction;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import samebutdifferent.ecologics.block.MapleSapCauldronBlock;
import samebutdifferent.ecologics.registry.ModBlocks;

public class MapleSapBucketDispenseItemBehaviour implements DispenseBehavior 
{
    public static final MapleSapBucketDispenseItemBehaviour INSTANCE = new MapleSapBucketDispenseItemBehaviour();
    public static final MapCodec<MapleSapBucketDispenseItemBehaviour> MAP_CODEC = MapCodec.unit(INSTANCE);
    
	@Override
	public MapCodec<? extends DispenseBehavior> codec() {
		return MAP_CODEC;
	}
	
    private DispenseBehavior.DispenseResult emptyLiquid(BlockSource blockSource, ItemStack originalItemStack, ItemStack targetItemStack) {
        blockSource.level().gameEvent(null, GameEvent.FLUID_PLACE, blockSource.pos());
        return DispenseBehavior.consumeWithRemainder(blockSource, originalItemStack, targetItemStack);
    }
    
    public DispenseBehavior.DispenseResult execute(BlockSource blockSource, ItemStack stack) {
        ServerLevel level = blockSource.level();
        BlockPos pos = blockSource.pos().relative(blockSource.state().getValue(DispenserBlock.FACING));
        BlockState targetState = level.getBlockState(pos);
        if (targetState.is(Blocks.CAULDRON)) {
            level.setBlockAndUpdate(pos, ModBlocks.MAPLE_SAP_CAULDRON.defaultBlockState().setValue(MapleSapCauldronBlock.LEVEL, 3));
            return this.emptyLiquid(blockSource, stack, new ItemStack(Items.BUCKET));
        }
        return DispenseBehavior.DispenseResult.success(stack);
    }


}
