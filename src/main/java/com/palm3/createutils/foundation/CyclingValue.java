package com.palm3.createutils.foundation;

public class CyclingValue {

    private final int min;
    private final int max;
    private Mode mode;
    private int currentValue;
    private boolean incrementing;

    /**
     * Values are inclusive.
     * @param min The minimum value.
     * @param max The maximum value.
     * @param mode The mode, see {@link Mode}.
     * @param startValue The starting value.
     */
    public CyclingValue(int min, int max, Mode mode, int startValue) {
        if (startValue > max || startValue < min)
            throw new IllegalArgumentException("Given starting value is above max or below minimum!");
        this.min = min;
        this.max = max;
        this.mode = mode;
        currentValue = startValue;
        incrementing = true;
    }

    /**
     * Values are inclusive. Starts from minimum value.
     * @param min The minimum value.
     * @param max The maximum value.
     * @param mode The mode, see {@link Mode}.
     */
    public CyclingValue(int min, int max, Mode mode) {
        this(min, max, mode, min);
    }

    /**
     * Returns the current value <b>and then</b> updates it based on current mode.
     * @param newMode An optional new mode, applied <b>before</b> the calculations.
     *                This means if you pass a new mode, the new set value will depend on the just passed mode.
     *                If more than one argument is passed, the first will be used.
     * @return The current value.
     */
    public int getAndUpdate(Mode... newMode) {
        if (newMode.length > 0)
            mode = newMode[0];
        switch (mode) {
            case INCREMENT_THEN_MIN -> {
                if (currentValue + 1 > max) {
                    currentValue = min;
                    return max;  // It's the current one.
                }
                return currentValue++;
            }

            case INCREMENT_THEN_DECREMENT -> {
                if (incrementing) {
                    if (currentValue + 1 > max) {
                        incrementing = false;
                        return currentValue--;
                    }
                    return currentValue++;
                } else {
                    if (currentValue - 1 < min) {
                        incrementing = true;
                        return currentValue++;
                    }
                    return currentValue--;
                }
            }

            case MAX_THEN_DECREMENT -> {
                if (currentValue - 1 < min) {
                    currentValue = max;
                    return min;
                }
                return currentValue--;
            }

            default -> throw new IllegalStateException("Mode value '" + mode + "' was not expected!");
        }
    }

    /**
     * Updates the current value <b>and then</b> returns the just modified value.
     * @param newMode An optional new mode, applied <b>before</b> the return.
     *                This means if you pass a new mode, the returned value will depend on the just passed mode.
     *                If more than one argument is passed, the first will be used.
     * @return The new modified value.
     */
    public int updateAndGet(Mode... newMode) {
        if (newMode.length > 0)
            mode = newMode[0];
        switch (mode) {
            case INCREMENT_THEN_MIN -> {
                if (currentValue + 1 > max)
                    return currentValue = min;
                return ++currentValue;
            }

            case INCREMENT_THEN_DECREMENT -> {
                if (incrementing) {
                    if (currentValue + 1 > max) {
                        incrementing = false;
                        return --currentValue;
                    }
                    return ++currentValue;
                } else {
                    if (currentValue - 1 < min) {
                        incrementing = true;
                        return ++currentValue;
                    }
                    return --currentValue;
                }
            }

            case MAX_THEN_DECREMENT -> {
                if (currentValue - 1 < min)
                    return currentValue = max;
                return --currentValue;
            }

            default -> throw new IllegalStateException("Mode value '" + mode + "' was not expected!");
        }
    }

    /**
     * @return The current value without modifications.
     */
    public int get() {
        return currentValue;
    }

    /**
     * Sets the current value to the given one.
     * If the given value is above minimum or below maximum, the return value will be
     * as defined in {@link Math#clamp(long givenValue, int min, int max)}.
     * @param value The value.
     */
    public void set(int value) {
        currentValue = Math.clamp(value, min, max);
    }

    /**
     * Sets the value to the given one <b>and then</b> returns the just modified value.
     * @param value The new value to apply.
     * @return The modified value.
     */
    public int setAndGet(int value) {
        return currentValue = value;
    }

    /**
     * Modifies the current value <b>and then</b> returns the previous one.
     * @param value The new value to apply.
     * @return The previous value, before the change.
     */
    public int getAndSet(int value) {
        int old = currentValue;
        currentValue = value;
        return old;
    }

    /**
     * Sets the current mode.
     * @param mode The desired {@link Mode}.
     */
    public void setMode(Mode mode) {
        this.mode = mode;
    }

    /**
     * Sets if the value is incrementing or decrementing.
     * @param value The boolean value.
     */
    public void setIncrementing(boolean value) {
        incrementing = value;
    }

    public enum Mode {
        /**
         * The value will be incremented and will drop to the set minimum when maximum value is reached.
         */
        INCREMENT_THEN_MIN,

        /**
         * The value will be incremented to the maximum and then decremented to the minimum when max is reached.
         */
        INCREMENT_THEN_DECREMENT,

        /**
         * The value will be set to maximum and the decremented till it reaches the minimum value.
         */
        MAX_THEN_DECREMENT;

        Mode() {}
    }
}
