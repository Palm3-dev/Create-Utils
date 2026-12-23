package com.palm3.createutils.content.blocks.diodes;

import com.palm3.createutils.foundation.block_entities.diodes.CustomDiodeBlockEntity;
import com.palm3.createutils.foundation.blocks.diodes.CustomDiodeBlock;
import com.palm3.createutils.register.CUPartialModels;
import com.simibubi.create.AllPartialModels;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.TickableVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.SimpleTickableVisual;
import net.createmod.catnip.theme.Color;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

import java.util.function.Consumer;

public class BiScrollDiodeVisual<B extends CustomDiodeBlockEntity & CustomDiodeBlockEntity.IProgressBlockEntity> extends AbstractBlockEntityVisual<B> implements SimpleTickableVisual {

        protected final TransformedInstance indicator;

        protected int previousState;

        public BiScrollDiodeVisual(VisualizationContext context, B blockEntity, float partialTick) {
            super(context, blockEntity, partialTick);

            indicator = instancerProvider().instancer(InstanceTypes.TRANSFORMED, Models.partial(CUPartialModels.BI_SCROLL_DIODE)).createInstance();

            int yRot = switch (blockEntity.getBlockState().getValue(CustomDiodeBlock.H_FACING)) {
                case NORTH -> 0;
                case SOUTH -> 180;
                case EAST -> 90;
                case WEST -> 270;
                default -> 0;
            };

            indicator.setIdentityTransform()
                    .translate(getVisualPosition())
                    .center()
                    .rotateYDegrees(yRot)
                    .uncenter()
                    .colorRgb(getColor())
                    .setChanged();

            previousState = blockEntity.getState();
        }

        @Override
        public void tick(TickableVisual.Context context) {
            if (previousState == blockEntity.getState())
                return;

            indicator.colorRgb(getColor());
            indicator.setChanged();

            previousState = blockEntity.getState();
        }

        @Override
        public void updateLight(float partialTick) {
            relight(indicator);
        }

        @Override
        protected void _delete() {
            indicator.delete();
        }

        protected int getColor() {
            return Color.mixColors(0x2c0300, 0xcd0000, blockEntity.getProgress());
        }

        @Override
        public void collectCrumblingInstances(Consumer<Instance> consumer) {
            consumer.accept(indicator);
        }

}
