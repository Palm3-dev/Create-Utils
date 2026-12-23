package com.palm3.createutils.content.blocks.diodes;

import com.mojang.serialization.MapCodec;
import com.palm3.createutils.foundation.blocks.diodes.AnalogMathLogic;
import com.palm3.createutils.foundation.blocks.diodes.CustomDiodeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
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
    protected void neighborChanged(BlockState thisState, Level level, BlockPos thisPos, Block block, BlockPos fromPos, boolean isMoving) {
        if (!verifySurvive(thisState, level, thisPos))
            return;
        int newPower = AnalogMathLogic.inverse(getInputSignal(level, thisState, thisPos));
        if (thisState.getValue(OUTPUT_POWER) != newPower)
            level.setBlockAndUpdate(thisPos, thisState.setValue(OUTPUT_POWER, newPower));
    }
}
