package com.palm3.createutils.content.blocks.diodes;

import com.mojang.serialization.MapCodec;
import com.palm3.createutils.foundation.blocks.SimpleDiodeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class AnalogInverterBlock extends SimpleDiodeBlock {

    public static final MapCodec<AnalogInverterBlock> CODEC = simpleCodec(AnalogInverterBlock::new);

    public AnalogInverterBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected @NotNull MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected int getOutputSignal(BlockState thisState, BlockPos thisPos, BlockGetter levelKinda) {
        return 15 - getCurrentPower(thisState);
    }
}
