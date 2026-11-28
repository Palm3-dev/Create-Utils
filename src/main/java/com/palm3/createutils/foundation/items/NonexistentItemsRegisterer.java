package com.palm3.createutils.foundation.items;

import com.mojang.logging.LogUtils;
import com.palm3.createutils.CUMain;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.ArrayList;
import java.util.List;

/*
    Registers items for any block that doesn't have any in order to be used as filters.
 */

@EventBusSubscriber(modid = CUMain.MOD_ID)
public class NonexistentItemsRegisterer {

    private static final List<ResourceLocation> BLOCKS_WITH_REGISTERED_ITEMS = new ArrayList<>();
    private static final List<ResourceLocation> BLOCKS_EXCLUSIONS;

    private static final Fluid DEFAULT_FLUID = BuiltInRegistries.FLUID.get(BuiltInRegistries.FLUID.getDefaultKey());
    private static final Item DEFAULT_ITEM = BuiltInRegistries.ITEM.get(BuiltInRegistries.ITEM.getDefaultKey());

    private static ResourceLocation getId(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block);
    }

    // Registers items
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRegisterItems(RegisterEvent event) {
        if (!event.getRegistryKey().equals(BuiltInRegistries.ITEM.key()))
            return;

        for (Block block : BuiltInRegistries.BLOCK) {
            ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(block);

            // Skip manual block exclusions
            if (BLOCKS_EXCLUSIONS.contains(blockId))
                continue;

            // Skip if blockId is fluid
            if (BuiltInRegistries.FLUID.get(blockId) != DEFAULT_FLUID)
                continue;

            // Skip if blockId is existing item
            if (BuiltInRegistries.ITEM.get(blockId) != DEFAULT_ITEM)
                continue;

            // If block doesn't have an item, register item.
            if (block.asItem() == Items.AIR) {
                Item.Properties props = new Item.Properties()
                        .stacksTo(1)
                        .rarity(Rarity.UNCOMMON);
                NonexistentBlockItem blockItem = new NonexistentBlockItem(block, props);
                LogUtils.getLogger().info("Registering BlockItem for Block '{}' with same id", blockId);
                BLOCKS_WITH_REGISTERED_ITEMS.add(blockId);
                event.register(BuiltInRegistries.ITEM.key(), blockId, () -> blockItem);
            }
        }
    }

    // Adds models for previously registered items
    @SubscribeEvent
    public static void onRegisterModels(ModelEvent.ModifyBakingResult event) {
        for (ResourceLocation blockId : BLOCKS_WITH_REGISTERED_ITEMS) {
            BlockState state = BuiltInRegistries.BLOCK.get(blockId).defaultBlockState();
            ModelResourceLocation blockModelLocation = BlockModelShaper.stateToModelLocation(state);

            ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(BuiltInRegistries.ITEM.get(blockId));
            ModelResourceLocation itemModelLocation = new ModelResourceLocation(itemId, ModelResourceLocation.INVENTORY_VARIANT);

            BakedModel bakedModel = event.getModels().get(blockModelLocation);
            event.getModels().put(itemModelLocation, bakedModel);
        }
    }

    // Class created to distinguish block items that have been registered here.
    public static class NonexistentBlockItem extends BlockItem {
        public NonexistentBlockItem(Block block, Properties properties) {
            super(block, properties);
        }
    }

    static {
        BLOCKS_EXCLUSIONS = List.of(
                // Minecraft
                getId(Blocks.AIR),
                getId(Blocks.CAVE_AIR),
                getId(Blocks.VOID_AIR),
                getId(Blocks.BUBBLE_COLUMN),
                getId(Blocks.MOVING_PISTON),

                // Create
                ResourceLocation.parse("create:crushing_wheel_controller"),
                ResourceLocation.parse("create:fake_track"),

                // Immersive
                ResourceLocation.parse("immersiveengineering:cresote_fluid_block"),
                ResourceLocation.parse("immersiveengineering:plantoil_fluid_block"),
                ResourceLocation.parse("immersiveengineering:ethanol_fluid_block"),
                ResourceLocation.parse("immersiveengineering:biodiesel_fluid_block"),
                ResourceLocation.parse("immersiveengineering:high_power_biodiesel_fluid_block"),
                ResourceLocation.parse("immersiveengineering:concrete_fluid_block"),
                ResourceLocation.parse("immersiveengineering:herbicide_fluid_block"),
                ResourceLocation.parse("immersiveengineering:redstone_acid_fluid_block"),
                ResourceLocation.parse("immersiveengineering:acetaldehyde_fluid_block"),
                ResourceLocation.parse("immersiveengineering:phenolic_resin_fluid_block"),
                ResourceLocation.parse("immersiveengineering:toolbox_block"),

                // Railways (Create: Steam 'n' Rails)
                ResourceLocation.parse("railways:casing_collision"),

                // Strut your stuff
                ResourceLocation.parse("struts:girder_strut_structure"),

                // Create: Enchantable Machinery
                ResourceLocation.parse("createenchantablemachinery:enchantable_crushing_wheel_controller")
        );
    }
}
