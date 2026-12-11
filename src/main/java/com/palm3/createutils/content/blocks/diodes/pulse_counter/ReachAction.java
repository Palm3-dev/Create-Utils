package com.palm3.createutils.content.blocks.diodes.pulse_counter;

public enum ReachAction {
    TURN_ON,  // Is this balanced or remove and use latch from Create?
    SWITCH_STATE,  // Is this balanced or remove and use toggle latch from Create?
    INCREMENT_TO_15_THEN_JUMP_TO_0,
    INCREMENT_TO_15_THEN_DECREMENT_TO_0,
    JUMP_TO_15_THEN_DECREMENT_TO_0,
    SEND_PULSE;

    ReachAction() {}
}
