package samebutdifferent.ecologics.block;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import samebutdifferent.ecologics.registry.ModBlocks;

public class MossLayerBlock extends Block 
{
    public static final IntegerProperty LAYERS = BlockStateProperties.LAYERS;
    protected static final VoxelShape[] SHAPE_BY_LAYER = new VoxelShape[]{
        Shapes.empty(),
        Block.box(0.0, 0.0, 0.0, 16.0, 2.0, 16.0),
        Block.box(0.0, 0.0, 0.0, 16.0, 4.0, 16.0),
        Block.box(0.0, 0.0, 0.0, 16.0, 6.0, 16.0),
        Block.box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0),
        Block.box(0.0, 0.0, 0.0, 16.0, 10.0, 16.0),
        Block.box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0),
        Block.box(0.0, 0.0, 0.0, 16.0, 14.0, 16.0),
        Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0)
    };
    
    public MossLayerBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.getStateDefinition().any().setValue(LAYERS, Integer.valueOf(1)));
    }
    
    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType pathType) {
        switch (pathType) {
            case LAND:
                return state.getValue(LAYERS) < 5;
            case WATER:
                return false;
            case AIR:
                return false;
            default:
                return false;
        }
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
        return SHAPE_BY_LAYER[state.getValue(LAYERS)];
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
        return SHAPE_BY_LAYER[state.getValue(LAYERS) - 1];
    }

    @Override
    protected VoxelShape getBlockSupportShape(BlockState state, BlockGetter getter, BlockPos pos) {
        return SHAPE_BY_LAYER[state.getValue(LAYERS)];
    }

    @Override
    protected VoxelShape getVisualShape(BlockState state, BlockGetter getter, BlockPos pos, CollisionContext context) {
        return SHAPE_BY_LAYER[state.getValue(LAYERS)];
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState state) {
        return false;
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter getter, BlockPos pos) {
        return state.getValue(LAYERS) == 8 ? 0.2F : 1.0F;
    }

    @Override
    public InteractionResult useItemOn(ItemStack item, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (state.getValue(LAYERS) < 8 && isMatchingItem(item, state)) {
            return super.useItemOn(item, state, level, pos, player, hand, hit);
        }
        if ((state.getValue(LAYERS) > 1) && item.is(ItemTags.HOES) && (player.getInBlockState() != state)) {
            if (state.is(this) && !level.isClientSide()) {
                level.setBlockAndUpdate(pos, this.defaultBlockState().setValue(LAYERS, state.getValue(LAYERS) - 1));
                if (((ServerLevel)level).getGameRules().get(GameRules.BLOCK_DROPS).booleanValue()) {
                    Direction dir = hit.getDirection();
                    ItemEntity itementity = new ItemEntity(level, (double) pos.getX() + 0.5D + (double) dir.getStepX() * 0.65D, (double) pos.getY() + 0.1D, (double) pos.getZ() + 0.5D + (double) dir.getStepZ() * 0.65D, new ItemStack(state.getBlock() == ModBlocks.PALE_MOSS_LAYER ? Blocks.PALE_MOSS_CARPET.asItem() : Blocks.MOSS_CARPET.asItem()));
                    itementity.setDeltaMovement(0.05D * (double) dir.getStepX() + level.getRandom().nextDouble() * 0.02D, 0.05D, 0.05D * (double) dir.getStepZ() + level.getRandom().nextDouble() * 0.02D);
                    level.addFreshEntity(itementity);
                }
                if (!player.isCreative()) {
                    item.hurtAndBreak(1, player, hand);
                }
            }
            level.playSound(player, player.getX(), player.getY(), player.getZ(), SoundEvents.HOE_TILL, SoundSource.BLOCKS, 1.0F, 1.0F);
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(item, state, level, pos, player, hand, hit);
    }


    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState blockstate = context.getLevel().getBlockState(context.getClickedPos());
        if (isMatchingItem(context.getItemInHand(), blockstate)) {
            int layers = blockstate.getValue(LAYERS);
            if (layers + 1 < 8) {
                return blockstate.setValue(LAYERS, Integer.valueOf(Math.min(8, layers + 1)));
            }
            else {
                return blockstate.getBlock() == ModBlocks.PALE_MOSS_LAYER ? Blocks.PALE_MOSS_BLOCK.defaultBlockState() : Blocks.MOSS_BLOCK.defaultBlockState();
            }
        } else {
            return super.getStateForPlacement(context);
        }
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader reader, BlockPos pos) {
        return !reader.isEmptyBlock(pos.below());
    }

    @Override
    public BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        return !state.canSurvive(level, pos) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LAYERS);
    }

    @Override
    protected boolean canBeReplaced(BlockState $$0, BlockPlaceContext $$1) {
        int $$2 = $$0.getValue(LAYERS);
        if (!isMatchingItem($$1.getItemInHand(), $$0) || $$2 >= 8) {
            return $$2 == 1;
        } else {
            return $$1.replacingClickedOnBlock() ? $$1.getClickedFace() == Direction.UP : true;
        }
    }
    
   private static boolean isMatchingItem(ItemStack item, BlockState blockState) {
       if ((item.getItem() == Items.MOSS_CARPET || item.getItem() == ModBlocks.MOSS_LAYER.asItem()) && blockState.getBlock() == ModBlocks.MOSS_LAYER) {
           return true;
       }
       if ((item.getItem() == Items.PALE_MOSS_CARPET || item.getItem() == ModBlocks.PALE_MOSS_LAYER.asItem()) && blockState.getBlock() == ModBlocks.PALE_MOSS_LAYER) {
           return true;
       }
       return false;
   }
}
