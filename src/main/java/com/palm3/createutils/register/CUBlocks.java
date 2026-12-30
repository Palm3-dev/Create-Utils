package com.palm3.createutils.register;

import com.palm3.createutils.Helpers;
import com.palm3.createutils.config.CUStress;
import com.palm3.createutils.content.blocks.RedstoneDiagonalGirderBlock;
import com.palm3.createutils.content.blocks.adjustable_speed_controller.compact.CompAdjSpeedControllerBlock;
import com.palm3.createutils.content.blocks.adjustable_speed_controller.compact.CompAdjSpeedControllerGenerator;
import com.palm3.createutils.content.blocks.diodes.AnalogInverterBlock;
import com.palm3.createutils.content.blocks.diodes.pulse_counter.PulseCounterBlock;
import com.palm3.createutils.content.blocks.emergency_lamp.EmergencyLampBlock;
import com.palm3.createutils.content.blocks.emergency_lamp.EmergencyLampGenerator;
import com.palm3.createutils.content.blocks.state_observer.StateObserverBlock;
import com.palm3.createutils.foundation.blocks.diodes.CustomDiodeBlock;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllTags;
import com.simibubi.create.foundation.data.SharedProperties;
import com.simibubi.create.foundation.item.ItemDescription;
import com.tterrag.registrate.util.entry.BlockEntry;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;

import static com.palm3.createutils.CUMain.*;
import static com.palm3.createutils.Helpers.cPlates;
import static com.palm3.createutils.Helpers.modRes;
import static com.simibubi.create.foundation.data.ModelGen.customItemModel;
import static com.simibubi.create.foundation.data.TagGen.axeOrPickaxe;
import static com.tterrag.registrate.providers.RegistrateRecipeProvider.has;

public class CUBlocks {

	public static final BlockEntry<CompAdjSpeedControllerBlock> ADJ_SPEED_CONTROLLER_COMPACT = CU_REGISTRATE
			.block("adjustable_speed_controller_compact", CompAdjSpeedControllerBlock::new)
			.initialProperties(SharedProperties::stone)
			.properties(p -> p.noOcclusion().mapColor(MapColor.TERRACOTTA_BROWN))
			.transform(CUStress.setNoImpact())
			.transform(axeOrPickaxe())
			.blockstate(new CompAdjSpeedControllerGenerator()::generate)
			.item()
			.model(CompAdjSpeedControllerGenerator.itemModel())
			.recipe((c, p) -> ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, c.get())
						.pattern("bc ")
						.pattern("t  ")
						.define('b', AllBlocks.BRASS_CASING)
						.define('c', AllBlocks.COGWHEEL)
						.define('t', AllItems.ELECTRON_TUBE)
						.unlockedBy("has_electron_tube", has(AllItems.ELECTRON_TUBE))
						.save(p))
			.build()
			.onRegisterAfter(Registries.ITEM, v -> ItemDescription.useKey(v, "block.create_utils.adjustable_speed_controller_compact"))
			.lang("Compact Adjustable Speed Controller")
			.register();

	public static final BlockEntry<StateObserverBlock> STATE_OBSERVER = CU_REGISTRATE
			.block("state_observer", StateObserverBlock::new)
			.initialProperties(SharedProperties::stone)
			.properties(p -> p.mapColor(MapColor.TERRACOTTA_YELLOW))
			.transform(axeOrPickaxe())
			.blockstate((c, p) -> {
				ModelFile powered = p.models().getExistingFile(Helpers.modRes("block/state_observer/powered"));
				ModelFile unpowered = p.models().getExistingFile(Helpers.modRes("block/state_observer/unpowered"));

				p.getVariantBuilder(c.getEntry()).forAllStates(state -> {
					Direction hFacing = state.getValue(StateObserverBlock.H_FACING);
					AttachFace target = state.getValue(StateObserverBlock.TARGET);
					ModelFile model = state.getValue(StateObserverBlock.POWERED) ? powered : unpowered;

					int xRot = switch (target) {
						case WALL -> 0;
						case FLOOR -> 90;
						case CEILING -> -90;
					};

					int yRot = switch (hFacing) {
						case EAST -> 90;
						case SOUTH -> 180;
						case WEST -> 270;
						default -> 0;
					};

					return ConfiguredModel.builder().modelFile(model).rotationY(yRot).rotationX(xRot).build();
				});
			})
			.item()
			.model((c, p) -> p.blockItem(c::get, "/unpowered"))
			.recipe((c, p) -> ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, c.get())
					.pattern(" s ")
					.pattern(" e ")
					.pattern(" o ")
					.define('s', cPlates("brass"))
					.define('e', AllItems.ELECTRON_TUBE)
					.define('o', Items.OBSERVER)
					.unlockedBy("has_electron_tube", has(AllItems.ELECTRON_TUBE))
					.save(p)
			)
			.build()
			.onRegisterAfter(Registries.ITEM, b -> ItemDescription.useKey(b.asItem(), "block.create_utils.state_observer"))
			.register();

	public static final BlockEntry<AnalogInverterBlock> ANALOG_REDSTONE_INVERTER = CU_REGISTRATE
			.block("analog_redstone_inverter", AnalogInverterBlock::new)
			.initialProperties(() -> Blocks.REPEATER)
			.transform(axeOrPickaxe())
			.blockstate((c, p) -> {
				ModelFile offHasIn = p.models().getExistingFile(modRes("block/diodes/inverter/off_has_in"));
				ModelFile onHasIn = p.models().getExistingFile(modRes("block/diodes/inverter/on_has_in"));
				ModelFile onNoIn = p.models().getExistingFile(modRes("block/diodes/inverter/on_no_in"));
				p.getVariantBuilder(c.getEntry()).forAllStates(state -> {
					int outPower = state.getValue(AnalogInverterBlock.OUTPUT_POWER);
					boolean hasInput = state.getValue(AnalogInverterBlock.HAS_INPUT_POWER);
					int yRot = switch (state.getValue(AnalogInverterBlock.H_FACING)) {
						case EAST -> 90;
						case SOUTH -> 180;
						case WEST -> 270;
						default -> 0;
					};
					ModelFile model;
					if (hasInput && outPower > 0)
						model = onHasIn;
					else if (!hasInput && outPower > 0)
						model = onNoIn;
					else  // hasInput && outPower == 0, both sides off cannot happen.
						model = offHasIn;
					return ConfiguredModel.builder().modelFile(model).rotationY(yRot).build();
				});
			})
			.item()
			.recipe((c, p) -> ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, c.get())
					.pattern(" c ")
					.pattern("sss")
					.define('c', Items.COMPARATOR)
					.define('s', Helpers.neoTag("stones"))
					.unlockedBy("has_comparator", has(Items.COMPARATOR))
					.save(p))
			.model((c, p) -> p.withExistingParent(c.getName(), modRes("block/diodes/inverter/item")))
			.build()
			.onRegisterAfter(Registries.ITEM, b -> ItemDescription.useKey(b.asItem(), "block.create_utils.analog_redstone_inverter"))
			.register();

	public static final BlockEntry<PulseCounterBlock> PULSE_COUNTER = CU_REGISTRATE
			.block("pulse_counter", PulseCounterBlock::new)
			.initialProperties(() -> Blocks.REPEATER)
			.blockstate((c,p) -> {
				ModelFile offNoIn = p.models().getExistingFile(modRes("block/diodes/pulse_counter/off_no_in"));
				ModelFile onNoIn = p.models().getExistingFile(modRes("block/diodes/pulse_counter/on_no_in"));
				ModelFile offHasIn = p.models().getExistingFile(modRes("block/diodes/pulse_counter/off_has_in"));
				ModelFile onHasIn = p.models().getExistingFile(modRes("block/diodes/pulse_counter/on_has_in"));
				p.getVariantBuilder(c.get()).forAllStates(state -> {
					boolean powering = state.getValue(PulseCounterBlock.OUTPUT_POWER) > 0;
					boolean powered = state.getValue(CustomDiodeBlock.HAS_INPUT_POWER);
					ModelFile model;

					if (powered && powering)
						model = onHasIn;
					else if (powered)
						model = offHasIn;
					else if (powering)
						model = onNoIn;
					else model = offNoIn;

					int yRot = switch (state.getValue(PulseCounterBlock.H_FACING)) {
                        case SOUTH -> 180;
                        case EAST -> 90;
                        case WEST -> 270;
                        default -> 0;
					};
					return ConfiguredModel.builder().modelFile(model).rotationY(yRot).build();
				});
			})
			.item()
			.recipe((c, p) -> ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, c.get())
					.pattern(" q ")
					.pattern("rbt")
					.pattern("sss")
					.define('q', AllItems.ROSE_QUARTZ)
					.define('r', Items.REDSTONE)
					.define('b', Helpers.cPlates("brass"))
					.define('t', Items.REDSTONE_TORCH)
					.define('s', Helpers.neoTag("stones"))
					.unlockedBy("has_rose_quartz", has(AllItems.ROSE_QUARTZ))
					.save(p))
			.model((c,p) -> p.withExistingParent(c.getName(), modRes("block/diodes/pulse_counter/item")))
			.build()
			.register();

	public static final BlockEntry<RedstoneDiagonalGirderBlock> REDSTONE_DIAGONAL_GIRDER = CU_REGISTRATE
			.block("redstone_diagonal_girder", RedstoneDiagonalGirderBlock::new)
			.initialProperties(SharedProperties::softMetal)
			.properties(p -> p.mapColor(MapColor.COLOR_GRAY).sound(SoundType.NETHERITE_BLOCK))
			.blockstate((c, p) -> {
				ModelFile blockUnpowered = p.models().getExistingFile(modRes("block/redstone_diagonal_girder/block"));
				ModelFile blockUpUnpowered = p.models().getExistingFile(modRes("block/redstone_diagonal_girder/block_up"));
				ModelFile blockPowered = p.models().getExistingFile(modRes("block/redstone_diagonal_girder/block_powered"));
				ModelFile blockUpPowered = p.models().getExistingFile(modRes("block/redstone_diagonal_girder/block_up_powered"));
				p.getVariantBuilder(c.get()).forAllStates(state -> {
					ModelFile model;
					if (state.getValue(RedstoneDiagonalGirderBlock.OUT_POWER) > 0)
						model = state.getValue(RedstoneDiagonalGirderBlock.FACING_UP) ? blockUpPowered : blockPowered;
					else model = state.getValue(RedstoneDiagonalGirderBlock.FACING_UP) ? blockUpUnpowered : blockUnpowered;

					int yRot = switch (state.getValue(RedstoneDiagonalGirderBlock.H_FACING)) {
						case NORTH -> 270;
						case SOUTH -> 90;
						case WEST -> 180;
						default -> 0;
					};
					return ConfiguredModel.builder().modelFile(model).rotationY(yRot).build();
				});
			})
			.item()
			.transform(customItemModel())
			.register();

	public static final BlockEntry<TransparentBlock> FULLY_TRANSPARENT_GLASS = CU_REGISTRATE
			.block("fully_transparent_glass", TransparentBlock::new)
			.initialProperties(() -> Blocks.GLASS)
			.blockstate((c, p) -> p.simpleBlock(c.get(), p.models().getExistingFile(modRes("block/fully_transparent_glass"))))
			.item()
			.model((c, p) -> p.
					withExistingParent(c.getName(), modRes("block/fully_transparent_glass"))
					.texture("0", modRes("item/fully_transparent_glass"))
					.renderType("translucent"))
			.recipe((c, p) -> ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, c.get())
					.requires(Items.GLASS)
					.unlockedBy("has_glass", has(Items.GLASS))
					.save(p))
			.build()
			.register();

	public static final BlockEntry<Block> INDESTRUCTIBLE_TEST_BLOCK = CU_REGISTRATE
			.block("indestructible_test_block", Block::new)
			.tag(AllTags.AllBlockTags.WRENCH_PICKUP.tag)
			.blockstate((c, p) -> {})
			.item()
			.model((c, p) -> {})
			.build()
			.lang("Only breaks with wrench, even in creative")
			.register();

	public static final BlockEntry<EmergencyLampBlock> EMERGENCY_LAMP = CU_REGISTRATE
			.block("emergency_lamp", EmergencyLampBlock::new)
			.initialProperties(() -> Blocks.LANTERN)
			.blockstate(new EmergencyLampGenerator()::generate)
			.item()
			.transform(customItemModel())
			.register();

    public static void register() {}
}
