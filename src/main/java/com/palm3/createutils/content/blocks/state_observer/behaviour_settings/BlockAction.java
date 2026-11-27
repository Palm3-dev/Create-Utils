package com.palm3.createutils.content.blocks.state_observer.behaviour_settings;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumSet;

// Represents the occurred action to a block for the observer.

public enum BlockAction {
    TARGET_REMOVED,
    TARGET_PLACED,
    OTHER_REMOVED,
    OTHER_PLACED,
    TARGET_BLOCK_PROP_CHANGE,
    OTHER_BLOCK_PROP_CHANGE;

    BlockAction() {}

    /**
     * @return {@code true} if the block action is place block.
     */
    public boolean isPlace() {
        return EnumSet.of(TARGET_PLACED, OTHER_PLACED).contains(this);
    }

    /**
     * @return {@code true} if the block action is remove block.
     */
    public boolean isRemove() {
        return EnumSet.of(TARGET_REMOVED, OTHER_REMOVED).contains(this);
    }

    /**
     * @return {@code true} if the block action is block state change.
     */
    public boolean isStateChange() {
        return EnumSet.of(TARGET_BLOCK_PROP_CHANGE, OTHER_BLOCK_PROP_CHANGE).contains(this);
    }

    /**
     * @return {@code true} if the block action is about the target block.
     */
    public boolean isTarget() {
        return EnumSet.of(TARGET_PLACED, TARGET_REMOVED, TARGET_BLOCK_PROP_CHANGE).contains(this);
    }

    /**
     * @return {@code true} if the block action regards a non-target block.
     */
    public boolean isOther() {
        return EnumSet.of(OTHER_PLACED, OTHER_REMOVED, OTHER_BLOCK_PROP_CHANGE).contains(this);
    }

    /**
     * @param previousState The previous blockstate to consider.
     * @param newState The new blockstate to confront the old one with.
     * @param targetBlock The targeted block.
     * @return The occurred block action according to given paramethers.
     */
    public static BlockAction getBlockAction(BlockState previousState, BlockState newState, Block targetBlock) {
        Block previousBlock = previousState.getBlock();
        Block newBlock = newState.getBlock();

        // Same block type, state changed
        if (newBlock == previousBlock)
            return newBlock == targetBlock ? TARGET_BLOCK_PROP_CHANGE : OTHER_BLOCK_PROP_CHANGE;

        // Block removed
        if (newBlock == Blocks.AIR)
            return previousBlock == targetBlock ? TARGET_REMOVED : OTHER_REMOVED;

        // Block placed/replaced
        return newBlock == targetBlock ? TARGET_PLACED : OTHER_PLACED;
    }
}
