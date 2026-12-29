package com.palm3.createutils.foundation.blocks.diodes;

/**
 * Provides various statics methods to perform logic and mathematics calculations
 * with redstone power, ranging {@code 0-15}.
 * <br>
 * All logic methods have a {@code true} value threshold.
 */
public final class AnalogMathLogic {

    public static final int TRUE = 15;
    public static final int FALSE = 0;

    /**
     * @param redstonePower The redstone power value to cap.
     * @return The given value capped between {@code 0} and {@code 15}.
     */
    public static int clamp(int redstonePower) {
        return Math.clamp(redstonePower, 0, 15);
    }

    /**
     * @param trueStart The starting value that should be considered {@code true} (included).
     * @param redstonePower The redstone power value to convert.
     * @return {@code true} if the given value is above or equal to the {@code trueStart}.
     */
    public static boolean toDigital(int trueStart, int redstonePower) {
        return redstonePower >= trueStart;
    }

    /**
     * @param value The boolean value to convert.
     * @return {@link #TRUE} if the given value is {@code true}, otherwise {@code false}.
     */
    public static int toAnalog(boolean value) {
        return value ? TRUE : FALSE;
    }

    /**
     * @param values A list of redstone power values.
     * @return The sum of the values, capped at {@code 15}.
     */
    public static int sum(int... values) {
        int tot = 0;
        for (int value : values) {
            tot += value;
            if (tot > 15)
                return 15;
        }
        return tot;
    }

    /**
     * @param values A list of redstone power values.
     * @return {@code 15} minus all the values, capped at {@code 0}.
     */
    public static int diff(int... values) {
        int tot = 15;
        for (int value : values) {
            tot -= value;
            if (tot < 0)
                return 0;
        }
        return tot;
    }

    /**
     * @param a The first power level.
     * @param b The second power level.
     * @return The difference between the first and second level {@code a - b}, capped at {@code 15}.
     */
    public static int diff(int a, int b) {
        return clamp(a - b);
    }

    /**
     * @param value The redstone power value.
     * @return The inverted value (e.g. if {@code 14} returns {@code 1})
     */
    public static int inverse(int value) {
        return 15 - value;
    }

    /**
     * @param trueStart The starting value (inclusive) that should be considered {@code true}.
     * @param value The redstone power value.
     * @return {@link #TRUE} if the value is below the {@code trueStart}.
     */
    public static int analogNot(int trueStart, int value) {
        return value < clamp(trueStart) ? TRUE : FALSE;
    }

    /**
     * @param trueStart The starting value (inclusive) that should be considered {@code true}.
     * @param values The redstone power values.
     * @return {@link #TRUE} if all the values are above the {@code trueStart}.
     */
    public static int analogAnd(int trueStart, int... values) {
        for (int value : values) {
            if (value < clamp(trueStart))
                return FALSE;
        }
        return TRUE;
    }

    /**
     * @param trueStart The starting value (inclusive) that should be considered {@code true}.
     * @param values The redstone power values.
     * @return {@link #TRUE} if one of the values is above or equal to the given {@code trueStart}.
     */
    public static int analogOr(int trueStart, int... values) {
        for (int value : values) {
            if (value >= clamp(trueStart))
                return TRUE;
        }
        return FALSE;
    }

    /**
     * @param trueStart The starting value (inclusive) that should be considered {@code true}.
     * @param values The redstone power values.
     * @return {@link #FALSE} if all the values are above the {@code trueStart}.
     */
    public static int analogNand(int trueStart, int... values) {
        return analogNot(trueStart, analogAnd(trueStart, values));
    }

    /**
     * @param trueStart The starting value (inclusive) that should be considered {@code true}.
     * @param values The redstone power values.
     * @return {@link #FALSE} if one of the values is above or equal to the given {@code trueStart}.
     */
    public static int analogNor(int trueStart, int... values) {
        return analogNot(trueStart, analogOr(trueStart, values));
    }

    /**
     * @param trueStart The starting value (inclusive) that should be considered {@code true}.
     * @param values The redstone power values.
     * @return {@link #TRUE} if the number of {@link #TRUE} values is odd. Giving just two parameters
     * will result in a classic {@code XOR} gate.
     */
    public static int analogXor(int trueStart, int... values) {
        int trueValues = 0;
        for (int value : values) {
            if (value >= trueStart)
                trueValues++;
        }
        return toAnalog(trueValues % 2 != 0);
    }

    /**
     * @param trueStart The starting value (inclusive) that should be considered {@code true}.
     * @param values The redstone power values.
     * @return {@code true} if the number of {@code true} values is even. Giving just two parameters
     * will result in a classic {@code XNOR} gate.
     */
    public static int analogXnor(int trueStart, int... values) {
        return analogNot(trueStart, analogXor(trueStart, values));
    }
}
