package com.palm3.createutils.content.blocks.emergency_lamp;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public enum BlockAlignment implements StringRepresentable {
    UP("up"),
    CENTER("center"),
    DOWN("down");

    private final String name;

    BlockAlignment(String name) {
        this.name = name;
    }

    @Override
    public @NotNull String getSerializedName() {
        return name;
    }

    /**
     * Returns the block alignment for the given {@code Vec3}
     * block hit coordinate (one of the 3 axis).
     * @param value The 0-1 block hit Vec3 value.
     * @return The block alignment.
     */
    public static BlockAlignment getForVec3BlockHit(double value) {
        value *= 16;  // Adapt to block pixels
        if (value > 11)
            return BlockAlignment.UP;
        if (value > 5)
            return BlockAlignment.CENTER;
        return BlockAlignment.DOWN;
    }

    public static BlockAlignment getWithVec3(Vec3 location, BlockPos blockPos, Direction lookedFace, Direction horizontalLookingDirection) {
        Vec3 blockHit = location.subtract(Vec3.atLowerCornerOf(blockPos));

        // Looking in X/Z axis, always use Y block hit value.
        if (lookedFace.getAxis() != Direction.Axis.Y)
            return getForVec3BlockHit(blockHit.y);


        double value;
        // Looking downward/upward to UP/DOWN face (Y axis) -> needs to distinguish which block hit coords to use (X or Z).
        // Upper face of block, looking downward.
        if (lookedFace == Direction.UP) {
            value = switch (horizontalLookingDirection) {
                case EAST -> blockHit.x;
                case SOUTH -> blockHit.z;
                case WEST -> 1 - blockHit.x;
                case NORTH -> 1 - blockHit.z;
                default -> throw new IllegalArgumentException("Horizontal looking direction " + horizontalLookingDirection + " was not expected!");
            };
        }
        // Below face of block, looking upward.
        else {
            // Inverted compared to code above.
            value = switch (horizontalLookingDirection) {
                case WEST -> blockHit.x;
                case NORTH -> blockHit.z;
                case EAST -> 1 - blockHit.x;
                case SOUTH -> 1 - blockHit.z;
                default -> throw new IllegalArgumentException("Horizontal looking direction " + horizontalLookingDirection + " was not expected!");
            };
        }
        return getForVec3BlockHit(value);
    }

    public static BlockAlignment getWithVec3(BlockPlaceContext context) {
        return getWithVec3(context.getClickLocation(), context.getClickedPos(), context.getClickedFace(), context.getHorizontalDirection());
    }
}
