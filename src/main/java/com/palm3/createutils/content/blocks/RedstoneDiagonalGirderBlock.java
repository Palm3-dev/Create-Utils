package com.palm3.createutils.content.blocks;

import com.google.common.collect.ImmutableList;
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
        RedstoneSides rdstSides = RedstoneSides.getRedstoneSides(thisState, thisPos, level);

        // If unpowered, check if block has powered sides and update accordingly.
        if (thisState.getValue(OUT_POWER) == 0) {
            for (RedstoneSides.Side possibleInputSide : rdstSides.asList()) {
                if (possibleInputSide.power() > 0) {
                    level.setBlockAndUpdate(thisPos, thisState
                            .setValue(OUT_POWER, possibleInputSide.power())
                            .setValue(OUTPUT_SIDE, rdstSides.getOther(possibleInputSide).side())
                    );
                    break;
                }
            }
            return;
        }

        // If now powered, check if input side is unpowered
        Direction inputSide = rdstSides.getOther(thisState.getValue(OUTPUT_SIDE)).side();
        if (getInputSignalOn(inputSide, thisPos, level) == 0) {
            level.setBlockAndUpdate(thisPos, thisState.setValue(OUT_POWER, 0));
        }
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        if (direction.getOpposite() == state.getValue(OUTPUT_SIDE))
            return state.getValue(OUT_POWER);
        return 0;
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return getSignal(state, level, pos, direction);
    }

    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        level.neighborChanged(pos, this, pos);  // Update on place
    }

    protected record RedstoneSides(Side horizontalSide, Side verticalSide) {
        protected record Side(Direction side, int power) {
            public boolean isPowered() {
                return power > 0;
            }

            @Override
            public boolean equals(Object side) {
                if (!(side instanceof Side(Direction side1, int power1)))
                    return false;
                return this.side == side1 && this.power == power1;
            }

            @Override
            public @NotNull String toString() {
                return "Side[Direction " + side.toString() + ", Power " + power + "]";
            }
        }

        public Side getOther(Side otherSide) {
            if (otherSide.equals(horizontalSide))
                return verticalSide;
            if (otherSide.equals(verticalSide))
                return horizontalSide;
            throw new IllegalArgumentException("The given side " + otherSide + " is not contained in RedstoneSides[" + horizontalSide.toString() + ", " + verticalSide.toString() + "]!");
        }

        public Side getOther(Direction otherSide) {
            if (otherSide == horizontalSide.side())
                return verticalSide;
            if (otherSide == verticalSide.side())
                return horizontalSide;
            throw new IllegalArgumentException("The given side " + otherSide + " is not contained in RedstoneSides[" + horizontalSide + ", " + verticalSide + "]!");
        }

        public ImmutableList<Side> asList() {
            return ImmutableList.of(horizontalSide, verticalSide);
        }

        public static RedstoneSides getRedstoneSides(BlockState state, BlockPos pos, Level level) {
            if (!(state.getBlock() instanceof RedstoneDiagonalGirderBlock block))
                throw new IllegalArgumentException("Cannot get redstone sides on a block that isn't DiagonalRedstoneGirderBlock!");
            Direction horizontalSide = state.getValue(H_FACING);
            int hPower = block.getInputSignalOn(horizontalSide, pos, level);
            Direction verticalSide = state.getValue(FACING_UP) ? Direction.UP : Direction.DOWN;
            int vPower = block.getInputSignalOn(verticalSide, pos, level);
            return new RedstoneSides(new Side(horizontalSide, hPower), new Side(verticalSide, vPower));
        }
    }
}
