package com.palm3.createutils.foundation.blocks.diodes;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SupportType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.EnumSet;

@ParametersAreNonnullByDefault
public abstract class CustomDiodeBlock extends HorizontalDirectionalBlock implements IWrenchable {

    public static final IntegerProperty OUTPUT_POWER = BlockStateProperties.POWER;
    public static final DirectionProperty H_FACING = HorizontalDirectionalBlock.FACING;
    public static final VoxelShape SHAPE = Block.box(0.0f, 0.0f, 0.0f, 16.0f, 2.0f, 16.0f);

    protected CustomDiodeBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState()
                .setValue(OUTPUT_POWER, 0)
                .setValue(H_FACING, Direction.NORTH)
        );
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(H_FACING, OUTPUT_POWER);
    }

    @Override
    protected @NotNull VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(H_FACING, context.getHorizontalDirection());
    }

    @Override
    protected boolean canSurvive(BlockState thisState, LevelReader level, BlockPos thisPos) {
        BlockPos posBelow = thisPos.below();
        BlockState stateBelow = level.getBlockState(posBelow);
        return stateBelow.isFaceSturdy(level, posBelow, Direction.UP, SupportType.RIGID);
    }

    /**
     * Checks if the diode block can sit on top of below block. Breaks diode if not.
     * @param thisState The current block state of this block.
     * @param level The level instance.
     * @param thisPos The current position in world of this block.
     * @return {@code true} if the block can survive, {@code false} otherwise.
     */
    protected final boolean verifySurvive(BlockState thisState, Level level, BlockPos thisPos) {
        if (!thisState.canSurvive(level, thisPos)) {
            BlockEntity thisBE = thisState.hasBlockEntity() ? level.getBlockEntity(thisPos) : null;
            dropResources(thisState, level, thisPos, thisBE);
            level.removeBlock(thisPos, false);

            for(Direction direction : Direction.values()) {
                level.updateNeighborsAt(thisPos.relative(direction), this);
            }
            return false;
        }
        return true;
    }

    @Override
    public boolean canConnectRedstone(BlockState thisState, BlockGetter level, BlockPos thisPos, @Nullable Direction fromDirection) {
        Direction.Axis axis = thisState.getValue(H_FACING).getAxis();
        return switch (fromDirection) {
            case null -> false;  // Fallback
            case UP, DOWN -> false; // Never from UP/DOWN.
            case NORTH, SOUTH -> axis == Direction.Axis.Z;
            case EAST, WEST -> axis == Direction.Axis.X;
        };
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    /**
     * @param thisState This block (diode) current state.
     * @return The input side of this block (the rear of this block).
     */
    protected final Direction getInputSide(BlockState thisState) {
        return thisState.getValue(H_FACING).getOpposite();
    }

    /**
     * @param thisState This block (diode) current state.
     * @return The output side of this block (the front of this block).
     */
    protected final Direction getOutputSide(BlockState thisState) {
        return thisState.getValue(H_FACING);
    }

    /**
     * @param level The level instance.
     * @param thisState This block (diode) state.
     * @param thisPos This block (diode) position in world.
     * @return The input signal level on this diode block, on the opposite side to {@link #H_FACING} (the rear of the block).
     */
    public final int getInputSignal(Level level, BlockState thisState, BlockPos thisPos) {
        Direction inputSide = getInputSide(thisState);
        BlockPos backPos = thisPos.relative(inputSide);
        return level.getSignal(backPos, inputSide);
    }

    /**
     * <b>This may get {@link Override}</b>
     * <br>
     * This method may be overridden to return custom output values.
     * @param thisState The current diode block state.
     * @param thisPos The current world position of this diode.
     * @param level Instance of level.
     * @return The signal that this diode <b>should</b> output on the facing direction.
     * To externally update the power level, send an update to this block via {@link Level#neighborChanged(BlockPos, Block, BlockPos)}.
     */
    protected int getOutputSignal(BlockState thisState, BlockPos thisPos, Level level) {
        return getInputSignal(level, thisState, thisPos);
    }

    /**
     * @param thisState The current diode block state.
     * @return The current output power of the diode.
     */
    public final int getCurrentOutputSignal(BlockState thisState) {
        return thisState.getValue(OUTPUT_POWER);
    }

    /**
     * Updates the diode power.
     * Sets {@link #OUTPUT_POWER} to the value returned by {@link #getOutputSignal(BlockState, BlockPos, Level)}
     * if they are different. Called in {@link #neighborChanged(BlockState, Level, BlockPos, Block, BlockPos, boolean)}.
     * @param thisState The current diode state.
     * @param level The level instance.
     * @param thisPos The current diode world position.
     * @param flags The flags for world block changes, see {@link Block} for the list.
     */
    protected void updatePower(BlockState thisState, Level level, BlockPos thisPos, int flags) {
        int targetOutPower = getOutputSignal(thisState, thisPos, level);
        if (thisState.getValue(OUTPUT_POWER) != targetOutPower) {
            level.setBlock(
                    thisPos,
                    thisState.setValue(OUTPUT_POWER, targetOutPower),
                    flags
            );
        }
    }

    @Override
    protected int getSignal(BlockState thisState, BlockGetter levelKinda, BlockPos thisPos, Direction fromDir) {
        Direction outputSide = getOutputSide(thisState);
        return fromDir == outputSide.getOpposite() ? thisState.getValue(OUTPUT_POWER) : 0;
    }

    @Override
    protected int getDirectSignal(BlockState thisState, BlockGetter levelKinda, BlockPos thisPos, Direction fromDir) {
        return thisState.getSignal(levelKinda, thisPos, fromDir);
    }

    @Override
    protected void neighborChanged(BlockState thisState, Level level, BlockPos thisPos, Block block, BlockPos fromPos, boolean isMoving) {
        if (!verifySurvive(thisState, level, thisPos))
            return;
        updatePower(thisState, level, thisPos, Block.UPDATE_ALL);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
        this.updatePower(state, level, pos, Block.UPDATE_CLIENTS);
        this.updateNeighborsInFront(level, pos, state);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!isMoving && !state.is(newState.getBlock())) {
            super.onRemove(state, level, pos, newState, isMoving);
            this.updateNeighborsInFront(level, pos, state);
        }

    }

    protected void updateNeighborsInFront(Level level, BlockPos thisPos, BlockState thisState) {
        Direction outputSide = getOutputSide(thisState);
        BlockPos frontPos = thisPos.relative(outputSide);
        if (!EventHooks.onNeighborNotify(level, thisPos, level.getBlockState(thisPos), EnumSet.of(outputSide), false).isCanceled()) {
            level.neighborChanged(frontPos, this, thisPos);
            level.updateNeighborsAtExceptFromFacing(frontPos, this, getInputSide(thisState));
        }
    }
}
