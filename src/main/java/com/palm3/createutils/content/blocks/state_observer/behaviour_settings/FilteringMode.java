package com.palm3.createutils.content.blocks.state_observer.behaviour_settings;

import com.llamalad7.mixinextras.lib.semver.ParseException;
import com.palm3.createutils.CUGuiTextures;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/*
    Used to define the behaviour of the observer filters.
    - DETECT_ONLY_PROPS will detect IF the props match, the block doesn't need to match filter, just have the property (and eventual value).
    - DETECT_PROPS_AND_BLOCK will detect IF the block matches the filter and the properties (plus eventual value).
    - DETECT_ONLY_BLOCK will detect IF the block matches the filter, ignoring properties.
 */

public class FilteringMode {
    /*
        Dev note: remember to always sync these configs with properties config.
                  If properties are set to don't detect this class values should also be set to
                  Values.DETECT_ONLY_BLOCK
     */

    private static final List<Values> VALUES = new ArrayList<>(EnumSet.allOf(Values.class));
    private int currentValue;

    public FilteringMode(Values initialValue) {
        currentValue = initialValue.ordinal();
    }

    public Values getCurrentMode() {
        return VALUES.get(currentValue);
    }

    public void setMode(Values mode) {
        currentValue = mode.ordinal();
    }

    public Values getNextMode() {
        currentValue++;
        if (currentValue >= VALUES.size()) currentValue = 0;
        return VALUES.get(currentValue);
    }

    public enum Values {
        DETECT_ONLY_PROPS("detect_only_props", CUGuiTextures.GRASS_SNOW_I),
        DETECT_PROPS_AND_BLOCK("detect_props_block", CUGuiTextures.GRASS_PLANKS_SNOW_I),
        DETECT_ONLY_BLOCK("detect_only_block", CUGuiTextures.GRASS_PLANKS_I);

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

        public static Values parse(String value) {
            if (value.equals(DETECT_ONLY_PROPS.value))
                return DETECT_ONLY_PROPS;

            if (value.equals(DETECT_ONLY_BLOCK.value))
                return DETECT_ONLY_BLOCK;

            if (value.equals(DETECT_PROPS_AND_BLOCK.value))
                return DETECT_PROPS_AND_BLOCK;

            throw new ParseException("Couldn't parse filtering mode value '" + value + "'");
        }
    }
}
