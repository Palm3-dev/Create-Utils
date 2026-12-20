package com.palm3.createutils.foundation.items.svb_modifier;

import com.palm3.createutils.foundation.block_entities.behaviour.NoGuiScrollValueBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

// Implement in classes extending Item.

public interface ISVBModifier {

    class FunctionsRegister {
        private static final HashMap<Behaviour, Function<ModifyContext, Integer>> CUSTOM_GETTERS = new HashMap<>();

        /**
         * Registers a custom value getter used by this interface for the specific behaviour.
         * @param behaviour The behaviour, represented with {@link Behaviour}.
         * @param getterFunction The new value getter function that will be applied for the specified behaviour.
         */
        public static void registerCustomValueGetter(Behaviour behaviour, Function<ISVBModifier.ModifyContext, Integer> getterFunction) {
            if (CUSTOM_GETTERS.containsKey(behaviour))
                throw new IllegalArgumentException("The scroll value behaviour class '" + behaviour + "' is already registered!");
            CUSTOM_GETTERS.put(behaviour, getterFunction);
        }

        /**
         * Represents a scroll value behaviour.
         * Both class and type must match to apply the custom value function.
         * @param behaviourClass The class of the scroll value behaviour.
         * @param behaviourType The type of the scroll value behaviour.
         */
        public record Behaviour(@NotNull Class<? extends ScrollValueBehaviour> behaviourClass, @NotNull BehaviourType<?> behaviourType) {
            @Override
            public boolean equals(Object obj) {
                if (!(obj instanceof Behaviour(Class<? extends ScrollValueBehaviour> bClass, BehaviourType<?> bType)))
                    return false;
                return bClass.equals(this.behaviourClass) && bType.equals(this.behaviourType);
            }

            public static boolean equals(@NotNull Class<? extends ScrollValueBehaviour> behaviourClass,
                                  @NotNull BehaviourType<?> behaviourType, Behaviour behaviour) {
                return new Behaviour(behaviourClass, behaviourType).equals(behaviour);
            }
        }
    }

    /**
     * The default new value getter function applied if no re-implementation of {@link #getNewValue(ModifyContext)}
     * are done in a {@link SVBModifier}.
     * <br>
     * Before applying the default function, it checks if for the behaviour in the context a custom default function
     * has been registered and applies it if it exists. Registration is done with {@link FunctionsRegister#registerCustomValueGetter(FunctionsRegister.Behaviour, Function)}.
     */
    Function<ModifyContext, Integer> DEFAULT_NEW_VALUE_GETTER = ctx -> {
        ScrollValueBehaviour svb = ctx.svb();

        // First check for registered custom return values functions.
        AtomicInteger customValue = null;
        for (Map.Entry<FunctionsRegister.Behaviour, Function<ModifyContext, Integer>> entry : FunctionsRegister.CUSTOM_GETTERS.entrySet()) {
            if (FunctionsRegister.Behaviour.equals(svb.getClass(), svb.getType(), entry.getKey())) {
                customValue = new AtomicInteger(entry.getValue().apply(ctx));
                break;
            }
        }
        if (customValue != null)
            return customValue.get();  // Return custom value.

        // Use default function then.
        int currentValue = svb.getValue();
        int currentAbsValue = Math.abs(currentValue);
        boolean positive = currentValue > 0;
        int step = ctx.step();
        boolean incrementing = ctx.increment();

        int newAbsValue = incrementing ? (currentAbsValue + step) : (currentAbsValue - step);  // Auto clamped by behaviour.
        newAbsValue = currentAbsValue == 1 ? newAbsValue - 1 : newAbsValue;  // To have from 1 to STEP instead of 1 to (STEP + 1), e.g. avoid 1 -> 33 with step 32
        newAbsValue = handleZero(newAbsValue, ctx.svb(), incrementing, step);
        return positive ? newAbsValue : -newAbsValue;
    };

    /**
     * Used to know the specific variation the implementor item should apply to a scroll value.
     * @param context The context.
     * @return The new <b>actual</b> value of the scroll value, thus signed and possibly more than the max scroll row value and possibly signed (+/-).
     * This value is used on the client by {@link SVBModifier}.
     * The server value (and how it's determined) is handled internally with the abstract method {@link SVBModifier#getServerPacket(ScrollValueBehaviour)}.
     */
    default int getNewValue(ModifyContext context) {
        return DEFAULT_NEW_VALUE_GETTER.apply(context);
    }

    /**
     * If the modifier item implements {@link ISVBModifier}, uses the item modified value, otherwise
     * uses the default modifier value, specified in {@link #DEFAULT_NEW_VALUE_GETTER}.
     * No need to say that if the item doesn't re-implement {@link #getNewValue(ModifyContext)},
     * the default value will still be applied as specified in such {@code default} method.
     * @param item The item that could be a modifier item.
     * @param context The modify context that will be applied.
     * @return The new <b>actual</b> value of the scroll value, thus signed and possibly more than the max scroll row value and possibly signed (+/-).
     * This value is used on the client by {@link SVBModifier}.
     * The server value (and how it's determined) is handled internally with the abstract method {@link SVBModifier#getServerPacket(ScrollValueBehaviour)}.
     */
    static int getNewValueOrDefault(Item item, ModifyContext context) {
        if (item instanceof ISVBModifier modifierItem)
            return modifierItem.getNewValue(context);
        return DEFAULT_NEW_VALUE_GETTER.apply(context);
    }

    /**
     * Contains values used to modify the scroll value.
     * @param svb The {@link ScrollValueBehaviour}.
     * @param increment If the value should be incremented or decremented.
     * @param step The step applied to the value (by how much the value is increased or decreased).
     */
    record ModifyContext(@NotNull ScrollValueBehaviour svb, boolean increment, int step) {}




    //todo review, still needed?
    private static int handleZero(int absValue, ScrollValueBehaviour svb, boolean incrementing, int step) {
        if (svb instanceof NoGuiScrollValueBehaviour ngsvb) {
            if (ngsvb.allowsZero() || absValue != 0)
                return absValue;
            return incrementing ? step : -step;
        }

        return absValue;
    }
}
