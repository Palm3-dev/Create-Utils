package com.palm3.createutils.content.blocks.emergency_lamp;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class EmergencyLampBlock extends Block implements IWrenchable {

    public static final IntegerProperty LIGHT_LEVEL = IntegerProperty.create("light_level", 0, 15);
    public static final DirectionProperty H_FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<AttachFace> ATTACH_FACE = BlockStateProperties.ATTACH_FACE;
    public static final EnumProperty<BlockAlignment> ALIGNMENT = EnumProperty.create("alignment", BlockAlignment.class);

    public static final VoxelShaper XZ_DOWN_SHAPER;
    public static final VoxelShaper XZ_CENTER_SHAPER;
    public static final VoxelShaper XZ_UP_SHAPER;
    public static final VoxelShaper Y_FLOOR_DOWN_SHAPER;
    public static final VoxelShaper Y_FLOOR_CENTER_SHAPER;
    public static final VoxelShaper Y_FLOOR_UP_SHAPER;
    public static final VoxelShaper Y_CEIL_DOWN_SHAPER;
    public static final VoxelShaper Y_CEIL_CENTER_SHAPER;
    public static final VoxelShaper Y_CEIL_UP_SHAPER;

    public EmergencyLampBlock(Properties properties) {
        super(properties.lightLevel(state -> state.getValue(LIGHT_LEVEL)));
        registerDefaultState(defaultBlockState()
                .setValue(LIGHT_LEVEL, 0)
                .setValue(H_FACING, Direction.NORTH)
                .setValue(ATTACH_FACE, AttachFace.WALL)
                .setValue(ALIGNMENT, BlockAlignment.CENTER)
        );
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIGHT_LEVEL, H_FACING, ATTACH_FACE, ALIGNMENT);
    }

    @Override
    protected @NotNull VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        AttachFace attachFace = state.getValue(ATTACH_FACE);
        if (attachFace == AttachFace.WALL)
            return switch (state.getValue(ALIGNMENT)) {
                case UP -> XZ_UP_SHAPER.get(state.getValue(H_FACING));
                case CENTER -> XZ_CENTER_SHAPER.get(state.getValue(H_FACING));
                case DOWN -> XZ_DOWN_SHAPER.get(state.getValue(H_FACING));
            };
        if (attachFace == AttachFace.FLOOR)
            return switch (state.getValue(ALIGNMENT)) {
                case UP -> Y_FLOOR_UP_SHAPER.get(state.getValue(H_FACING));
                case CENTER -> Y_FLOOR_CENTER_SHAPER.get(state.getValue(H_FACING));
                case DOWN -> Y_FLOOR_DOWN_SHAPER.get(state.getValue(H_FACING));
            };
        return switch (state.getValue(ALIGNMENT)) {
            case UP -> Y_CEIL_UP_SHAPER.get(state.getValue(H_FACING));
            case CENTER -> Y_CEIL_CENTER_SHAPER.get(state.getValue(H_FACING));
            case DOWN -> Y_CEIL_DOWN_SHAPER.get(state.getValue(H_FACING));
        };
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction hFacing = context.getHorizontalDirection().getOpposite();
        AttachFace attachFace;
        if (context.getClickedFace().getAxis() == Direction.Axis.Y) {
            attachFace = context.getNearestLookingVerticalDirection() == Direction.DOWN ? AttachFace.FLOOR : AttachFace.CEILING;
        } else {
            attachFace = AttachFace.WALL;
        }

        return defaultBlockState()
                .setValue(H_FACING, hFacing)
                .setValue(ATTACH_FACE, attachFace)
                .setValue(ALIGNMENT, BlockAlignment.getWithVec3(context));
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (!level.isClientSide) {
            int powerLevel = level.getBestNeighborSignal(pos);
            if (powerLevel != state.getValue(LIGHT_LEVEL))
                level.setBlockAndUpdate(pos, state.setValue(LIGHT_LEVEL, powerLevel));
        }
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (context.getClickedFace().getAxis() != Direction.Axis.Y) {
            level.setBlockAndUpdate(pos, state.cycle(ALIGNMENT));
            IWrenchable.playRotateSound(level, pos);
            return InteractionResult.SUCCESS;
        }
        return IWrenchable.super.onWrenched(state, context);
    }

    // Shapes init
    static {
        XZ_DOWN_SHAPER = VoxelShaper.forHorizontal(
                Block.box(0, 0, 13, 16, 8, 16),
                Direction.NORTH  // Default shape (above) facing
        );

        XZ_CENTER_SHAPER = VoxelShaper.forHorizontal(
                Block.box(0, 4, 13, 16, 12, 16),
                Direction.NORTH  // Default shape (above) facing
        );

        XZ_UP_SHAPER = VoxelShaper.forHorizontal(
                Block.box(0, 8, 13, 16, 16, 16),
                Direction.NORTH  // Default shape (above) facing
        );

        Y_FLOOR_DOWN_SHAPER = VoxelShaper.forHorizontal(
                Block.box(0, 0, 0, 16, 3, 8),
                Direction.NORTH  // Default shape (above) facing
        );

        Y_FLOOR_CENTER_SHAPER = VoxelShaper.forHorizontal(
                Block.box(0, 0, 4, 16, 3, 12),
                Direction.NORTH  // Default shape (above) facing
        );

        Y_FLOOR_UP_SHAPER = VoxelShaper.forHorizontal(
                Block.box(0, 0, 8, 16, 3, 16),
                Direction.NORTH  // Default shape (above) facing
        );

        Y_CEIL_CENTER_SHAPER = VoxelShaper.forHorizontal(
                Block.box(0, 13, 4, 16, 16, 12),
                Direction.NORTH  // Default shape (above) facing
        );

        Y_CEIL_DOWN_SHAPER = VoxelShaper.forHorizontal(
                Block.box(0, 13, 8, 16, 16, 16),
                Direction.NORTH  // Default shape (above) facing
        );

        Y_CEIL_UP_SHAPER = VoxelShaper.forHorizontal(
                Block.box(0, 13, 0, 16, 16, 8),
                Direction.NORTH  // Default shape (above) facing
        );
    }
}
