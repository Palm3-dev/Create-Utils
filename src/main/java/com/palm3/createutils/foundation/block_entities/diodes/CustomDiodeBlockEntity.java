package com.palm3.createutils.foundation.block_entities.diodes;

import com.palm3.createutils.foundation.TickWaiter;
import com.palm3.createutils.foundation.blocks.diodes.CustomDiodeBlock;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class CustomDiodeBlockEntity extends SmartBlockEntity {

    private final boolean onlyDigital;
    private final TickWaiter waiter = new TickWaiter(20, () -> {
        if (level == null)
            throw new IllegalStateException("Level is null!");
        return level;
    });

    protected int previousInPower = 0;
    /**
     * Internally used for signal calculations in this class methods such, for example in {@link #startSignal(int, int, boolean)}.
     * <b>Only modify this variable if you know what you are doing.</b> Reading is obviously not a problem.
     * For normal use this variable <b>should not be directly modified,</b> use the signal handling methods instead.
     */
    protected int outPower = 0;
    private boolean turnOffAfterDelay = true;

    /**
     * SBE is {@link SmartBlockEntity}.
     * @param type As SBE.
     * @param pos As SBE.
     * @param state As SBE.
     * @param onlyDigital If {@code true}, the diode will only detect digital values (powered or unpowered), and thus it won't detect
     *                    a change if it already has power when input power changes for {@code inputPower > 0}.
     *                    Set to {@code false} to detect any power change, always calling {@link #onPowered(CustomDiodeBlock, BlockState)}.
     *                    Refer to this method and its counterpart {@link #onUnpowered(CustomDiodeBlock, BlockState)}
     *                    for details.
     */
    protected CustomDiodeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean onlyDigital) {
        super(type, pos, state);
        this.onlyDigital = onlyDigital;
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
        BlockState thisState = getBlockState();
        Block thisBlock = thisState.getBlock();
        if (!(thisBlock instanceof CustomDiodeBlock cdb))
            return;

        boolean powering = cdb.getCurrentOutputSignal(thisState) > 0;

        // If it's powering (has output) and time passed, turn off.
        if (powering && turnOffAfterDelay && waiter.isValidTick()) {
            outPower = 0;
            level.neighborChanged(thisPos, thisState.getBlock(), thisPos);  // Update power level to match outPower.
        }

        int currentInPower = cdb.getInputSignal(level, thisState, thisPos);

        if (currentInPower != previousInPower && !onlyDigital) {  // Detect always if not digital.
            previousInPower = currentInPower;
            if (currentInPower == 0)  // Changed to 0, unpowered.
                onUnpowered(cdb, thisState);
            else onPowered(cdb, thisState);  // Changed power level or from 0.
        } else if (currentInPower > 0 && previousInPower == 0) {  // If digital, detect if became powered...
            previousInPower = currentInPower;
            onPowered(cdb, thisState);
        } else if (currentInPower == 0 && previousInPower > 0) {  // ...or became unpowered.
            previousInPower = 0;
            onUnpowered(cdb, thisState);
        }
    }

    /**
     * Method called in this {@link #tick()} method.
     * <br>
     * Behaviour (call) of this method depends on the BE settings, specifically the {@code onlyDigital} value.
     * <ul>
     *     <li>When {@code true} (digital): this method gets called when the diode has {@code inputPower > 0} and {@code previousInputPower = 0},
     *         thus when it has an input power and <b>isn't</b> already powered. It is <b>not called</b> when power level changes.
     *     </li>
     *     <li>
     *         When {@code false} (analog): this method gets called whenever the power level of the block changes, even if it's already powered,
     *         thus for conditions {@code inputPower != previousInputPower} and {@code inputPower != 0}.
     *     </li>
     * </ul>
     * Provides state and block (diode).
     */
    protected abstract void onPowered(CustomDiodeBlock thisBlock, BlockState thisState);

    /**
     * Method called in this {@link #tick()} method when the diode <b>becomes unpowered</b>, thus when it
     * has {@code inputPower = 0} and {@code previousInputPower > 0}. Provides state and block (diode).
     * This method implementation may not have actual actions.
     */
    protected abstract void onUnpowered(CustomDiodeBlock thisBlock, BlockState thisState);

    /**
     * Starts a signal. Does nothing if {@link #level} is {@code null}.
     * @param powerLevel The redstone power level.
     * @param duration The duration of the signal. Pair with next parameter for correct behaviour (if {@code false}, duration is ignored).
     * @param turnOffAfterDelay If the signal should stop after the specified delay.
     */
    protected void startSignal(int powerLevel, int duration, boolean turnOffAfterDelay) {
        if (level == null)
            return;

        waiter.setWaitTicks(duration);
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
        waiter.setWaitTicks(0);
    }

    /**
     * @return The current output power saved in the block entity.
     */
    public int getOutPower() {
        return outPower;
    }
}
