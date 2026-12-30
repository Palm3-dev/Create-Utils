package com.palm3.createutils.register;

import com.palm3.createutils.content.blocks.adjustable_speed_controller.compact.AdjustableSpeedControllerCompactBlockEntity;
import com.palm3.createutils.content.blocks.adjustable_speed_controller.compact.CompAdjSpeedControllerBlockEntity;
import com.palm3.createutils.foundation.block_entities.diodes.BiScrollDiodeRenderer;
import com.palm3.createutils.foundation.block_entities.diodes.BiScrollDiodeVisual;
import com.palm3.createutils.content.blocks.diodes.pulse_counter.PulseCounterBlockEntity;
import com.palm3.createutils.content.blocks.state_observer.StateObserverBlockEntity;
import com.simibubi.create.content.kinetics.transmission.SplitShaftRenderer;
import com.simibubi.create.content.kinetics.transmission.SplitShaftVisual;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import com.tterrag.registrate.util.entry.BlockEntityEntry;

import static com.palm3.createutils.CUMain.CU_REGISTRATE;

public class CUBlockEntities {

    public static final BlockEntityEntry<CompAdjSpeedControllerBlockEntity> ADJ_SPEED_CONTROLLER_BE_COMPACT = CU_REGISTRATE
            .blockEntity("adj_speed_controller_compact_be", CompAdjSpeedControllerBlockEntity::new)
            .visual(() -> SplitShaftVisual::new, false)
            .validBlock(CUBlocks.ADJ_SPEED_CONTROLLER_COMPACT::get)
            .renderer(() -> SplitShaftRenderer::new)
            .register();

    public static final BlockEntityEntry<StateObserverBlockEntity> STATE_OBSERVER_BE = CU_REGISTRATE
            .blockEntity("state_observer_be", StateObserverBlockEntity::new)
            .validBlock(CUBlocks.STATE_OBSERVER::get)
            .renderer(() -> SmartBlockEntityRenderer::new)
            .register();

    public static final BlockEntityEntry<PulseCounterBlockEntity> PULSE_COUNTER_BE = CU_REGISTRATE
            .blockEntity("pulse_counter_be", PulseCounterBlockEntity::new)
            .visual(() -> BiScrollDiodeVisual::new)
            .validBlock(CUBlocks.PULSE_COUNTER::get)
            .renderer(() -> BiScrollDiodeRenderer::new)
            .register();


    public static void register() {}
}
