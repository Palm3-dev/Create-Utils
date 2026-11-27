package com.palm3.createutils.content.blocks.state_observer.behaviour_settings;

import com.llamalad7.mixinextras.lib.semver.ParseException;
import com.palm3.createutils.CUGuiTextures;

import java.util.EnumSet;

public enum DetectedActionMode {
    DETECT_PLACED("detect_placed", CUGuiTextures.BLOCK_PLACED_I),
    DETECT_REMOVED("detect_removed", CUGuiTextures.BLOCK_REMOVED_I),
    DETECT_BOTH("detect_both", CUGuiTextures.BLOCK_PLACED_REMOVED_I);

    private final String value;
    private final CUGuiTextures icon;

    DetectedActionMode(String value, CUGuiTextures icon) {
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

    public static DetectedActionMode parse(String value) {
        if (value.equals(DETECT_BOTH.value))
            return DETECT_BOTH;

        if (value.equals(DETECT_PLACED.value))
            return DETECT_PLACED;

        if (value.equals(DETECT_REMOVED.value))
            return DETECT_REMOVED;

        throw new ParseException("Couldn't parse detected action mode value '" + value + "'");
    }
}
