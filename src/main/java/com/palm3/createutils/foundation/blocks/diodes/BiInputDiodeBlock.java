package com.palm3.createutils.foundation.blocks.diodes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public abstract class BiInputDiodeBlock extends CustomDiodeBlock {
    /*
        Block in-game representation (from above):

                           ↑
                         OUTPUT
                    ________________
                    |              |
                    |              |
        INPUT_LEFT  |   ↑ NORTH ↑  |  INPUT_RIGHT
                    |              |
                    |______________|
                           ↑
                         INPUT
                   (in normal diode)

         Code-wise, considering Direction enum:
         - The left input can be seen as INPUT.getClockwise()
         - The right input can be seen as OUTPUT.getClockwise()
     */

    public static final BooleanProperty HAS_LEFT_POWER =BooleanProperty.create("has_left_pwr");
    public static final BooleanProperty HAS_RIGHT_POWER =BooleanProperty.create("has_right_pwr");

    protected BiInputDiodeBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState()
                .setValue(HAS_LEFT_POWER, false)
                .setValue(HAS_RIGHT_POWER, false)
        );
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HAS_LEFT_POWER, HAS_RIGHT_POWER);
        super.createBlockStateDefinition(builder);
    }

    @Override
    @SuppressWarnings("null")
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState stateForPlacement = super.getStateForPlacement(context);
        if (stateForPlacement == null)
            return defaultBlockState();
        Direction hFacing = context.getHorizontalDirection();
        BlockPos clickedPos = context.getClickedPos();
        Level level = context.getLevel();
        Direction leftSide = hFacing.getCounterClockWise();
        Direction rightSide = hFacing.getClockWise();
        BlockPos leftPos = clickedPos.relative(leftSide);
        BlockPos rightPos = clickedPos.relative(rightSide);
        boolean hasLeft = level.getSignal(leftPos, leftSide) > 0;
        boolean hasRight = level.getSignal(rightPos, rightSide) > 0;
        return stateForPlacement
                .setValue(HAS_LEFT_POWER, hasLeft)
                .setValue(HAS_RIGHT_POWER, hasRight);
    }

    @Override
    public boolean canConnectRedstone(BlockState thisState, BlockGetter level, BlockPos thisPos, @Nullable Direction fromDirection) {
        return fromDirection != null && fromDirection != getOutputSide(thisState);
    }

    @Override
    protected void neighborChanged(BlockState thisState, Level level, BlockPos thisPos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(thisState, level, thisPos, block, fromPos, isMoving);
        boolean hasLeft = getLeftInputSignal(level, thisState, thisPos) > 0;
        boolean hasRight = getRightInputSignal(level, thisState, thisPos) > 0;
        if (thisState.getValue(HAS_LEFT_POWER) != hasLeft)
            level.setBlockAndUpdate(thisPos, thisState.setValue(HAS_LEFT_POWER, hasLeft));
        if (thisState.getValue(HAS_RIGHT_POWER) != hasRight)
            level.setBlockAndUpdate(thisPos, thisState.setValue(HAS_RIGHT_POWER, hasRight));
    }

    /**
     * @param level The level instance.
     * @param thisState The current state of this diode block.
     * @param thisPos The current world position of this block.
     * @return The input signal on the <b>left</b> of this diode block, considering the in game representation (see {@link BiInputDiodeBlock}).
     */
    public final int getLeftInputSignal(Level level, BlockState thisState, BlockPos thisPos) {
        Direction leftSide = getInputSide(thisState).getClockWise();
        BlockPos leftPos = thisPos.relative(leftSide);
        return level.getSignal(leftPos, leftSide);
    }

    /**
     * @param level The level instance.
     * @param thisState The current state of this diode block.
     * @param thisPos The current world position of this block.
     * @return The input signal on the <b>right</b> of this diode block, considering the in game representation (see {@link BiInputDiodeBlock}).
     */
    public final int getRightInputSignal(Level level, BlockState thisState, BlockPos thisPos) {
        Direction rightSide = getOutputSide(thisState).getClockWise();
        BlockPos rightPos = thisPos.relative(rightSide);
        return level.getSignal(rightPos, rightSide);
    }
}
