package com.palm3.createutils.content.blocks.adjustable_speed_controller.compact;

import com.palm3.createutils.register.CUBlockEntities;
import com.simibubi.create.content.kinetics.transmission.GearshiftBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class CompAdjSpeedControllerBlock extends GearshiftBlock {

    public static final IntegerProperty POWER = BlockStateProperties.POWER;

    public CompAdjSpeedControllerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(POWER, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(POWER));
    }

    @Override
    public @NotNull BlockState getStateForPlacement(BlockPlaceContext context) {
        return super.getStateForPlacement(context).setValue(POWER, context.getLevel().getBestNeighborSignal(context.getClickedPos()));
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block blockIn, BlockPos fromPos, boolean isMoving) {
        onNeighborChanged(state, level, pos, false);
    }

    public void onNeighborChanged(BlockState state, Level level, BlockPos pos, boolean scrollUpdate) {
        if (level.isClientSide)
            return;
        int power = level.getBestNeighborSignal(pos);
        if (state.getValue(POWER) != power || scrollUpdate) {
            detachKinetics(level, pos, true);
            level.setBlock(pos, state.setValue(POWER, power), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public boolean canConnectRedstone(BlockState state, BlockGetter level, BlockPos pos, @Nullable Direction fromDirection) {
        if (fromDirection == null)
            return false;  // Fallback
        return fromDirection.getAxis() != state.getValue(AXIS);
    }

    @Override
    public BlockEntityType<? extends CompAdjSpeedControllerBlockEntity> getBlockEntityType() {
        return CUBlockEntities.ADJ_SPEED_CONTROLLER_BE_COMPACT.get();
    }
}
