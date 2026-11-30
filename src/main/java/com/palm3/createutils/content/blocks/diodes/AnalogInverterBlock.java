package com.palm3.createutils.content.blocks.diodes;

import com.mojang.serialization.MapCodec;
import com.palm3.createutils.foundation.blocks.diodes.AnalogMathLogic;
import com.palm3.createutils.foundation.blocks.diodes.CustomDiodeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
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
    protected int getOutputSignal(BlockState thisState, BlockPos thisPos, Level level) {
        return AnalogMathLogic.inverse(getInputSignal(level, thisState, thisPos));
    }
}
