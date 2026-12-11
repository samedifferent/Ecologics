package samebutdifferent.ecologics.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BrittleIceBlock;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

@Mixin(BrittleIceBlock.class)
public class BrittleIceBlockMixin extends IceBlock 
{
	// Dummy constructor
	public BrittleIceBlockMixin(Properties properties) {
		super(properties);
	}

	@Inject(method = "melt(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V", at = @At(value = "HEAD"), cancellable = true)
    private void melt(final BlockState state, final Level level, final BlockPos pos, CallbackInfo ci) {
		if (level.getBlockState(pos.below()).is(BlockTags.ICE_MELTS_WHEN_DESTROYED_ABOVE) || level.getFluidState(pos.below()).isSourceOfType(Fluids.WATER)) {
			level.destroyBlock(pos, false);
			super.melt(state, level, pos);
			ci.cancel();
		}
    }
	
    @Inject(method = "meltsInto()Lnet/minecraft/world/level/block/state/BlockState;", at = @At(value = "HEAD"), cancellable = true)
    private void meltsInto(CallbackInfoReturnable<BlockState> cir) {
        cir.setReturnValue(Blocks.WATER.defaultBlockState());
    }
}
