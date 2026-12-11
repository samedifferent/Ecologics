package samebutdifferent.ecologics.block.interaction;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import samebutdifferent.ecologics.block.MapleSapCauldronBlock;
import samebutdifferent.ecologics.registry.ModBlocks;
import samebutdifferent.ecologics.registry.ModItems;

public class GlassBottleSyrupDispenseItemBehaviour implements DispenseBehavior
{
    public static final GlassBottleSyrupDispenseItemBehaviour INSTANCE = new GlassBottleSyrupDispenseItemBehaviour();
    public static final MapCodec<GlassBottleSyrupDispenseItemBehaviour> MAP_CODEC = MapCodec.unit(INSTANCE);
    
    public GlassBottleSyrupDispenseItemBehaviour() {
        super();
    }
    
	@Override
	public MapCodec<? extends DispenseBehavior> codec() {
		return MAP_CODEC;
	}
    
    private DispenseBehavior.DispenseResult takeLiquid(BlockSource blockSource, ItemStack originalItemStack, ItemStack targetItemStack) {
        blockSource.level().gameEvent(null, GameEvent.FLUID_PICKUP, blockSource.pos());
        return DispenseBehavior.consumeWithRemainder(blockSource, originalItemStack, targetItemStack);
    }
    
    public DispenseResult execute(BlockSource blockSource, ItemStack stack) {
        ServerLevel level = blockSource.level();
        BlockPos pos = blockSource.pos().relative(blockSource.state().getValue(DispenserBlock.FACING));
        BlockState targetState = level.getBlockState(pos);
        if (targetState.is(ModBlocks.MAPLE_SAP_CAULDRON)) {
            if (targetState.getValue(MapleSapCauldronBlock.LEVEL) == 1) {
                level.setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState());
                return this.takeLiquid(blockSource, stack, new ItemStack(ModItems.MAPLE_SYRUP_BOTTLE));
            }
        }
        return GlassBottleSyrupDispenseItemBehaviour.INSTANCE.execute(blockSource, stack);
    }
}
