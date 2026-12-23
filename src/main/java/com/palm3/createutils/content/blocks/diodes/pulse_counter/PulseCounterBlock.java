package com.palm3.createutils.content.blocks.diodes.pulse_counter;

import com.mojang.serialization.MapCodec;
import com.palm3.createutils.foundation.blocks.diodes.BiInputDiodeBlock;
import com.palm3.createutils.foundation.blocks.diodes.CustomDiodeBlock;
import com.palm3.createutils.register.CUBlockEntities;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jetbrains.annotations.NotNull;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class PulseCounterBlock extends BiInputDiodeBlock implements IBE<PulseCounterBlockEntity> {

    public static final MapCodec<CustomDiodeBlock> CODEC = simpleCodec(PulseCounterBlock::new);

    public PulseCounterBlock(Properties properties) {
        super(properties);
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
