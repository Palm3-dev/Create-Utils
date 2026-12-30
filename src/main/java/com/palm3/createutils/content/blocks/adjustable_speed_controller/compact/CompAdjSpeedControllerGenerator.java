package com.palm3.createutils.content.blocks.adjustable_speed_controller.compact;

import com.palm3.createutils.Helpers;
import com.simibubi.create.content.kinetics.base.AbstractEncasedShaftBlock;
import com.simibubi.create.foundation.data.SpecialBlockStateGen;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import com.tterrag.registrate.providers.RegistrateItemModelProvider;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.generators.ModelFile;

public class CompAdjSpeedControllerGenerator extends SpecialBlockStateGen {

    @Override
    protected int getYRotation(BlockState state) {
        return state.getValue(AbstractEncasedShaftBlock.AXIS) == Direction.Axis.X ? 90 : 0;
    }

    @Override
    protected int getXRotation(BlockState state) {
        return state.getValue(AbstractEncasedShaftBlock.AXIS) == Direction.Axis.Y ? 90 : 0;
    }

    @Override
    public <T extends Block> ModelFile getModel(DataGenContext<Block, T> ctx, RegistrateBlockstateProvider p, BlockState state) {
        ResourceLocation createModelLoc = ResourceLocation.fromNamespaceAndPath("create", "block/sequenced_gearshift/idle");
        String baseModLoc = "block/adjustable_speed_controller/compact/pwr_";
        ModelFile[] models = new ModelFile[6];
        for (int i = 0; i < 6; i++) {
            models[i] = p.models()
                    .withExistingParent(baseModLoc + i, createModelLoc)
                    .texture("4", Helpers.modRes(baseModLoc + i))
                    .renderType("cutout");
        }
        int index = switch (state.getValue(CompAdjSpeedControllerBlock.POWER)) {
            case 1, 2, 3 -> 1;
            case 4, 5, 6, 7 -> 2;
            case 8, 9, 10, 11 -> 3;
            case 12, 13, 14 -> 4;
            case 15 -> 5;
            default -> 0;
        };
        return models[index];
    }

    public static NonNullBiConsumer<DataGenContext<Item, BlockItem>, RegistrateItemModelProvider> itemModel() {
        return (c, p) -> p
                .withExistingParent(c.getName(), Helpers.modRes("block/adjustable_speed_controller/compact/pwr_0"));
    }
}
