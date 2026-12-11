package samebutdifferent.ecologics.block;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SandcastleBlock extends HorizontalDirectionalBlock 
{
    private static final VoxelShape SHAPE = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 7.0D, 15.0D);
    public static final IntegerProperty HATCH = BlockStateProperties.HATCH;
    public static final IntegerProperty EGGS_INSIDE = IntegerProperty.create("eggs_inside", 0, 4);

    public SandcastleBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(EGGS_INSIDE, 0).setValue(HATCH, 0));
    }
    
    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext pContext) {
        return SHAPE;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.below()).is(Blocks.SAND);
    }

    @Override
    public BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        return direction == Direction.DOWN && !state.canSurvive(level, pos) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        this.destroySandcastle(level, state, pos, entity, 50);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, double pFallDistance) {
        this.destroySandcastle(level, state, pos, entity, 3);
    }

    private void destroySandcastle(Level level, BlockState state, BlockPos pos, Entity entity, int chance) {
        if (this.canBreakSandcastle(entity)) {
            if (!level.isClientSide() && level.getRandom().nextInt(chance) == 0) {
                level.playSound(null, pos, SoundEvents.SAND.fallSound().get(), SoundSource.BLOCKS, 1.0F, 1.0F);
                if (state.getValue(EGGS_INSIDE) > 0) {
                    if (((ServerLevel)level).getGameRules().get(GameRules.BLOCK_DROPS)) {
                        Block.dropResources(state, level, pos);
                    }
                    level.setBlockAndUpdate(pos, Blocks.TURTLE_EGG.defaultBlockState().setValue(TurtleEggBlock.EGGS, state.getValue(EGGS_INSIDE)).setValue(TurtleEggBlock.HATCH, state.getValue(HATCH)));
                } else {
                    level.destroyBlock(pos, true);
                }
            }
        }
    }

    private boolean canBreakSandcastle(Entity entity) {
        if (!(entity instanceof Turtle)) {
            if (!(entity instanceof LivingEntity)) {
                return false;
            } else {
                return entity instanceof Player;
            }
        } else {
            return false;
        }
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext pContext) {
        return this.defaultBlockState().setValue(FACING, pContext.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        pBuilder.add(FACING, EGGS_INSIDE, HATCH);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return state.getValue(EGGS_INSIDE) > 0;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource pRandom) {
        if (this.shouldUpdateHatchLevel(level)) {
            int hatch = state.getValue(HATCH);
            if (hatch < 2) {
                level.playSound(null, pos, SoundEvents.TURTLE_EGG_CRACK, SoundSource.BLOCKS, 0.7F, 0.9F + pRandom.nextFloat() * 0.2F);
                level.setBlock(pos, state.setValue(HATCH, hatch + 1), 2);
            } else {
                level.playSound(null, pos, SoundEvents.TURTLE_EGG_HATCH, SoundSource.BLOCKS, 0.7F, 0.9F + pRandom.nextFloat() * 0.2F);
                level.playSound(null, pos, SoundEvents.SAND.breakSound().get(), SoundSource.BLOCKS, 0.7F, 0.9F + pRandom.nextFloat() * 0.2F);
                level.removeBlock(pos, false);

                for(int i = 0; i < state.getValue(EGGS_INSIDE); ++i) {
                    level.levelEvent(2001, pos, Block.getId(state));
                    Turtle turtle = EntityTypes.TURTLE.create(level, EntitySpawnReason.BREEDING);
                    turtle.setAge(-24000);
                    turtle.setHomePos(pos);
                    turtle.snapTo((double)pos.getX() + 0.3D + (double)i * 0.2D, pos.getY(), (double)pos.getZ() + 0.3D, 0.0F, 0.0F);
                    level.addFreshEntity(turtle);
                }
            }
        }

    }

    private boolean shouldUpdateHatchLevel(Level level) {
        float time = level.getOverworldClockTime();
        if ((double)time < 0.69D && (double)time > 0.65D) {
            return true;
        } else {
            return level.getRandom().nextInt(2) == 0;
        }
    }

    @Override
    public void playerDestroy(ServerLevel level, ServerPlayer player, BlockPos pos, BlockState state, @Nullable BlockEntity pBlockEntity, ItemStack pTool) {
        super.playerDestroy(level, player, pos, state, pBlockEntity, pTool);
        if (state.getValue(EGGS_INSIDE) > 0) {
            level.setBlockAndUpdate(pos, Blocks.TURTLE_EGG.defaultBlockState().setValue(TurtleEggBlock.EGGS, state.getValue(EGGS_INSIDE)).setValue(TurtleEggBlock.HATCH, state.getValue(HATCH)));
        }
    }
}
