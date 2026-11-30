package com.palm3.createutils.content.blocks.state_observer.behaviour_settings;

import com.llamalad7.mixinextras.lib.semver.ParseException;
import com.palm3.createutils.CUIcons;

public enum FilteringMode {
    DETECT_ONLY_PROPS("detect_only_props", CUIcons.I_GRASS_SNOW),
    DETECT_PROPS_AND_BLOCK("detect_props_block", CUIcons.I_GRASS_PLANKS_SNOW),
    DETECT_ONLY_BLOCK("detect_only_block", CUIcons.I_GRASS_PLANKS);

    private final String value;
    private final CUIcons icon;

    FilteringMode(String value, CUIcons icon) {
        this.value = value;
        this.icon = icon;
    }

    public String getValue() {
        return value;
    }

    public CUIcons getIcon() {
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
