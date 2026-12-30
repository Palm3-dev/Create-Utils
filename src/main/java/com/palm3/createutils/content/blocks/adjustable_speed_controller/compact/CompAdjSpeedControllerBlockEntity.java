package com.palm3.createutils.content.blocks.adjustable_speed_controller.compact;

import com.simibubi.create.content.contraptions.bearing.WindmillBearingBlockEntity;
import com.simibubi.create.content.kinetics.base.AbstractEncasedShaftBlock;
import com.simibubi.create.content.kinetics.transmission.GearshiftBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollOptionBehaviour;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class CompAdjSpeedControllerBlockEntity extends GearshiftBlockEntity {

    private ScrollOptionBehaviour<WindmillBearingBlockEntity.RotationDirection> rotationDirection;

    public CompAdjSpeedControllerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        rotationDirection = new ScrollOptionBehaviour<>(
                WindmillBearingBlockEntity.RotationDirection.class,
                Component.translatable("block.create_utils.adjustable_speed_controllers.output_rotation_direction"),
                this,
                new ValueBox()
        );
        rotationDirection.withCallback(i -> {
            if (level == null)
                return;
            BlockState state = getBlockState();
            ((CompAdjSpeedControllerBlock) state.getBlock()).onNeighborChanged(state, level, getBlockPos(), true);
        });
        behaviours.add(rotationDirection);
    }

    @Override
    public float getRotationSpeedModifier(Direction face) {
        if (hasSource()) {
            if (face != getSourceFacing())
                return calcRotationSpeedModifier();
        }
        return 1;
    }

    protected int getPower() {
        return getBlockState().getValue(CompAdjSpeedControllerBlock.POWER);
    }

    protected float calcRotationSpeedModifier() {
        boolean negativeIn = getSpeed() < 0;
        float absStep = getPower() / 15f;
        if (rotationDirection.get() == WindmillBearingBlockEntity.RotationDirection.CLOCKWISE) {
            return negativeIn ? -absStep : absStep;
        }
        // Counterclockwise
        return negativeIn ? absStep : -absStep;
    }

    public static class ValueBox extends ValueBoxTransform.Sided {
        @Override
        protected Vec3 getSouthLocation() {
            return VecHelper.voxelSpace(8, 8, 15.5);
        }

        @Override
        protected boolean isSideActive(BlockState state, Direction direction) {
            Direction.Axis axis = state.getValue(AbstractEncasedShaftBlock.AXIS);
            return switch (direction) {
                case UP, DOWN -> axis != Direction.Axis.Y;
                case NORTH, SOUTH -> axis != Direction.Axis.Z;
                case EAST, WEST -> axis != Direction.Axis.X;
            };
        }
    }
}
