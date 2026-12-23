package com.palm3.createutils.content.blocks.diodes;

import com.palm3.createutils.foundation.block_entities.diodes.CustomDiodeBlockEntity;
import com.palm3.createutils.register.CUPartialModels;
import com.simibubi.create.foundation.blockEntity.renderer.ColoredOverlayBlockEntityRenderer;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.createmod.catnip.theme.Color;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public class BiScrollDiodeRenderer<B extends CustomDiodeBlockEntity & CustomDiodeBlockEntity.IProgressBlockEntity> extends ColoredOverlayBlockEntityRenderer<B> {

    public BiScrollDiodeRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected int getColor(B be, float partialTicks) {
        return Color.mixColors(0x2C0300, 0xCD0000, be.getProgress());
    }

    @Override
    protected SuperByteBuffer getOverlayBuffer(B be) {
        return CachedBuffers.partial(CUPartialModels.BI_SCROLL_DIODE, be.getBlockState());
    }
}
