package com.palm3.createutils.content.blocks.state_observer;

import com.palm3.createutils.config.CUConfigs;
import com.palm3.createutils.content.blocks.state_observer.behaviour_settings.*;
import com.simibubi.create.content.kinetics.deployer.DeployerFakePlayer;
import com.simibubi.create.content.redstone.FilteredDetectorFilterSlot;
import com.simibubi.create.content.redstone.smartObserver.SmartObserverBlock;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.List;

@ParametersAreNonnullByDefault
public class StateObserverBlockEntity extends SmartBlockEntity {

    private static final int RDST_TICK = 2;

    public static final Block AIR = Blocks.AIR;
    private static final String DEFAULT_TARGET_PROP_VALUE = BlockProperties.NOT_SET;  // Air has no properties, used to show no target.

    private FilteringBehaviour filteringBehaviour;
    private Block targetBlock = AIR;  // Already saved in tag by FilteringBehaviour.
    private BlockState previousTargetState = AIR.defaultBlockState();

    public String targetProp = DEFAULT_TARGET_PROP_VALUE;
    public String targetPValue = DEFAULT_TARGET_PROP_VALUE;
    public String detectActionMode = DetectedActionMode.DETECT_BOTH.getValue();
    public boolean matchBlockFilter = true;

    private long signalStartTicks = 0;
    private long signalLength = 1;

    private boolean wrenched = false;

    public StateObserverBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filteringBehaviour = new FilteringBehaviour(this, new FilteredDetectorFilterSlot(false));
        filteringBehaviour.setLabel(Component.translatable("block.create_utils.state_observer.target_block_filter"));
        filteringBehaviour.withPredicate(is -> is.getItem() instanceof BlockItem);
        filteringBehaviour.setFilter(new ItemStack(AIR.asItem()));
        filteringBehaviour.withCallback(is -> {
            targetBlock = Block.byItem(is.getItem());

            // No target
            if (targetBlock == AIR) {
                targetProp = BlockProperties.NOT_SET;
                targetPValue = BlockProperties.NOT_SET;
            } else if (targetBlock.defaultBlockState().getProperties().isEmpty()) {
                // Resets the current settings to avoid crash on screen opening caused
                // by the search for possible non-existent old properties.
                targetProp = BlockProperties.CANT_DETECT;
                targetPValue = BlockProperties.CANT_DETECT;
            } else {
                targetProp = BlockProperties.DONT_DETECT;
                targetPValue = BlockProperties.DONT_DETECT;
            }
            setChanged();
        });
        behaviours.add(filteringBehaviour);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putString("TargetBlock", BuiltInRegistries.BLOCK.getKey(targetBlock).toString());
        tag.putString("TargetProperty", targetProp);
        tag.putString("TargetPValue", targetPValue);
        BlockState.CODEC.encodeStart(NbtOps.INSTANCE, previousTargetState)
                .result()
                .ifPresent(blockStateTag -> tag.put("PreviousTargetState", blockStateTag));
        tag.putString("DetectActionMode", detectActionMode);
        tag.putBoolean("MatchBlockFilter", matchBlockFilter);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        targetBlock = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(tag.getString("TargetBlock")));
        targetProp = tag.getString("TargetProperty");
        targetPValue = tag.getString("TargetPValue");
        previousTargetState = BlockState.CODEC.parse(NbtOps.INSTANCE, tag.get("PreviousTargetState"))
                .result()
                .orElseThrow();
        detectActionMode = tag.getString("DetectActionMode");
        matchBlockFilter = tag.getBoolean("MatchBlockFilter");
    }

    @Override
    public void tick() {
        super.tick();
        tickObserver();
    }

    protected void tickObserver() {
        if (level == null || level.isClientSide())
            return;

        BlockPos thisPos = getBlockPos();
        BlockState thisState = level.getBlockState(thisPos);

        // If was powered turn off.
        if (thisState.getValue(StateObserverBlock.POWERED) && level.getGameTime() - signalStartTicks >= signalLength) {
            level.setBlock(thisPos, thisState.setValue(StateObserverBlock.POWERED, false), Block.UPDATE_ALL);
        }

        Direction targetDirection = StateObserverBlock.getTargetDirection(thisState);
        BlockPos targetPos = thisPos.relative(targetDirection);
        BlockState currentTargetState = level.getBlockState(targetPos);
        Block currentTargetBlock = currentTargetState.getBlock();

        // Nothing changed.
        if (previousTargetState == currentTargetState)
            return;

        BlockAction action = BlockAction.getBlockAction(previousTargetState, currentTargetState, targetBlock);
        DetectedActionMode detectedActionMode = DetectedActionMode.parse(detectActionMode);

        // Block state change
        if (action.isStateChange()) {
            // No target block, accept any change.
            if (targetBlock == AIR) {
                startSignalAndUpdate(RDST_TICK);
                return;
            }

            BlockProperties currentTargetProps = new BlockProperties(currentTargetBlock);

            // Observer has both target property and value settings.
            if (BlockProperties.areValid(targetProp, targetPValue)) {
                if (currentTargetProps.compare(targetProp, targetPValue, currentTargetState)) {
                    startSignalAndUpdate(RDST_TICK);
                    return;
                }
            }

            // Observer has only target property setting.
            else if (BlockProperties.isValid(targetProp)) {
                if (currentTargetProps.compare(targetProp, currentTargetState)) {
                    startSignalAndUpdate(RDST_TICK);
                    return;
                }
            }
        }

        // Block placed
        if (action.isPlace() && detectedActionMode.isPlace()) {
            // No target block, accept any.
            if (targetBlock == AIR) {
                startSignalAndUpdate(RDST_TICK);
                return;
            }

            // Should match block filter and block is not filter.
            // Check isn't done in BlockProperties.compare() method, so it needs to be done before.
            if (matchBlockFilter && currentTargetBlock != targetBlock) {
                previousTargetState = currentTargetState;
                return;
            }

            BlockProperties currentTargetProps = new BlockProperties(currentTargetBlock);

            // Observer has both target property and value settings.
            if (BlockProperties.areValid(targetProp, targetPValue)) {
                if (currentTargetProps.compare(targetProp, targetPValue, currentTargetState)) {
                    startSignalAndUpdate(RDST_TICK);
                    return;
                }
            }

            // Observer has only target property setting.
            else if (BlockProperties.isValid(targetProp)) {
                if (currentTargetProps.compare(targetProp, currentTargetState)) {
                    startSignalAndUpdate(RDST_TICK);
                    return;
                }
            }

            // Observer has neither target property and value settings, check for block since has block filter (check above).
            else if (action.isTarget()) {
                startSignalAndUpdate(RDST_TICK);
                return;
            }
        }

        // Block removed
        if (action.isRemove() && detectedActionMode.isRemove()) {
            // No target block, accept any.
            if (targetBlock == AIR) {
                startSignalAndUpdate(RDST_TICK);
                return;
            }

            // Should match block filter and block is not filter.
            // Check isn't done in BlockProperties.compare() method, so it needs to be done before.
            if (matchBlockFilter && previousTargetState.getBlock() != targetBlock) {
                previousTargetState = currentTargetState;
                return;
            }

            BlockProperties previousTargetProps = new BlockProperties(previousTargetState.getBlock());

            // Observer has both target property and value settings.
            if (BlockProperties.areValid(targetProp, targetPValue)) {
                if (previousTargetProps.compare(targetProp, targetPValue, previousTargetState)) {
                    startSignalAndUpdate(RDST_TICK);
                    return;
                }
            }

            // Observer has only target property setting.
            else if (BlockProperties.isValid(targetProp)) {
                if (previousTargetProps.compare(targetProp, previousTargetState)) {
                    startSignalAndUpdate(RDST_TICK);
                    return;
                }
            }

            // Observer has neither target property and value settings, check for block since has block filter (check above).
            else if (action.isTarget()) {
                startSignalAndUpdate(RDST_TICK);
                return;
            }
        }

        previousTargetState = currentTargetState;  // Always update if nothing happens
    }

    @SuppressWarnings("all")
    protected void startSignalAndUpdate(int duration) {
        startSignal(duration);

        // Update previous state
        BlockPos thisPos = getBlockPos();
        BlockState thisState = level.getBlockState(thisPos);
        BlockPos targetPos = thisPos.relative(StateObserverBlock.getTargetDirection(thisState));
        BlockState currentTargetState = level.getBlockState(targetPos);
        previousTargetState = currentTargetState;
    }

    // Starts redstone signal, can be called during an already happening signal.
    protected void startSignal(int duration) {
        if (level == null)
            return;

        if (wrenched) {
            wrenched = false;
            return;
        }

        signalStartTicks = level.getGameTime();
        signalLength = duration;
        BlockState thisState = level.getBlockState(worldPosition);
        Block thisBlock = thisState.getBlock();
        level.setBlockAndUpdate(worldPosition, thisState.setValue(SmartObserverBlock.POWERED, true));
        level.updateNeighborsAtExceptFromFacing(worldPosition, thisBlock, StateObserverBlock.getTargetDirection(thisState));
    }

    public Block getTargetBlock() {
        return targetBlock;
    }

    public void onWrenched(UseOnContext context) {
        if (CUConfigs.server().logistic.preventStateObserverDetectOnRotateMode.get().shouldPrevent(context.getPlayer()))
            wrenched = true;
    }
}
