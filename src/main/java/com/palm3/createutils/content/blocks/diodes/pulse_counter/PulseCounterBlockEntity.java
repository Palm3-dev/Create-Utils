package com.palm3.createutils.content.blocks.diodes.pulse_counter;

import com.palm3.createutils.foundation.CyclingValue;
import com.palm3.createutils.foundation.block_entities.diodes.CustomDiodeBlockEntity;
import com.palm3.createutils.foundation.blocks.diodes.BiInputDiodeBlock;
import com.palm3.createutils.foundation.blocks.diodes.CustomDiodeBlock;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class PulseCounterBlockEntity extends CustomDiodeBlockEntity {

    public long targetPulses = 5;
    public ReachAction reachAction = ReachAction.TURN_ON;
    private long countedPulses = 0;

    private final CyclingValue powerLevel = new CyclingValue(0, 15, CyclingValue.Mode.MAX_THEN_DECREMENT);  // Fallback mode value

    public PulseCounterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, true);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {

    }

    @Override
    public void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putLong("TargetPulses", targetPulses);
        tag.putString("ReachAction", getReachAction());
        tag.putLong("CountedPulses", countedPulses);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        targetPulses = tag.getLong("TargetPulses");
        setReachAction(tag.getString("ReachAction"));
        countedPulses = tag.getLong("CountedPulses");
        powerLevel.set(outPower);
    }

    @Override
    public void tick() {
        if (level == null)
            return;
        if (!(getBlockState().getBlock() instanceof BiInputDiodeBlock bidb))
            return;
        BlockState thisState = getBlockState();
        BlockPos thisPos = getBlockPos();
        if (bidb.getLeftInputSignal(level, thisState, thisPos) > 0 || bidb.getRightInputSignal(level, thisState, thisPos) > 0) {
            stopSignal();  // Resets if ReachAction.TURN_ON
        }

        super.tick();
        if (powerLevel.get() != outPower)
            powerLevel.set(outPower);
    }

    @Override
    protected void onPowered(CustomDiodeBlock thisBlock, BlockState thisState) {
        countedPulses++;
        if (countedPulses == targetPulses) {
            performReachAction(thisBlock.getCurrentOutputSignal(thisState) > 0);
            countedPulses = 0;
        }
        setChanged();
    }

    @Override
    protected void onUnpowered(CustomDiodeBlock thisBlock, BlockState thisState) {
        /* Not used */
    }

    protected void performReachAction(boolean hasOutPower) {
        switch (reachAction) {
            case SEND_PULSE -> startSignal(15, 2);
            case SWITCH_STATE -> {
                if (hasOutPower)
                    stopSignal();
                else startSignal(15);
            }
            case TURN_ON -> startSignal(15);
            case INCREMENT_TO_15_THEN_JUMP_TO_0 -> startSignal(powerLevel.updateAndGet(CyclingValue.Mode.INCREMENT_THEN_MIN));
            case JUMP_TO_15_THEN_DECREMENT_TO_0 -> startSignal(powerLevel.updateAndGet(CyclingValue.Mode.MAX_THEN_DECREMENT));
            case INCREMENT_TO_15_THEN_DECREMENT_TO_0 -> startSignal(powerLevel.updateAndGet(CyclingValue.Mode.INCREMENT_THEN_DECREMENT));
        }
    }

    protected String getReachAction() {
        return reachAction.toString().toLowerCase();
    }

    protected void setReachAction(String reachAction) {
        this.reachAction = ReachAction.valueOf(reachAction.toUpperCase());
    }
}
