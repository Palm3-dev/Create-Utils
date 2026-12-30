package com.palm3.createutils.register;

import static com.palm3.createutils.CUMain.CU_REGISTRATE;

public class CULangs {

    private static void add(String key, String value) {
        CU_REGISTRATE.addRawLang(key, value);
    }

    public static void register() {
        // TABS - Main tab
        add("itemGroup.create_utils.main_creative_tab", "Create: Utils");
        add("itemGroup.create_utils.nonexistent_items_tab", "Non-existent Items");

        // BLOCKS - All adjustable speed controllers
        add("block.create_utils.adjustable_speed_controllers.output_rotation_direction", "Output Rotation Direction");

        // BLOCKS - Compact Adjustable Speed Controller
        add("block.create_utils.adjustable_speed_controller_compact.tooltip.summary", "A compact _Speed Controller_ with settable direction.");
        add("block.create_utils.adjustable_speed_controller_compact.tooltip.condition1", "When analog powered");
        add("block.create_utils.adjustable_speed_controller_compact.tooltip.behaviour1", "Regulates speed from 0 to _input speed_ minus one _speed step._");

        // ITEMS - Screwdriver
        add("item.create_utils.screwdriver.tooltip.summary", "Multi-purpose tool for in-depth _Create_ configurations.");
        add("item.create_utils.screwdriver.tooltip.condition1", "When used on Blocks");
        add("item.create_utils.screwdriver.tooltip.behaviour1", "Selects the clicked block.");
        add("item.create_utils.screwdriver.tooltip.condition2", "When used on Block Filters");
        add("item.create_utils.screwdriver.tooltip.behaviour2", "Sets the _block filter_ to the previously selected one.");
        add("item.create_utils.screwdriver.tooltip.condition3", "When scrolling on generators");
        add("item.create_utils.screwdriver.tooltip.behaviour3", "_Increments_ or _decrements_ the eventual _generator speed._");
        add("item.create_utils.screwdriver.tooltip.condition4", "When right-clicked on generators");
        add("item.create_utils.screwdriver.tooltip.behaviour4", "_Sets_ the modified _speed_ value.");
        add("item.create_utils.screwdriver.tooltip.condition5", "When left-clicked on generators");
        add("item.create_utils.screwdriver.tooltip.behaviour5", "_Reverses_ the rotation direction.");
        add("item.create_utils.screwdriver.normal_tooltip.targeted_block", "Target:");

        // BLOCK, BLOCK_ITEM and GUI - State Observer
        add("block.create_utils.state_observer.target_block_filter", "Target Block");
        add("create_utils.gui.state_observer.title", "Observer Config");
        add("create_utils.gui.state_observer.block_properties.internal_detect_disabled", "Ignore");
        add("create_utils.gui.state_observer.block_properties.internal_cannot_detect", "Target has no props!");
        add("create_utils.gui.state_observer.block_properties.internal_still_not_set", "No target selected!");
        add("create_utils.gui.state_observer.target_block_hint", "Currently selected target");
        add("create_utils.gui.state_observer.no_selected_target_block_hint", "No target selected.");
        add("create_utils.gui.state_observer.any_target_block_general_hint", "Only props need to match");
        add("create_utils.gui.state_observer.any_target_block_specific_hint", "Reference target block");
        add("create_utils.gui.state_observer.target_property_scroll", "Target Property");
        add("create_utils.gui.state_observer.target_property_hint", "The property of the selected block you want to detect. You can disable it.");
        add("create_utils.gui.state_observer.target_value_scroll", "Target Property Value");
        add("create_utils.gui.state_observer.target_value_hint", "The property value of the selected block you want to detect. You can disable it.");
        add("create_utils.gui.state_observer.detected_action_mode_setter.title", "Detected action");
        add("create_utils.gui.state_observer.detected_action_mode_setter.detect_placed", "Only detects placed blocks.");
        add("create_utils.gui.state_observer.detected_action_mode_setter.detect_removed", "Only detects removed blocks.");
        add("create_utils.gui.state_observer.detected_action_mode_setter.detect_both", "Detects both placed and removed blocks.");
        add("create_utils.gui.state_observer.filtering_mode_setter.title", "Filtering mode");
        add("create_utils.gui.state_observer.filtering_mode_setter.detect_only_props", "Only properties need to match, block type is ignored.");
        add("create_utils.gui.state_observer.filtering_mode_setter.detect_props_block", "Both properties and block need to match.");
        add("create_utils.gui.state_observer.filtering_mode_setter.detect_only_block", "Only block needs to match.");
        add("block.create_utils.state_observer.tooltip.summary", "A powerful block state observer.");
        add("block.create_utils.state_observer.tooltip.condition1", "When right-clicked");
        add("block.create_utils.state_observer.tooltip.behaviour1", "Opens the configuration screen.");

        // BLOCK, BLOCK_ITEM - Analog Redstone Inverter
        add("block.create_utils.analog_redstone_inverter.tooltip.summary", "_Inverts_ the input redstone _power_ level.");

        // BLOCK, BLOCK_ITEM - Pulse Counter
        add("block.create_utils.pulse_counter.target_pulses", "Target Pulses");
        add("block.create_utils.pulse_counter.reach_action", "Reach Action");
        add("block.create_utils.pulse_counter.reach_action.turn_on", "Turn on - Active HIGH");
        add("block.create_utils.pulse_counter.reach_action.turn_off", "Turn off");
        add("block.create_utils.pulse_counter.reach_action.switch_state", "Switch state (0/15)");
        add("block.create_utils.pulse_counter.reach_action.increment_15_then_0", "Rise then 0");
        add("block.create_utils.pulse_counter.reach_action.increment_15_then_decrement_0", "Rise then fall");
        add("block.create_utils.pulse_counter.reach_action.jump_15_then_decrement_0", "15 then fall");
        add("block.create_utils.pulse_counter.reach_action.send_pulse_high", "Send pulse (HIGH)");
        add("block.create_utils.pulse_counter.reach_action.send_pulse_low", "Send pulse (LOW)");
    }
}
