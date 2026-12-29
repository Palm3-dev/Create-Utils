package com.palm3.createutils.register;

import com.mojang.logging.LogUtils;
import com.palm3.createutils.CUMain;
import com.palm3.createutils.config.CUConfigs;
import com.palm3.createutils.foundation.items.NonexistentItemsRegisterer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CUTabs {
    public static final DeferredRegister<CreativeModeTab> CU_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CUMain.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB = CU_TABS
            .register("main_creative_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.create_utils.main_creative_tab"))
                    .icon(CUItems.SCREWDRIVER::asStack)
                    .displayItems((params, output) -> {
                        output.accept(CUItems.SCREWDRIVER);
                        output.accept(CUBlocks.ADJ_SPEED_CONTROLLER_COMPACT.asItem());
                        output.accept(CUBlocks.STATE_OBSERVER.asItem());
                        output.accept(CUBlocks.ANALOG_REDSTONE_INVERTER.asItem());
                        output.accept(CUBlocks.PULSE_COUNTER.asItem());
                        output.accept(CUBlocks.FULLY_TRANSPARENT_GLASS.asItem());
                        output.accept(CUBlocks.EMERGENCY_LAMP.asItem());
                        if (ModList.get().isLoaded("dndecor"))
                            output.accept(CUBlocks.REDSTONE_DIAGONAL_GIRDER.asItem());
                    })
                    .build()
            );

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> NONEXISTENT_ITEMS_TAB = CU_TABS
            .register("nonexistent_items_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.create_utils.nonexistent_items_tab"))
                    .icon(() -> new ItemStack(Items.BARRIER))
                    .displayItems((params, output) -> {
                        if (!CUConfigs.client().nonexistentItemsTab.get())
                            return;

                        LogUtils.getLogger().info("reaches, val: {}", CUConfigs.client().nonexistentItemsTab.get());

                        for (Item item : BuiltInRegistries.ITEM) {
                            if (item instanceof NonexistentItemsRegisterer.NonexistentBlockItem) {
                                output.accept(item);
                            }
                        }
                    })
                    .build()
            );
}
