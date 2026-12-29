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

public class BiScrollValueBoxes {

    // Default rotation for both boxes
    protected static void rotate(BlockState state, PoseStack ms) {
        float yRot = AngleHelper.horizontalAngle(state.getValue(BlockStateProperties.HORIZONTAL_FACING));
        TransformStack.of(ms)
                .rotateYDegrees(yRot)
                .rotateXDegrees(90);
    }

    /// Considered looking the block from behind facing north.
    public static class Left extends ValueBoxTransform {
        @Override
        public Vec3 getLocalOffset(LevelAccessor level, BlockPos pos, BlockState state) {
            Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
            return switch (facing) {
                case NORTH -> VecHelper.voxelSpace(5, 2.6f, 8);
                case SOUTH -> VecHelper.voxelSpace(11, 2.6f, 8);
                case WEST -> VecHelper.voxelSpace(8, 2.6f, 11);
                case EAST -> VecHelper.voxelSpace(8, 2.6f, 5);
                default -> throw new IllegalStateException("Facing '" + facing + "' is not expected!");
            };
        }

        @Override
        public void rotate(LevelAccessor level, BlockPos pos, BlockState state, PoseStack ms) {
            BiScrollValueBoxes.rotate(state, ms);
        }

        @Override
        public int getOverrideColor() {
            return 0x592424;
        }
    }

    /// Considered looking the block from behind facing north.
    public static class Right extends ValueBoxTransform {
        @Override
        public Vec3 getLocalOffset(LevelAccessor level, BlockPos pos, BlockState state) {
            Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
            return switch (facing) {
                case SOUTH -> VecHelper.voxelSpace(5, 2.6f, 8);
                case NORTH -> VecHelper.voxelSpace(11, 2.6f, 8);
                case EAST -> VecHelper.voxelSpace(8, 2.6f, 11);
                case WEST -> VecHelper.voxelSpace(8, 2.6f, 5);
                default -> throw new IllegalStateException("Facing '" + facing + "' is not expected!");
            };
        }

        @Override
        public void rotate(LevelAccessor level, BlockPos pos, BlockState state, PoseStack ms) {
            BiScrollValueBoxes.rotate(state, ms);
        }
    }
}
