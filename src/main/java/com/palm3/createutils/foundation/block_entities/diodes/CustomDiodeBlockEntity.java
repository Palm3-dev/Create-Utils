package com.palm3.createutils.foundation.block_entities.diodes;

import com.palm3.createutils.foundation.blocks.diodes.CustomDiodeBlock;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class CustomDiodeBlockEntity extends SmartBlockEntity {

    private int previousInPower = 0;
    private int outPower = 0;
    private long signalStartTicks = 0;
    private long signalLength = 0;
    private boolean turnOffAfterDelay = true;

    public CustomDiodeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("OutPower", outPower);
        tag.putInt("PreviousInPower", previousInPower);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        outPower = tag.getInt("OutPower");
        previousInPower = tag.getInt("PreviousInPower");
    }

    @Override
    public void tick() {
        super.tick();

        if (level == null)
            return;

        BlockPos thisPos = getBlockPos();
        BlockState thisState = level.getBlockState(thisPos);
        Block thisBlock = thisState.getBlock();
        if (!(thisBlock instanceof CustomDiodeBlock cdb))
            return;

        boolean powering = cdb.getCurrentOutputSignal(thisState) > 0;

        // If it's powering (has output) and time passed, turn off.
        if (powering && turnOffAfterDelay && level.getGameTime() - signalStartTicks >= signalLength) {
            outPower = 0;
            level.neighborChanged(thisPos, thisState.getBlock(), thisPos);  // Update power level to match outPower.
        }

        int currentInPower = cdb.getInputSignal(level, thisState, thisPos);
        if (currentInPower > 0 && previousInPower == 0) {
            previousInPower = currentInPower;
            onPowered(cdb, thisState);
        } else if (currentInPower == 0 && previousInPower > 0) {
            previousInPower = 0;
        }
    }

    /**
     * Method called in this {@link #tick()} method when the diode BE <b>has an input</b> signal
     * and <b>isn't</b> already powered.
     */
    protected abstract void onPowered(CustomDiodeBlock thisBlock, BlockState thisState);

    /**
     * Starts a signal. Does nothing if {@link #level} is {@code null}.
     * @param powerLevel The redstone power level.
     * @param duration The duration of the signal. Pair with next parameter for correct behaviour (if {@code false} duration is ignored).
     * @param turnOffAfterDelay If the signal should stop after the specified delay.
     */
    protected void startSignal(int powerLevel, int duration, boolean turnOffAfterDelay) {
        if (level == null)
            return;

        signalStartTicks = level.getGameTime();
        signalLength = duration;
        this.turnOffAfterDelay = turnOffAfterDelay;
        outPower = powerLevel;
        BlockState thisState = level.getBlockState(worldPosition);
        Block thisBlock = thisState.getBlock();
        level.neighborChanged(getBlockPos(), thisBlock, getBlockPos());  // Update block that will get power from outPower value.
    }

    /**
     * Starts an <b>infinite</b> signal that never ends.
     * @param powerLevel The redstone power level.
     */
    protected void startSignal(int powerLevel) {
        startSignal(powerLevel, 0, false);  // Any duration is valid here.
    }

    /**
     * Starts a signal that ends after the given ticks.
     * @param powerLevel The redstone power level.
     * @param duration The duration of the signal.
     */
    protected void startSignal(int powerLevel, int duration) {
        startSignal(powerLevel, duration, true);
    }

    /**
     * Stops any type of signal if the block is already powered.
     */
    protected void stopSignal() {
        turnOffAfterDelay = true;
        signalLength = 0;
    }

    /**
     * @return The current output power saved in the block entity.
     */
    public int getOutPower() {
        return outPower;
    }
}
