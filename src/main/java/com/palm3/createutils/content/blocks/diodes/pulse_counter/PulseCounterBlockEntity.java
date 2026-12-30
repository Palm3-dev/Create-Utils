package com.palm3.createutils.content.blocks.diodes.pulse_counter;

import com.palm3.createutils.config.CUConfigs;
import com.palm3.createutils.foundation.CyclingValue;
import com.palm3.createutils.foundation.block_entities.behaviour.scroll_value.NoGuiScrollValueBehaviour;
import com.palm3.createutils.foundation.block_entities.diodes.CustomDiodeBlockEntity;
import com.palm3.createutils.foundation.block_entities.diodes.BiScrollValueBoxes;
import com.palm3.createutils.foundation.blocks.diodes.BiInputDiodeBlock;
import com.palm3.createutils.foundation.blocks.diodes.CustomDiodeBlock;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollOptionBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class PulseCounterBlockEntity extends CustomDiodeBlockEntity implements CustomDiodeBlockEntity.IProgressBlockEntity {

    private int countedPulses = 0;

    private final CyclingValue powerLevel = new CyclingValue(0, 15, CyclingValue.Mode.MAX_THEN_DECREMENT);  // Fallback mode value

    private ScrollOptionBehaviour<ReachAction> reachActionScroll;
    private NoGuiScrollValueBehaviour targetPulsesScroll;

    public PulseCounterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, true);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        reachActionScroll = new ScrollOptionBehaviour<>(
                ReachAction.class,
                Component.translatable("block.create_utils.pulse_counter.reach_action"),
                this,
                new BiScrollValueBoxes.Left()
        );
        reachActionScroll.withCallback(i -> {
            switch (reachActionScroll.get()) {  // Current action
                case SEND_PULSE_HIGH -> {
                    setActiveHigh(true);
                    stopSignal();
                }
                case SEND_PULSE_LOW -> {
                    setActiveHigh(false);
                    stopSignal(15);
                }
                case TURN_OFF -> {
                    setActiveHigh(false);
                    stopSignal(15);
                    countedPulses = 0;
                }
                case TURN_ON -> countedPulses = 0;
                case JUMP_TO_15_THEN_DECREMENT_TO_0 -> powerLevel.setIncrementing(false);
                case INCREMENT_TO_15_THEN_JUMP_TO_0 -> powerLevel.setIncrementing(true);
                default -> {}
            }
        });

        targetPulsesScroll = new NoGuiScrollValueBehaviour.Builder(this, new BiScrollValueBoxes.Right())
                .setLabel(Component.translatable("block.create_utils.pulse_counter.target_pulses"))
                .clipboardKey("TargetPulses")
                .withNbtTag("TargetPulsesScroll")
                .build();
        targetPulsesScroll.between(1, CUConfigs.server().logistic.maxPulseCounterPulses.get());

        behaviours.add(reachActionScroll);
        behaviours.add(targetPulsesScroll);
    }

    @Override
    public void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        tag.putInt("CountedPulses", countedPulses);
        super.write(tag, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        countedPulses = tag.getInt("CountedPulses");
        super.read(tag, registries, clientPacket);
    }

    @Override
    public void tick() {
        // Causes a client/server scroll value max value de-sync if config change but works, sooo...
        // Also doesn't work if max gets incremented (until world reload).
        targetPulsesScroll.setValue(Math.clamp(targetPulsesScroll.getValue(), 1, CUConfigs.server().logistic.maxPulseCounterPulses.get()));

        if (level == null || level.isClientSide)
            return;
        if (!(getBlockState().getBlock() instanceof BiInputDiodeBlock bidb))
            return;
        BlockState thisState = getBlockState();
        BlockPos thisPos = getBlockPos();

        // Pause counter todo fix (make better) pause and reset behaviour
        if (bidb.getLeftInputSignal(level, thisState, thisPos) > 0 || bidb.getRightInputSignal(level, thisState, thisPos) > 0) {
            // Works as reset if TURN_ON mode...
            if (reachActionScroll.get() == ReachAction.TURN_ON || reachActionScroll.get() == ReachAction.TURN_OFF) {
                stopSignal();
                countedPulses = 0;
                setChanged();
                return;
            }

            // Otherwise pause counter
            if (getOutPower() > 0) {
                // Lock on
                startSignal(getOutPower());
            } else {
                // Lock off
                stopSignal();
            }
            return;
        }

        // If target pulses changed this if is needed to avoid waiting for an input pulse and update.
        if (countedPulses >= targetPulsesScroll.getValue()) {
            performReachAction(bidb.getCurrentOutputSignal(thisState) > 0);
            countedPulses = 0;
            setChanged();
        }

        super.tick();  // Do after eventual pause

        if (powerLevel.get() != getOutPower())
            powerLevel.set(getOutPower());
    }

    @Override
    protected void onPowered(CustomDiodeBlock thisBlock, BlockState thisState) {
        if (++countedPulses >= targetPulsesScroll.getValue()) {
            performReachAction(thisBlock.getCurrentOutputSignal(thisState) > 0);
            countedPulses = 0;
            setChanged();
        }
    }

    @Override
    protected void onUnpowered(CustomDiodeBlock thisBlock, BlockState thisState) {
        /* Not used */
    }

    protected void performReachAction(boolean hasOutPower) {
        switch (reachActionScroll.get()) {
            case SEND_PULSE_HIGH -> startSignal(15, 2);
            case SEND_PULSE_LOW -> startSignalLow(15, 2);
            case SWITCH_STATE -> {
                if (hasOutPower)
                    stopSignal();
                else startSignal(15);
            }
            case TURN_ON -> startSignal(15);
            case TURN_OFF -> startSignalLow(15);
            case INCREMENT_TO_15_THEN_JUMP_TO_0 -> startSignal(powerLevel.updateAndGet(CyclingValue.Mode.INCREMENT_THEN_MIN));
            case JUMP_TO_15_THEN_DECREMENT_TO_0 -> startSignal(powerLevel.updateAndGet(CyclingValue.Mode.MAX_THEN_DECREMENT));
            case INCREMENT_TO_15_THEN_DECREMENT_TO_0 -> startSignal(powerLevel.updateAndGet(CyclingValue.Mode.INCREMENT_THEN_DECREMENT));
        }
    }

    @Override
    public float getProgress() {
        return (float) getState() / 15;
    }

    @Override
    public int getState() {
        return getBlockState().getValue(PulseCounterBlock.OUTPUT_POWER);
    }
}
