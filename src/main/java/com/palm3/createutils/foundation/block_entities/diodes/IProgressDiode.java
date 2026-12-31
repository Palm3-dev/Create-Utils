package com.palm3.createutils.foundation.block_entities.diodes;

public interface IProgressDiode {
    /**
     * @return The progress used by visual and renderer for the colour.
     * The value should be in interval 0-1.
     */
    float getProgress();

    /**
     * @return The current state of the animation.
     */
    int getState();

    /**
     * @return {@code true} if the partial model if a small one, otherwise {@code false}.
     * A small model is for value boxes with X offset 5.75, a normal models is for
     * value boxes with X offset 5.
     * Default is false.
     * @see BiScrollDiodeValueBoxes
     */
    default boolean isSmall() {
        return false;
    }
}
