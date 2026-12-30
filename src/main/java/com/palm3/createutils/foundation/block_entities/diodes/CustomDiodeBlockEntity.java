package com.palm3.createutils.foundation.block_entities.diodes;

import com.palm3.createutils.foundation.level_ticks.TickWaiter;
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

    private int previousInPower = 0;
    private boolean turnOffAfterDelay = false;  // Goddamn set to false otherwise on world load sets power to 0 on first tick.
    private boolean activeHigh = false;
    private int powerLevelOnLowStop = 15;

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
        tag.putInt("PreviousInPower", previousInPower);
        tag.putBoolean("ActiveHigh", activeHigh);
        tag.putInt("PowerLevelOnLowStop", powerLevelOnLowStop);
        super.write(tag, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        previousInPower = tag.getInt("PreviousInPower");
        activeHigh = tag.getBoolean("ActiveHigh");
        powerLevelOnLowStop = tag.getInt("PowerLevelOnLowStop");
        super.read(tag, registries, clientPacket);
    }

    @Override
    public void tick() {
        super.tick();

        if (level == null || level.isClientSide)
            return;

        BlockPos thisPos = getBlockPos();
        BlockState thisState = getBlockState();
        Block thisBlock = thisState.getBlock();
        if (!(thisBlock instanceof CustomDiodeBlock cdb))
            return;

        boolean powering = cdb.getCurrentOutputSignal(thisState) > 0;

        if (activeHigh) {
            // If it's physically powering (has output, also logical) and time passed, turn off, also physically.
            if (powering && turnOffAfterDelay && waiter.isValidTick()) {
                level.setBlockAndUpdate(thisPos, thisState.setValue(CustomDiodeBlock.OUTPUT_POWER, 0));
            }
        } else {
            // If it's physically off (has *logical* output) and time passed,
            // turn off (physically on, or HIGH, or however you like, that's the meaning).
            if (!powering && turnOffAfterDelay && waiter.isValidTick()) {
                level.setBlockAndUpdate(thisPos, thisState.setValue(CustomDiodeBlock.OUTPUT_POWER, powerLevelOnLowStop));
            }
        }

        int currentInPower = cdb.getInputSignal(level, thisState, thisPos);

        if (currentInPower != previousInPower && !onlyDigital) {  // Detect always if not digital.
            previousInPower = currentInPower;
            if (currentInPower == 0)  // Changed to 0, unpowered.
                onUnpowered(cdb, thisState);
            else onPowered(cdb, thisState);  // Changed power level or from 0.
            setChanged();
        } else if (currentInPower > 0 && previousInPower == 0) {  // If digital, detect if became powered...
            previousInPower = currentInPower;
            onPowered(cdb, thisState);
            setChanged();
        } else if (currentInPower == 0 && previousInPower > 0) {  // ...or became unpowered.
            previousInPower = 0;
            onUnpowered(cdb, thisState);
            setChanged();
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
     * <b>LOW/HIGH explanation:</b>
     * <br>
     * An active {@code HIGH} signal is a signal that is always OFF
     * and turns ON when the signal starts.
     * On the other hand, an active {@code LOW} signal is a signal that is always ON
     * and turns OFF when the signal starts.
     * This works flawlessly for <b>logic</b> signals that only have two states (manner of facts, HIGH and LOW) and
     * it is normally not applied with analog signals (for example redstone).
     * One of the ways to still apply HIGH/LOW logic is by
     * considering everything above a threshold HIGH and anything below LOW.
     * For the record, {@link com.palm3.createutils.foundation.blocks.diodes.AnalogMathLogic} does exactly this.
     * <br><br>
     * <b>Should not be directly used in majority the of cases</b>
     * <br>
     * Starts a signal. Does nothing if {@link #level} is {@code null}.
     * @param powerLevel <ul>
     *                   <li>If active <b>high: </b>the immediate redstone power level of the signal.</li>
     *                   <li>If active <b>low: </b>the redstone power level the signal will have when stopped,
     *                      since when started it will be LOW (0).</li>
     * </ul>
     * @param duration The duration of the signal. Pair with next parameter for correct behaviour (if {@code false}, duration is ignored).
     * @param turnOffAfterDelay If the signal should stop after the specified delay.
     * @param isActiveHigh  If the started signal is active high or active low.
     */
    protected void startSignal(int powerLevel, int duration, boolean turnOffAfterDelay, boolean isActiveHigh) {
        if (level == null)
            return;
        waiter.setWaitTicks(duration);
        this.turnOffAfterDelay = turnOffAfterDelay;
        activeHigh = isActiveHigh;
        if (!activeHigh)
            powerLevelOnLowStop = powerLevel;
        level.setBlockAndUpdate(getBlockPos(), getBlockState().setValue(CustomDiodeBlock.OUTPUT_POWER, activeHigh ? powerLevel : 0));
        setChanged();
    }

    /**
     * Starts an <b>infinite</b> signal (active HIGH) that never ends.
     * @param powerLevel The redstone power level.
     */
    protected void startSignal(int powerLevel) {
        startSignal(powerLevel, 0, false, true);  // Any duration is valid here.
    }

    /**
     * Starts an active HIGH signal that ends after the given ticks.
     * @param powerLevel The redstone power level.
     * @param duration The duration of the signal.
     */
    protected void startSignal(int powerLevel, int duration) {
        startSignal(powerLevel, duration, true, true);
    }

    /**
     * Starts an <b>infinite</b> signal (active LOW) that never ends.
     * @param powerLevelOnStop The redstone power level the signal will have when stopped.
     *                         This value can be overridden with {@link #stopSignal(int)} call instead of "normal" stop.
     */
    protected void startSignalLow(int powerLevelOnStop) {
        startSignal(powerLevelOnStop, 0, false, false);  // Any duration is valid here.
    }

    /**
     * Starts an active LOW signal that ends after the given ticks.
     * @param powerLevelOnStop The redstone power level the signal will have when stopped.
     * @param duration The duration of the signal.
     */
    protected void startSignalLow(int powerLevelOnStop, int duration) {
        startSignal(powerLevelOnStop, duration, true, false);
    }

    /**
     * Starts an <b>infinite</b> signal (active LOW) that never ends.
     * The new power level when stopped (if not overridden) is the current signal.
     * "Mem" means memory.
     */
    protected void startSignalLowMem() {
        startSignal(getOutPower(), 0, false, false);  // Any duration is valid here.
    }

    /**
     * Starts an active LOW signal that ends after the given ticks.
     * The new power level when stopped (if not overridden) is the current signal.
     * "Mem" means memory.
     * @param duration The duration of the signal.
     */
    protected void startSignalLowMem(int duration) {
        startSignal(getOutPower(), duration, true, false);
    }

    /**
     * Stops any type of signal if the block is already powered.
     */
    protected void stopSignal() {
        turnOffAfterDelay = true;
        waiter.setWaitTicks(0);
        // Auto turns off in tick()
    }

    /**
     * Stops any type of signal if the block is already powered.
     * @param powerLevel The new power level if the signal is active LOW (thus 0 when needs to be stopped).
     *                   If the signal was active HIGH, value it's irrelevant.
     */
    protected void stopSignal(int powerLevel) {
        stopSignal();
        if (!activeHigh)
            powerLevelOnLowStop = powerLevel;
    }

    /**
     * Sets if the working mode is active HIGH or active LOW.
     * Could be needed, but <b>remember</b> starting a signal (whether HIGh or LOW)
     * with the start methods will override this.
     * @param value The active high value.
     */
    protected void setActiveHigh(boolean value) {
        activeHigh = value;
    }

    /**
     * @return The current output power saved in the block state.
     */
    public int getOutPower() {
        return getBlockState().getValue(CustomDiodeBlock.OUTPUT_POWER);
    }

    /**
     * @return {@code true} if the BE is active HIGH, otherwise {@code false}.
     */
    public boolean isActiveHigh() {
        return activeHigh;
    }

    public interface IProgressBlockEntity {
        /**
         * @return The progress used by renderer and visual for the colour.
         * The value should be in interval 0-1.
         */
        float getProgress();

        /**
         * @return The current state of the animation. See visual class for usage.
         */
        int getState();
    }
}
