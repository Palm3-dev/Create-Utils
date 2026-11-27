package com.palm3.createutils.content.blocks.state_observer.behaviour_settings;

import com.llamalad7.mixinextras.lib.semver.ParseException;
import com.palm3.createutils.CUGuiTextures;

public enum FilteringMode {
    DETECT_ONLY_PROPS("detect_only_props", CUGuiTextures.GRASS_SNOW_I),
    DETECT_PROPS_AND_BLOCK("detect_props_block", CUGuiTextures.GRASS_PLANKS_SNOW_I),
    DETECT_ONLY_BLOCK("detect_only_block", CUGuiTextures.GRASS_PLANKS_I);

    private final String value;
    private final CUGuiTextures icon;

    FilteringMode(String value, CUGuiTextures icon) {
        this.value = value;
        this.icon = icon;
    }

    public String getValue() {
        return value;
    }

    public CUGuiTextures getIcon() {
        return icon;
    }

    public static FilteringMode parse(String value) {
        if (value.equals(DETECT_ONLY_PROPS.value))
            return DETECT_ONLY_PROPS;

        if (value.equals(DETECT_ONLY_BLOCK.value))
            return DETECT_ONLY_BLOCK;

        if (value.equals(DETECT_PROPS_AND_BLOCK.value))
            return DETECT_PROPS_AND_BLOCK;

        throw new ParseException("Couldn't parse filtering mode value '" + value + "'");
    }
}
