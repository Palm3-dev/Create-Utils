package com.palm3.createutils.content.blocks.state_observer.behaviour_settings;

import com.llamalad7.mixinextras.lib.semver.ParseException;
import com.palm3.createutils.CUGuiTextures;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/*
    Used to define the behaviour of the observer, if it should detect a block placed, removed or both.
 */

public class DetectedActionMode {

    private static final List<Values> VALUES = new ArrayList<>(EnumSet.allOf(Values.class));
    private int currentValue;

    public DetectedActionMode(Values initialValue) {
        currentValue = initialValue.ordinal();
    }

    public Values getNextMode() {
        currentValue++;
        if (currentValue >= VALUES.size()) currentValue = 0;
        return VALUES.get(currentValue);
    }

    public Values getCurrentMode() {
        return VALUES.get(currentValue);
    }

    public enum Values {
        DETECT_PLACED("detect_placed", CUGuiTextures.BLOCK_PLACED_I),
        DETECT_REMOVED("detect_removed", CUGuiTextures.BLOCK_REMOVED_I),
        DETECT_BOTH("detect_both", CUGuiTextures.BLOCK_PLACED_REMOVED_I);

        private final String value;
        private final CUGuiTextures icon;

        Values(String value, CUGuiTextures icon) {
            this.value = value;
            this.icon = icon;
        }

        public String getValue() {
            return value;
        }

        public CUGuiTextures getIcon() {
            return icon;
        }

        public boolean isPlace() {
            return EnumSet.of(DETECT_PLACED, DETECT_BOTH).contains(this);
        }

        public boolean isRemove() {
            return EnumSet.of(DETECT_REMOVED, DETECT_BOTH).contains(this);
        }

        public static Values parse(String value) {
            if (value.equals(DETECT_BOTH.value))
                return DETECT_BOTH;

            if (value.equals(DETECT_PLACED.value))
                return DETECT_PLACED;

            if (value.equals(DETECT_REMOVED.value))
                return DETECT_REMOVED;

            throw new ParseException("Couldn't parse detected action mode value '" + value + "'");
        }
    }
}
