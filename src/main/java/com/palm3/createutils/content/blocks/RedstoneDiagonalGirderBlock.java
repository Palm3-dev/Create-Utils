package com.palm3.createutils.content.blocks;

import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.List;
import java.util.Objects;

/*
    Parts of this code come from Create: Design 'n' Decor by LopyLuna, DrMango14 and the rest of the mod team.
    GitHub: https://github.com/DrMango14/Create-Design-n-Decor
 */

@ParametersAreNonnullByDefault
public class RedstoneDiagonalGirderBlock extends Block implements SimpleWaterloggedBlock, IWrenchable {

    public static final DirectionProperty H_FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final BooleanProperty FACING_UP = BooleanProperty.create("facing_up");
    public static final IntegerProperty OUT_POWER = IntegerProperty.create("out_power", 0, 15);
    public static final DirectionProperty OUTPUT_SIDE = DirectionProperty.create("output_side");

    public static final VoxelShape SHAPE_EAST = Shapes.or(Block.box(11, 3, 3, 16, 13, 13), Block.box(3, 0, 3, 13, 5, 13), Block.box(4, 5, 4, 11, 12, 12));
    public static final VoxelShape SHAPE_WEST = Shapes.or(Block.box(0, 3, 3, 5, 13, 13), Block.box(3, 0, 3, 13, 5, 13), Block.box(5, 5, 4, 12, 12, 12));
    public static final VoxelShape SHAPE_NORTH = Shapes.or(Block.box(3, 3, 0, 13, 13, 5 ), Block.box(3, 0, 3, 13, 5, 13 ), Block.box(4, 5, 5, 12, 12, 12));
    public static final VoxelShape SHAPE_SOUTH = Shapes.or(Block.box(3, 3, 11, 13, 13, 16), Block.box(3, 0, 3, 13, 5, 13), Block.box(4, 5, 4, 12, 12, 11));
    public static final VoxelShape SHAPE_UP_EAST = Shapes.or(Block.box(11, 3, 3, 16, 13, 13), Block.box(3, 11, 3, 13, 16, 13), Block.box(4, 4, 4, 11, 11, 12));
    public static final VoxelShape SHAPE_UP_WEST = Shapes.or(Block.box(0, 3, 3, 5, 13, 13), Block.box(3, 11, 3, 13, 16, 13), Block.box(5, 4, 4, 12, 11, 12));
    public static final VoxelShape SHAPE_UP_NORTH = Shapes.or(Block.box(3, 3, 0, 13, 13, 5), Block.box(3, 11, 3, 13, 16, 13), Block.box(4, 4, 5, 12, 11, 12));
    public static final VoxelShape SHAPE_UP_SOUTH = Shapes.or(Block.box(3, 3, 11, 13, 13, 16), Block.box(3, 11, 3, 13, 16, 13), Block.box(4, 4, 4, 12, 11, 11));

    public RedstoneDiagonalGirderBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState()
                .setValue(H_FACING, Direction.NORTH)
                .setValue(FACING_UP, false)
                .setValue(WATERLOGGED, false)
                .setValue(OUT_POWER, 0)
                .setValue(OUTPUT_SIDE, Direction.DOWN)
        );
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WATERLOGGED, H_FACING, FACING_UP, OUT_POWER, OUTPUT_SIDE);
    }

    @Override
    public @NotNull FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public @NotNull VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (!state.getValue(FACING_UP)) {
            return switch (state.getValue(H_FACING)) {
                case NORTH, UP, DOWN -> SHAPE_NORTH;
                case SOUTH -> SHAPE_SOUTH;
                case EAST -> SHAPE_EAST;
                case WEST -> SHAPE_WEST;
            };
        } else {
            return switch (state.getValue(H_FACING)) {
                case NORTH, UP, DOWN -> SHAPE_UP_NORTH;
                case SOUTH -> SHAPE_UP_SOUTH;
                case EAST -> SHAPE_UP_EAST;
                case WEST -> SHAPE_UP_WEST;
            };
        }
    }

    @Override
    protected @NotNull BlockState rotate(BlockState state, Rotation rot) {
        return state.setValue(H_FACING, rot.rotate(state.getValue(H_FACING)));
    }

    @Override
    protected @NotNull BlockState mirror(BlockState state, Mirror mirror) {
        return rotate(state, mirror.getRotation(state.getValue(H_FACING)));
    }

    @Override
    public InteractionResult onWrenched(BlockState state, UseOnContext context) {
        InteractionResult onWrenched = IWrenchable.super.onWrenched(state, context);
        if (!onWrenched.consumesAction())
            return onWrenched;
        var pos = context.getClickedPos();
        var level = context.getLevel();
        Direction face = context.getClickedFace();
        // Why you didn't add this guys?
        if (face == Direction.UP || face == Direction.DOWN) {
            level.setBlock(pos, state.setValue(H_FACING, state.getValue(H_FACING).getClockWise()),2);
            return onWrenched;
        }

        level.setBlock(pos,state.setValue(FACING_UP,!state.getValue(FACING_UP)),2);
        AllSoundEvents.WRENCH_ROTATE.playOnServer(level, pos, 1, level.random.nextFloat() + .5f);
        return onWrenched;
    }

    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluidstate = context.getLevel().getFluidState(context.getClickedPos());
        boolean flag = fluidstate.getType() == Fluids.WATER;
        Direction facing = Objects.requireNonNull(context.getPlayer()).getDirection();
        Direction clickedFace = context.getClickedFace();

        if (context.getPlayer() != null && context.getPlayer().isShiftKeyDown()) {
            if (clickedFace == Direction.DOWN)
                return defaultBlockState().setValue(H_FACING, facing.getOpposite()).setValue(FACING_UP,true).setValue(WATERLOGGED, flag);
            else return defaultBlockState().setValue(H_FACING, facing.getOpposite()).setValue(FACING_UP,false).setValue(WATERLOGGED, flag);
        }
        if (clickedFace == Direction.DOWN)
            return defaultBlockState().setValue(H_FACING, facing).setValue(FACING_UP,true).setValue(WATERLOGGED, flag);
        return defaultBlockState().setValue(H_FACING, facing).setValue(FACING_UP,false).setValue(WATERLOGGED, flag);
    }

    // Returns input signal on given side.
    protected int getInputSignalOn(Direction possibleInputSide, BlockPos thisPos, LevelAccessor level) {
        BlockPos relative = thisPos.relative(possibleInputSide);
        int signal = level.getSignal(relative, possibleInputSide);
        int directSignal = level.getDirectSignal(relative, possibleInputSide);
        return Math.max(signal, directSignal);
    }

    @Override
    public @NotNull BlockState updateShape(BlockState state, Direction direction, BlockState blockState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED))
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        return super.updateShape(state, direction, blockState, level, pos, neighborPos);
    }

    @Override
    protected void neighborChanged(BlockState thisState, Level level, BlockPos thisPos, Block block, BlockPos fromPos, boolean isMoving) {
        RedstoneSides rdstSides = RedstoneSides.getRedstoneSides(thisState);
        boolean foundPoweredInput = false;
        for (Direction possibleInput : List.of(rdstSides.horizontalSide(), rdstSides.verticalSide())) {
            int inputSignal = getInputSignalOn(possibleInput, thisPos, level);
            if (inputSignal > 0) {
                level.setBlock(
                        thisPos,
                        thisState.setValue(OUTPUT_SIDE, rdstSides.getOther(possibleInput))
                                .setValue(OUT_POWER, inputSignal),
                        3
                );
                foundPoweredInput = true;
                break;
            }
        }

        if (!foundPoweredInput) {
            // Set unpowered
            level.setBlock(
                    thisPos,
                    thisState.setValue(OUT_POWER, 0),
                    3
            );
        }
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        if (direction == state.getValue(OUTPUT_SIDE).getOpposite())
            return state.getValue(OUT_POWER);
        return 0;
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return getSignal(state, level, pos, direction);
    }

    protected record RedstoneSides(Direction horizontalSide, Direction verticalSide) {
        public Direction getOther(Direction sideX) {
            if (sideX == horizontalSide)
                return verticalSide;
            if (sideX == verticalSide)
                return horizontalSide;
            throw new IllegalArgumentException("The given side " + sideX + " is not contained in RedstoneSides[" + horizontalSide + ", " + verticalSide + "]!");
        }

        public static RedstoneSides getRedstoneSides(BlockState thisState) {
            return new RedstoneSides(thisState.getValue(H_FACING), thisState.getValue(FACING_UP) ? Direction.UP : Direction.DOWN);
        }
    }

    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        level.neighborChanged(pos, this, pos);  // Update on place
    }
}
