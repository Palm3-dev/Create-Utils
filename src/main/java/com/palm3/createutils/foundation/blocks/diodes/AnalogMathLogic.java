package com.palm3.createutils.foundation.blocks.diodes;

/**
 * Provides various statics methods to perform logic and mathematics calculations
 * with redstone power, ranging {@code 0-15}.
 * <br>
 * All logic methods have a {@code true} value threshold.
 */
public final class AnalogMathLogic {

    /**
     * @param redstonePower The redstone power value to cap.
     * @return The given value capped between {@code 0} and {@code 15}.
     */
    public static int cap(int redstonePower) {
        return Math.min(15, Math.max(0, redstonePower));
    }

    /**
     * @param values A list of redstone power values.
     * @return The sum of the values, capped at {@code 15}.
     */
    public static int sum(int... values) {
        int tot = 0;
        for (int value : values) {
            tot += value;
        }
        return Math.min(15, tot);
    }

    /**
     * @param values A list of redstone power values.
     * @return {@code 15} minus all the values, capped at {@code 0}.
     */
    public static int diff(int... values) {
        int tot = 15;
        for (int value : values) {
            tot -= value;
        }
        return Math.max(0, tot);
    }

    /**
     * @param a The first power level.
     * @param b The second power level.
     * @return The difference between the first and second level {@code a - b}, capped at {@code 15}.
     */
    public static int diff(int a, int b) {
        return Math.max(0, a - b);
    }

    /**
     * @param value The redstone power value.
     * @return The inverted value (e.g. if {@code 14} returns {@code 1})
     */
    public static int inverse(int value) {
        return 15 - value;
    }

    /**
     * @param trueStart The starting value that should be considered {@code true} (included).
     * @param values The power values list.
     * @return {@code true} if all the values are above or equal to the given {@code trueStart}.
     */
    public static boolean analogAnd(int trueStart, int... values) {
        for (int value : values) {
            if (value < cap(trueStart))
                return false;
        }
        return true;
    }

    /**
     * @param trueStart The starting value that should be considered {@code true} (included).
     * @param values The redstone power values.
     * @return {@code true} if one of the values is above or equal to the given {@code trueStart}.
     */
    public static boolean analogOr(int trueStart, int... values) {
        for (int value : values) {
            if (value >= cap(trueStart))
                return true;
        }
        return false;
    }

    /**
     * @param trueStart The starting value that should be considered {@code true} (included).
     * @param value The redstone power value.
     * @return {@code true} if the value is below {@code trueStart}, {@code false} otherwise.
     */
    public static boolean analogNot(int trueStart, int value) {
        return value < trueStart;
    }

    /**
     * @param trueStart The starting value that should be considered {@code true} (included).
     * @param values The redstone power values.
     * @return {@code false} if all the values are above or equal to the given {@code trueStart}.
     */
    public static boolean analogNand(int trueStart, int... values) {
        return !analogAnd(trueStart, values);
    }

    /**
     * @param trueStart The starting value that should be considered {@code true} (included).
     * @param values The redstone power values.
     * @return {@code false} if one of the values is above or equal to the given {@code trueStart}.
     */
    public static boolean analogNor(int trueStart, int... values) {
        return !analogOr(trueStart, values);
    }

    /**
     * @param trueStart The starting value that should be considered {@code true} (included).
     * @param values The redstone power values.
     * @return {@code true} if the number of {@code true} values is odd. Giving just two parameters
     * will result in a classic {@code XOR} gate.
     */
    public static boolean analogParityXor(int trueStart, int... values) {
        int trueValues = 0;
        for (int value : values) {
            if (value >= trueStart)
                trueValues++;
        }
        return trueValues % 2 != 0;
    }

    /**
     * @param trueStart The starting value that should be considered {@code true} (included).
     * @param values The redstone power values.
     * @return {@code true} if the number of {@code true} values is even. Giving just two parameters
     * will result in a classic {@code XNOR} gate.
     */
    public static boolean analogParityXnor(int trueStart, int... values) {
        return !analogParityXor(trueStart, values);
    }
}
