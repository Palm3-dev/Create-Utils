package com.palm3.createutils.foundation.block_entities.behaviour;

import com.google.common.collect.ImmutableList;
import com.simibubi.create.AllKeys;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.*;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Scroll value that can be used and modified only with an item, implementor of ISVBModifier.
 * The screen for this behaviour will NEVER open.
 * Also, the type is not {@link ScrollValueBehaviour#TYPE}, but a standalone type.
 */
public class NoGuiScrollValueBehaviour extends ScrollValueBehaviour {

    /*
        Dev note:
        - row index 0 is a negative value.
     */

    public static final BehaviourType<NoGuiScrollValueBehaviour> TYPE = new BehaviourType<>();

    private final IntervalSettings valuesIntervalSettings;
    protected final String clipboardKey;

    public NoGuiScrollValueBehaviour(Component label, SmartBlockEntity be, ValueBoxTransform slot, String clipboardKey, IntervalSettings valuesIntervalSettings) {
        super(label, be, slot);
        this.valuesIntervalSettings = valuesIntervalSettings;
        this.clipboardKey = clipboardKey;
        super.between(valuesIntervalSettings.min(), valuesIntervalSettings.max());
    }

    public ValueSettingsPacket getValueSettingsPacket() {
        return new ValueSettingsPacket(
                getPos(),
                value > 0 ? 1 : 0,  // Row 0 is negative. Row are never shown anyway.
                Math.abs(value),  // Requires absolute value, direction (sign) determined above with row index. Should cap automatically in bounds.
                null,
                null,
                Direction.UP,
                AllKeys.ctrlDown(),
                netId()
        );
    }

    /**
     * Behaves like the {@code super} method, but clamps the values inside
     * this class max and min, set in constructor.
     * This implies that you cannot set a value bigger than the max value given when
     * instantiating this class, and the same applies for the minimum.
     * @param min The minimum value.
     * @param max The maximum value.
     * @return This instance.
     */
    @Override
    public ScrollValueBehaviour between(int min, int max) {
        int newMin = Math.max(min, valuesIntervalSettings.min());
        int newMax = Math.min(max, valuesIntervalSettings.max());
        super.between(newMin, newMax);
        return this;
    }

    @Override
    public ValueSettingsBoard createBoard(Player player, BlockHitResult hitResult) {
        ImmutableList<Component> rows = ImmutableList.of(
                Component.literal("neg"),  // You never see it
                Component.literal("pos")
        );
        ValueSettingsFormatter formatter = new ValueSettingsFormatter(s -> CreateLang.number(s.value()).component());
        return new ValueSettingsBoard(label, max, 32, rows, formatter);  // Milestones interval is irrelevant, you never see the GUI.
    }

    @Override
    public void setValueSettings(Player player, ValueSettings valueSetting, boolean ctrlHeld) {
        int value = Math.max(valuesIntervalSettings.include0() ? 0 : 1, valueSetting.value());  // Value already absolute
        if (!valueSetting.equals(getValueSettings()))
            playFeedbackSound(this);
        setValue(valueSetting.row() == 0 ? -value : value);
    }

    @Override
    public ValueSettings getValueSettings() {
        return new ValueSettings(value < 0 ? 0 : 1, Math.abs(value));
    }

    @Override
    public String getClipboardKey() {
        return clipboardKey;
    }

    /**
     * @return The current maximum value of this behaviour.
     * Can be different from the one this instance has been created with if
     * modified with {@link #between(int, int)}.
     */
    public int getCurrentMaxValue() {
        return max;
    }

    /**
     * @return {@code true} if the behaviour allows zero as a value.
     */
    public boolean allowsZero() {
        return valuesIntervalSettings.include0();
    }

    @Override
    public BehaviourType<?> getType() {
        return TYPE;
    }

    public record IntervalSettings(int min, int max, boolean include0) {}
}
