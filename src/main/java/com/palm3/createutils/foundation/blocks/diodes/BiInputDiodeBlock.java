package com.palm3.createutils.foundation.blocks.diodes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public abstract class BiInputDiodeBlock extends CustomDiodeBlock{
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

    protected BiInputDiodeBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean canConnectRedstone(BlockState thisState, BlockGetter level, BlockPos thisPos, @Nullable Direction fromDirection) {
        return fromDirection != null && fromDirection != getOutputSide(thisState);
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

    @Override
    protected abstract int getOutputSignal(BlockState thisState, BlockPos thisPos, Level levelKinda);
}
