package com.palm3.createutils.content.blocks.diodes.pulse_counter;

import com.mojang.serialization.MapCodec;
import com.palm3.createutils.foundation.blocks.diodes.BiInputDiodeBlock;
import com.palm3.createutils.foundation.blocks.diodes.CustomDiodeBlock;
import com.palm3.createutils.register.CUBlockEntities;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class PulseCounterBlock extends BiInputDiodeBlock implements IBE<PulseCounterBlockEntity> {

    public static final MapCodec<CustomDiodeBlock> CODEC = simpleCodec(PulseCounterBlock::new);

    public PulseCounterBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected int getOutputSignal(BlockState thisState, BlockPos thisPos, Level level) {
        BlockEntity be = level.getBlockEntity(thisPos);
        if (!(be instanceof PulseCounterBlockEntity pcbe))
            return 0;
        return pcbe.getOutPower();
    }

    @Override
    protected @NotNull MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public Class<PulseCounterBlockEntity> getBlockEntityClass() {
        return PulseCounterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PulseCounterBlockEntity> getBlockEntityType() {
        return CUBlockEntities.PULSE_COUNTER_BE.get();
    }
}
