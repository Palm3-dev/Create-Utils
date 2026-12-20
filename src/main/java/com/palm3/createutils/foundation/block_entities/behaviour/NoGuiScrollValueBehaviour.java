package com.palm3.createutils.foundation.block_entities.behaviour;

import com.google.common.collect.ImmutableList;
import com.simibubi.create.AllKeys;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.*;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;

/**
 *
 */
public class NoGuiScrollValueBehaviour extends ScrollValueBehaviour {

    // Dev note: row index 0 is a negative value.

    public static final BehaviourType<NoGuiScrollValueBehaviour> TYPE = new BehaviourType<>();

    protected final String clipboardKey;
    protected final int min;
    protected final int max;
    protected final boolean allowsZero;
    protected final String valueNbtTagName;
    protected final int netId;

    protected NoGuiScrollValueBehaviour(Builder builder) {
        super(builder.label, builder.sbe, builder.slot);
        clipboardKey = builder.clipboardKey;
        this.min = builder.min;
        this.max = builder.max;
        allowsZero = builder.allowsZero;
        valueNbtTagName = builder.valueNbtTagName;
        netId = builder.netId;
        super.between(this.min, this.max);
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
                this.netId()
        );
    }

    @Override
    public BehaviourType<?> getType() {
        return TYPE;
    }

    @Override
    public String getClipboardKey() {
        return clipboardKey;
    }

    @Override
    public void write(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        nbt.putInt(valueNbtTagName, value);
    }

    @Override
    public void read(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        value = nbt.getInt(valueNbtTagName);
    }

    @Override
    public int netId() {
        return netId;
    }

    /**
     * Behaves similarly to the {@code super} method, but clamps the values inside
     * this class max and min, set in constructor.
     * This implies that you cannot set a value bigger than the max value given when
     * instantiating this class, and the same applies for the minimum.
     * If the current value is outside the new extremes, it sets it to the nearest extreme.
     * @param min The minimum value.
     * @param max The maximum value.
     * @return This instance.
     */
    @Override
    public ScrollValueBehaviour between(int min, int max) {
        int newMin = Math.max(min, this.min);
        int newMax = Math.min(max, this.max);
        super.between(newMin, newMax);
        if (value < newMin) {
            value = newMin;
            blockEntity.setChanged();
        } else if (value > newMax) {
            value = newMax;
            blockEntity.setChanged();
        }
        return this;
    }

    @Override
    public ValueSettingsBoard createBoard(Player player, BlockHitResult hitResult) {
        ImmutableList<Component> rows = ImmutableList.of(
                Component.literal("negative"),  // You never see it
                Component.literal("positive")
        );
        ValueSettingsFormatter formatter = new ValueSettingsFormatter(valueSettings -> CreateLang.number(valueSettings.value()).component());
        return new ValueSettingsBoard(label, super.max, 32, rows, formatter);  // Milestones interval is irrelevant, you never see the GUI.
    }

    @Override
    public void setValueSettings(Player player, ValueSettings valueSetting, boolean ctrlHeld) {
        int value = Math.max(allowsZero ? 0 : 1, valueSetting.value());  // Value already absolute
        if (!valueSetting.equals(getValueSettings()))
            playFeedbackSound(this);
        setValue(valueSetting.row() == 0 ? -value : value);
    }

    @Override
    public ValueSettings getValueSettings() {
        return new ValueSettings(value < 0 ? 0 : 1, Math.abs(value));
    }

    /**
     * @return The current maximum value of this behaviour.
     * Can be different from the one this instance has been created with if
     * modified with {@link #between(int, int)}.
     */
    public int getCurrentMaxValue() {
        return super.max;
    }

    /**
     * @return {@code true} if the behaviour allows zero as a value.
     */
    public boolean allowsZero() {
        return allowsZero;
    }

    public static class Builder {

        private final SmartBlockEntity sbe;
        private final ValueBoxTransform slot;

        private Component label = Component.literal("No Gui Scroll Value");
        private String clipboardKey = "NoGuiScrollDefaultClipboardKey";
        private int min = Integer.MIN_VALUE;
        private int max = Integer.MAX_VALUE;
        private boolean allowsZero = false;
        private String valueNbtTagName = "NoGuiScrollValue";
        private int netId = 0;


        public Builder(SmartBlockEntity sbe, ValueBoxTransform slot) {
            this.sbe = sbe;
            this.slot = slot;
        }

        /**
         * The label this behaviour will have. Default is {@code No Gui Scroll Value}.
         * @param label The label to use.
         * @return This builder instance.
         */
        public Builder setLabel(Component label) {
            this.label = label;
            return this;
        }

        /**
         * @param clipboardKey The clipboard key this behaviour will use.
         *                     Default is {@code NoGuiScrollDefaultClipboardKey}.
         * @return This builder instance.
         */
        public Builder clipboardKey(String clipboardKey) {
            this.clipboardKey = clipboardKey;
            return this;
        }

        /**
         * Sets the maximum allowed extremes for the scroll value.
         * This cannot be modified even with {@link #between(int, int)}.
         * You can set values inside this range, but not outside.
         * @param min The maximum minimum value allowed. Included.
         * @param max The maximum, maximum value allowed. Included.
         * @return This builder instance.
         */
        public Builder withMaxExtremes(int min, int max) {
            this.min = min;
            this.max = max;
            return this;
        }

        /**
         * Sets if the scroll value should allow zero as a value.
         * @param allowsZero The value, {@code true} or {@code false}.
         * @return This builder instance.
         */
        public Builder allowZero(boolean allowsZero) {
            this.allowsZero = allowsZero;
            return this;
        }

        /**
         * @param valueNbtTagName The NBT tag name the value of this behaviour
         *                        will be saved with in the BE.
         *                        Default is {@code NoGuiScrollValue}.
         * @return This builder instance.
         */
        public Builder withNbtTag(String valueNbtTagName) {
            this.valueNbtTagName = valueNbtTagName;
            return this;
        }

        /**
         * @param netId The network ID of this behaviour.
         *              <b>Important:</b> if you have a BE with more behaviours,
         *              it's vital to set a different ID for each one, otherwise values
         *              will have strange behaviours!
         * @return This builder instance.
         */
        public Builder netId(int netId) {
            this.netId = netId;
            return this;
        }

        /**
         * @return A new {@link NoGuiScrollValueBehaviour} instance.
         */
        public NoGuiScrollValueBehaviour build() {
            return new NoGuiScrollValueBehaviour(this);
        }
    }
}
