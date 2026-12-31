package com.palm3.createutils.foundation.block_entities.diodes;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

@SuppressWarnings("DuplicatedCode")
public class BiScrollDiodeValueBoxes {

    // Default rotation for both boxes
    protected static void rotate(BlockState state, PoseStack ms) {
        float yRot = AngleHelper.horizontalAngle(state.getValue(BlockStateProperties.HORIZONTAL_FACING));
        TransformStack.of(ms)
                .rotateYDegrees(yRot)
                .rotateXDegrees(90);
    }

    public static class Left extends ValueBoxTransform {
        public final float x;

        /**
         * The left value box, looking the block from behind, against the facing direction
         * (alongside output signal direction).
         * @param x The eventual X offset for the slot. Default is 5.
         */
        public Left(float... x) {
            float xVal = x.length == 0 ? 5 : x[0];
            this.x = Math.clamp(xVal, 0, 16);
        }

        /**
         * The left value box, looking the block from behind, against the facing direction
         * (alongside output signal direction).
         * @param small If the value box is a small or normal one.
         *              Small has X offset 5.75 (nearer to the center),
         *              normal has offset 5.
         */
        public Left(boolean small) {
            this(small ? 5.75f : 5);
        }

        @Override
        public Vec3 getLocalOffset(LevelAccessor level, BlockPos pos, BlockState state) {
            Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
            return switch (facing) {
                case NORTH -> VecHelper.voxelSpace(x, 2.6f, 8);
                case SOUTH -> VecHelper.voxelSpace(16 - x, 2.6f, 8);
                case WEST -> VecHelper.voxelSpace(8, 2.6f, 16 - x);
                case EAST -> VecHelper.voxelSpace(8, 2.6f, x);
                default -> throw new IllegalStateException("Facing '" + facing + "' is not expected!");
            };
        }

        @Override
        public void rotate(LevelAccessor level, BlockPos pos, BlockState state, PoseStack ms) {
            BiScrollDiodeValueBoxes.rotate(state, ms);
        }

        @Override
        public int getOverrideColor() {
            return 0x592424;
        }
    }

    public static class Right extends ValueBoxTransform {
        public final float x;

        /**
         * The right value box, looking the block from behind, against the facing direction
         * (alongside output signal direction).
         * @param x The eventual X offset for the slot. Default is 5.
         */
        public Right(float... x) {
            float xVal = x.length == 0 ? 5 : x[0];
            this.x = Math.clamp(xVal, 0, 16);
        }

        /**
         * The right value box, looking the block from behind, against the facing direction
         * (alongside output signal direction).
         * @param small If the value box is a small or normal one.
         *              Small has X offset 5.75 (nearer to the center),
         *              normal has offset 5.
         */
        public Right(boolean small) {
            this(small ? 5.75f : 5);
        }

        @Override
        public Vec3 getLocalOffset(LevelAccessor level, BlockPos pos, BlockState state) {
            Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
            return switch (facing) {
                case SOUTH -> VecHelper.voxelSpace(x, 2.6f, 8);
                case NORTH -> VecHelper.voxelSpace(16 - x, 2.6f, 8);
                case EAST -> VecHelper.voxelSpace(8, 2.6f, 16 - x);
                case WEST -> VecHelper.voxelSpace(8, 2.6f, x);
                default -> throw new IllegalStateException("Facing '" + facing + "' is not expected!");
            };
        }

        @Override
        public void rotate(LevelAccessor level, BlockPos pos, BlockState state, PoseStack ms) {
            BiScrollDiodeValueBoxes.rotate(state, ms);
        }
    }
}
