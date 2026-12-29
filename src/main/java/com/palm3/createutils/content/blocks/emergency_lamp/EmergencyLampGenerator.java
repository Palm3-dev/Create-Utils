package com.palm3.createutils.content.blocks.emergency_lamp;

import com.palm3.createutils.Helpers;
import com.simibubi.create.foundation.data.SpecialBlockStateGen;
import com.tterrag.registrate.providers.DataGenContext;
import com.tterrag.registrate.providers.RegistrateBlockstateProvider;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.neoforged.neoforge.client.model.generators.ModelFile;

public class EmergencyLampGenerator extends SpecialBlockStateGen {

    public static <T extends Block> ModelFile up(DataGenContext<Block, T> ctx, RegistrateBlockstateProvider prov, int lightLevel) {
        if (lightLevel == 0)
            return prov.models().getExistingFile(Helpers.modRes("block/emergency_lamp/up"));
        return prov.models().withExistingParent(ctx.getName() +"/" + "up_powered", Helpers.modRes("block/emergency_lamp/up"))
                .texture("0", Helpers.modRes("block/emergency_lamp/powered"))
                .texture("particle", Helpers.modRes("block/emergency_lamp/powered"));
    }

    public static <T extends Block> ModelFile center(DataGenContext<Block, T> ctx, RegistrateBlockstateProvider prov, int lightLevel) {
        if (lightLevel == 0)
            return prov.models().getExistingFile(Helpers.modRes("block/emergency_lamp/center"));
        return prov.models().withExistingParent(ctx.getName() +"/" + "center_powered", Helpers.modRes("block/emergency_lamp/center"))
                .texture("0", Helpers.modRes("block/emergency_lamp/powered"))
                .texture("particle", Helpers.modRes("block/emergency_lamp/powered"));
    }

    public static <T extends Block> ModelFile down(DataGenContext<Block, T> ctx, RegistrateBlockstateProvider prov, int lightLevel) {
        if (lightLevel == 0)
            return prov.models().getExistingFile(Helpers.modRes("block/emergency_lamp/down"));
        return prov.models().withExistingParent(ctx.getName() +"/" + "down_powered", Helpers.modRes("block/emergency_lamp/down"))
                .texture("0", Helpers.modRes("block/emergency_lamp/powered"))
                .texture("particle", Helpers.modRes("block/emergency_lamp/powered"));
    }

    @Override
    protected int getXRotation(BlockState state) {
        AttachFace attachFace = state.getValue(EmergencyLampBlock.ATTACH_FACE);
        if (attachFace == AttachFace.CEILING)
            return 90;
        if (attachFace == AttachFace.FLOOR)
            return 270;
        return 0;
    }

    @Override
    protected int getYRotation(BlockState state) {
        return switch (state.getValue(EmergencyLampBlock.H_FACING)) {
            case SOUTH -> 180;
            case EAST -> 90;
            case WEST -> 270;
            default -> 0;
        };
    }

    @Override
    public <T extends Block> ModelFile getModel(DataGenContext<Block, T> ctx, RegistrateBlockstateProvider prov, BlockState state) {
        BlockAlignment alignment = state.getValue(EmergencyLampBlock.ALIGNMENT);
        int light = state.getValue(EmergencyLampBlock.LIGHT_LEVEL);
        return switch (alignment) {
            case UP -> up(ctx, prov, light);
            case CENTER -> center(ctx, prov, light);
            case DOWN -> down(ctx, prov, light);
        };
    }
}
