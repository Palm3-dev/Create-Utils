package com.palm3.createutils.content.blocks.diodes;

import com.mojang.serialization.MapCodec;
import com.palm3.createutils.foundation.blocks.diodes.AnalogMathLogic;
import com.palm3.createutils.foundation.blocks.diodes.CustomDiodeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.NotNull;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class AnalogInverterBlock extends CustomDiodeBlock {

    public static final MapCodec<AnalogInverterBlock> CODEC = simpleCodec(AnalogInverterBlock::new);

    public AnalogInverterBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected @NotNull MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction inputSide = context.getHorizontalDirection().getOpposite();
        BlockPos backPos = context.getClickedPos().relative(inputSide);
        int inputSignal = context.getLevel().getSignal(backPos, inputSide);
        BlockState stateForPlacement = super.getStateForPlacement(context);
        if (stateForPlacement != null)
            return stateForPlacement.setValue(OUTPUT_POWER, AnalogMathLogic.inverse(inputSignal));
        return null;
    }

    @Override
    protected void neighborChanged(BlockState thisState, Level level, BlockPos thisPos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(thisState, level, thisPos, block, fromPos, isMoving);
        if (!verifySurvive(thisState, level, thisPos))
            return;
        int newPower = AnalogMathLogic.inverse(getInputSignal(level, thisState, thisPos));
        if (thisState.getValue(OUTPUT_POWER) != newPower)
            level.setBlockAndUpdate(thisPos, thisState.setValue(OUTPUT_POWER, newPower));
    }
}
