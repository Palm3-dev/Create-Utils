package com.palm3.createutils.content.blocks.state_observer;

import com.mojang.logging.LogUtils;
import com.palm3.createutils.CUGuiTextures;
import com.palm3.createutils.content.blocks.state_observer.behaviour_settings.*;
import com.palm3.createutils.foundation.EnumSelector;
import com.palm3.createutils.register.CUBlocks;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.gui.widget.IconButton;
import com.simibubi.create.foundation.gui.widget.ScrollInput;
import com.simibubi.create.foundation.gui.widget.TooltipArea;
import net.createmod.catnip.gui.AbstractSimiScreen;
import net.createmod.catnip.gui.element.GuiGameElement;
import net.createmod.catnip.lang.FontHelper;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import javax.annotation.ParametersAreNonnullByDefault;

import java.util.List;

import static net.createmod.catnip.gui.widget.AbstractSimiWidget.HEADER_RGB;
import static net.createmod.catnip.gui.widget.AbstractSimiWidget.HINT_RGB;

@ParametersAreNonnullByDefault
public class StateObserverScreen extends AbstractSimiScreen {

    private static final ItemStack OBSERVER = CUBlocks.STATE_OBSERVER.asStack();

    private final StateObserverBlockEntity sobe;
    private final BlockProperties blockProps;

    private String targetProp;
    private String targetPValue;
    private final EnumSelector<DetectedActionMode> detectedActionMode;
    private final EnumSelector<FilteringMode> filteringMode;
    private boolean matchBlockFilter;

    private ScrollInput targetPropSetter;
    private ScrollInput targetPValueSetter;

    private IconButton detectedActionModeSetter;
    private TooltipArea detectedActionModeSetterArea;
    private IconButton filteringModeSetter;
    private TooltipArea filteringModeSetterArea;
    private IconButton confirmButton;

    private boolean displayReferenceBlock = false;  // Initially false to show changes
    private long lastDisplayChange;

    private final CUGuiTextures background;


    public StateObserverScreen(StateObserverBlockEntity sobe) {
        super(Component.translatable("create_utils.gui.state_observer.title"));
        background = CUGuiTextures.STATE_OBSERVER_BACKGROUND;

        this.sobe = sobe;
        blockProps = new BlockProperties(sobe.getTargetBlock());
        targetProp = sobe.targetProp;
        targetPValue = sobe.targetPValue;
        detectedActionMode = new EnumSelector<DetectedActionMode>(DetectedActionMode.class, DetectedActionMode.parse(sobe.detectActionMode));
        filteringMode = new EnumSelector<>(FilteringMode.class, getInitFilteringMode());
        matchBlockFilter = sobe.matchBlockFilter;
        if (sobe.getLevel() != null)
            lastDisplayChange = sobe.getLevel().getGameTime();

        blockProps.logProps();
        LogUtils.getLogger().info("detectedActionMode: {}", ((DetectedActionMode) detectedActionMode.getCurrent()).getValue());
        LogUtils.getLogger().info("filteringMode: {}", ((FilteringMode) filteringMode.getCurrent()).getValue());
        LogUtils.getLogger().info("matchBlockFilter: {}", matchBlockFilter);
    }

    @Override
    protected void init() {
        this.windowWidth = CUGuiTextures.STATE_OBSERVER_BACKGROUND.getWidth();
        this.windowHeight = CUGuiTextures.STATE_OBSERVER_BACKGROUND.getHeight();
        setWindowSize(windowWidth, windowHeight);
        setWindowOffset(0, 0);
        super.init();

        int x = guiLeft; // Horizontal
        int y = guiTop;  // Vertical

        // Target property
        targetPropSetter = new ScrollInput(x + 17, y + 25, 137, 16)  // Goes from 0 to number - 1
                .withRange(0, blockProps.getPropsNumber(false))
                .titled(Component.translatable("create_utils.gui.state_observer.target_property_scroll"))
                .addHint(Component.translatable("create_utils.gui.state_observer.target_property_hint"))
                .calling(i -> {
                    targetProp = blockProps.getProp(i);

                    // No props to filter and thus no value.
                    if (i == 0) {
                        targetPValueSetter.setState(0);
                        targetPValueSetter.withRange(0, 1);
                        targetPValue = BlockProperties.DONT_DETECT;
                        filteringMode.set(FilteringMode.DETECT_ONLY_BLOCK);
                        filteringModeSetter.setIcon(((FilteringMode) filteringMode.getCurrent()).getIcon());
                        return;
                    }

                    targetPValueSetter.withRange(0, blockProps.getPValuesNumber(targetProp, false));
                    targetPValueSetter.setState(1);
                    targetPValue = blockProps.getPValue(targetProp, 1);

                    if (filteringMode.getCurrent() == FilteringMode.DETECT_ONLY_BLOCK) {
                        filteringMode.set(FilteringMode.DETECT_PROPS_AND_BLOCK);
                        filteringModeSetter.setIcon(((FilteringMode) filteringMode.getCurrent()).getIcon());
                    }
                })
                .withStepFunction(sc -> 1)
                .setState(blockProps.getPropIndex(targetProp));

        // Target value
        targetPValueSetter = new ScrollInput(x + 17, y + 51, 137, 16)
                .withRange(0, blockProps.getPValuesNumber(targetProp, false))
                .titled(Component.translatable("create_utils.gui.state_observer.target_value_scroll"))
                .addHint(Component.translatable("create_utils.gui.state_observer.target_value_hint"))
                .calling(i -> targetPValue = blockProps.getPValue(targetProp, i))
                .withStepFunction(sc -> 1)
                .setState(blockProps.getPValueIndex(targetProp, targetPValue));

        // Detected action mode
        detectedActionModeSetter = new IconButton(x + 120, y + 83, ((DetectedActionMode) detectedActionMode.getCurrent()).getIcon());
        detectedActionModeSetter.withCallback(() -> {
            detectedActionModeSetter.setIcon(((DetectedActionMode) detectedActionMode.getNext()).getIcon());
        });

        detectedActionModeSetterArea = new TooltipArea(x + 120, y + 83, 18, 18);
        detectedActionModeSetterArea.withTooltip(getDetectedActionModeTooltip());

        // Filtering mode
        filteringModeSetter = new IconButton(x + 96, y + 83, ((FilteringMode) filteringMode.getCurrent()).getIcon());
        filteringModeSetter.withCallback(() -> {
            if (!blockProps.hasProperties()) {
                filteringModeSetter.setIcon(FilteringMode.DETECT_ONLY_BLOCK.getIcon());
                matchBlockFilter = true;
                return;
            }

            FilteringMode newMode = ((FilteringMode) filteringMode.getNext());
            filteringModeSetter.setIcon(newMode.getIcon());
            switch (newMode) {
                case DETECT_ONLY_BLOCK -> {
                    matchBlockFilter = true;
                    targetProp = BlockProperties.DONT_DETECT;
                    targetPValue = BlockProperties.DONT_DETECT;
                    targetPropSetter.setState(0);
                    targetPValueSetter.setState(0);
                }

                case DETECT_ONLY_PROPS -> {
                    matchBlockFilter = false;
                    if (targetPropSetter.getState() == 0) {
                        targetPropSetter.withRange(0, blockProps.getPropsNumber(false));
                        targetPropSetter.setState(1);
                        targetPValueSetter.withRange(0, blockProps.getPValuesNumber(blockProps.getProp(1), false));
                        targetPValueSetter.setState(1);
                    }
                    displayReferenceBlock = false;
                    if (sobe.getLevel() != null)
                        lastDisplayChange = sobe.getLevel().getGameTime();
                }

                case DETECT_PROPS_AND_BLOCK -> {
                    matchBlockFilter = true;
                    if (targetPropSetter.getState() == 0) {
                        targetPropSetter.withRange(0, blockProps.getPropsNumber(false));
                        targetPropSetter.setState(1);
                        targetPValueSetter.withRange(0, blockProps.getPValuesNumber(blockProps.getProp(1), false));
                        targetPValueSetter.setState(1);
                    }
                }
            }
            // Update scrolls
            targetPropSetter.onChanged();
            targetPValueSetter.onChanged();
        });

        filteringModeSetterArea = new TooltipArea(x + 96, y + 83, 18, 18);
        filteringModeSetterArea.withTooltip(getFilteringModeTooltip());

        // Confirm button
        confirmButton = new IconButton(x + 149, y + 83, AllIcons.I_CONFIRM);
        confirmButton.withCallback(this::onClose);

        addRenderableWidget(targetPropSetter);
        addRenderableWidget(targetPValueSetter);
        addRenderableWidget(detectedActionModeSetter);
        addRenderableWidget(filteringModeSetter);
        addRenderableWidget(confirmButton);
    }

    @Override
    public void removed() {
        /*if (LOG) {
            Logger log = LogUtils.getLogger();
            log.info("=== PACKET SETTINGS ===");
            log.info("Pos: {}", sobe.getBlockPos());
            log.info("TargetProp: {}", targetProp);
            log.info("TargetValue: {}", targetPValue);
            log.info("DetectedActionMode: {}", detectedActionMode.getCurrentMode().getValue());
            log.info("MatchBlockFilter: {}", matchBlockFilter);
            log.info("SCREEN-ONLY -> FilteringMode: {}", filteringMode.getCurrentMode().getValue());
        }*/

        CatnipServices.NETWORK.sendToServer(new StateObserverPacket(
                sobe.getBlockPos(),
                targetProp,
                targetPValue,
                ((DetectedActionMode) detectedActionMode.getCurrent()).getValue(),
                matchBlockFilter
        ));
    }

    @Override
    protected void renderWindow(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        int x = guiLeft;
        int y = guiTop;

        // Render buttons tooltips
        detectedActionModeSetterArea.withTooltip(getDetectedActionModeTooltip());
        detectedActionModeSetterArea.render(graphics, mouseX, mouseY, partialTicks);
        filteringModeSetterArea.withTooltip(getFilteringModeTooltip());
        filteringModeSetterArea.render(graphics, mouseX, mouseY, partialTicks);

        background.render(graphics, guiLeft, guiTop);

        // GUI title
        graphics.drawString(
                font,
                title,
                x + background.getWidth() / 2 - font.width(title) / 2 - 4,
                y + 4,
                0x592424,
                false
        );

        // Current target property
        graphics.drawString(
                font,
                translate(targetProp),
                x + 23,
                y + 29,
                0xFCFCEB,
                true
        );

        // Current target value
        graphics.drawString(
                font,
                translate(targetPValue),
                x + 23,
                y + 55,
                0xFCFCEB,
                true
        );

        // Observer block render
        GuiGameElement.of(OBSERVER).<GuiGameElement.GuiRenderBuilder>at(x + background.getWidth() + 6, y + background.getHeight() - 54, -200)
                .scale(5)
                .render(graphics);

        // Target block stack render
        GuiGameElement.of(getTargetBlockStack()).<GuiGameElement.GuiRenderBuilder>at(x + 13, y + 84, 0).render(graphics);

        if (sobe.getLevel() != null) {
            if (sobe.getLevel().getGameTime() - lastDisplayChange >= 50) {
                displayReferenceBlock = !displayReferenceBlock;
                lastDisplayChange = sobe.getLevel().getGameTime();
            }
        }

        // Target block tooltip
        if ((mouseX > x + 13 && mouseX <= x + 29) && (mouseY > y + 84 && mouseY <= y + 100)) {
            graphics.renderTooltip(
                    font,
                    getTargetBlockTooltip(),
                    mouseX, mouseY
            );
        }
    }

    private FilteringMode getInitFilteringMode() {
        if (sobe.getTargetBlock() == StateObserverBlockEntity.AIR)
            return FilteringMode.DETECT_ONLY_BLOCK;
        if (!sobe.matchBlockFilter)
            return FilteringMode.DETECT_ONLY_PROPS;
        return BlockProperties.isValid(sobe.targetProp) ? FilteringMode.DETECT_PROPS_AND_BLOCK : FilteringMode.DETECT_ONLY_BLOCK;
    }

    private ItemStack getTargetBlockStack() {
        Block targetBlock = sobe.getTargetBlock();
        if (targetBlock == StateObserverBlockEntity.AIR)
            return new ItemStack(Blocks.BARRIER);
        if (this.matchBlockFilter)
            return new ItemStack(targetBlock);
        return displayReferenceBlock ? new ItemStack(targetBlock) : new ItemStack(Blocks.STRUCTURE_VOID);
    }

    private Component getTargetBlockTooltip() {
        if (sobe.getTargetBlock() == StateObserverBlockEntity.AIR)
            return Component
                    .translatable("create_utils.gui.state_observer.no_selected_target_block_hint")
                    .withColor(0xE00000);  // Red
        if (this.matchBlockFilter)
            return Component.translatable("create_utils.gui.state_observer.target_block_hint");

        Style style = FontHelper.Palette.GREEN.primary();
        return displayReferenceBlock ? Component.translatable("create_utils.gui.state_observer.any_target_block_specific_hint").withStyle(style)
                : Component.translatable("create_utils.gui.state_observer.any_target_block_general_hint").withStyle(style);
    }

    private Component translate(String propOrValue) {
        return switch (propOrValue) {
            case BlockProperties.CANT_DETECT -> Component.translatable("create_utils.gui.state_observer.block_properties.internal_cannot_detect");
            case BlockProperties.DONT_DETECT -> Component.translatable("create_utils.gui.state_observer.block_properties.internal_detect_disabled");
            case BlockProperties.NOT_SET -> Component.translatable("create_utils.gui.state_observer.block_properties.internal_still_not_set");
            default -> Component.literal(propOrValue);
        };
    }

    private List<Component> getDetectedActionModeTooltip() {
        MutableComponent description = switch (((DetectedActionMode) detectedActionMode.getCurrent())) {
            case DETECT_PLACED -> Component.translatable("create_utils.gui.state_observer.detected_action_mode_setter.detect_placed");
            case DETECT_REMOVED -> Component.translatable("create_utils.gui.state_observer.detected_action_mode_setter.detect_removed");
            case DETECT_BOTH -> Component.translatable("create_utils.gui.state_observer.detected_action_mode_setter.detect_both");
        };

        return List.of(
                Component
                        .translatable("create_utils.gui.state_observer.detected_action_mode_setter.title")
                        .withStyle(s -> s.withColor(HEADER_RGB.getRGB())),
                description
                        .withStyle(s -> s.withColor(HINT_RGB.getRGB()))
        );
    }

    private List<Component> getFilteringModeTooltip() {
        MutableComponent description = switch ((FilteringMode) filteringMode.getCurrent()) {
            case DETECT_ONLY_PROPS -> Component.translatable("create_utils.gui.state_observer.filtering_mode_setter.detect_only_props");
            case DETECT_PROPS_AND_BLOCK -> Component.translatable("create_utils.gui.state_observer.filtering_mode_setter.detect_props_block");
            case DETECT_ONLY_BLOCK -> Component.translatable("create_utils.gui.state_observer.filtering_mode_setter.detect_only_block");
        };

        return List.of(
                Component
                        .translatable("create_utils.gui.state_observer.filtering_mode_setter.title")
                        .withStyle(s -> s.withColor(HEADER_RGB.getRGB())),
                description
                        .withStyle(s -> s.withColor(HINT_RGB.getRGB()))
        );
    }
}