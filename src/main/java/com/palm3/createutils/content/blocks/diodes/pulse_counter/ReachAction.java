package com.palm3.createutils.content.blocks.diodes.pulse_counter;

import com.palm3.createutils.CUIcons;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.INamedIconOptions;
import com.simibubi.create.foundation.gui.AllIcons;

public enum ReachAction implements INamedIconOptions {
    TURN_ON(CUIcons.I_RISING_EDGE, "block.create_utils.pulse_counter.reach_action.turn_on"),  // Is this balanced or remove and use latch from Create?
    TURN_OFF(CUIcons.I_FALLING_EDGE, "block.create_utils.pulse_counter.reach_action.turn_off"),
    SWITCH_STATE(AllIcons.I_FLIP, "block.create_utils.pulse_counter.reach_action.switch_state"),  // Is this balanced or remove and use toggle latch from Create?
    INCREMENT_TO_15_THEN_JUMP_TO_0(CUIcons.I_INCREMENT_THEN_FALL, "block.create_utils.pulse_counter.reach_action.increment_15_then_0"),
    INCREMENT_TO_15_THEN_DECREMENT_TO_0(CUIcons.I_INCREMENT_THEN_DECREMENT, "block.create_utils.pulse_counter.reach_action.increment_15_then_decrement_0"),
    JUMP_TO_15_THEN_DECREMENT_TO_0(CUIcons.I_JUMP_THEN_DECREMENT, "block.create_utils.pulse_counter.reach_action.jump_15_then_decrement_0"),
    SEND_PULSE_HIGH(CUIcons.I_PULSE_HIGH, "block.create_utils.pulse_counter.reach_action.send_pulse_high"),
    SEND_PULSE_LOW(CUIcons.I_PULSE_LOW, "block.create_utils.pulse_counter.reach_action.send_pulse_low");

    private final AllIcons icon;
    private final String translationKey;

    ReachAction(AllIcons icon, String translationKey) {
        this.icon = icon;
        this.translationKey = translationKey;
    }

    @Override
    public AllIcons getIcon() {
        return icon;
    }

    @Override
    public String getTranslationKey() {
        return translationKey;
    }
}
