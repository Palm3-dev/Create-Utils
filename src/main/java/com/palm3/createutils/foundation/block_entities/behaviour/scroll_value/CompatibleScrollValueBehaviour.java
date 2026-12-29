package com.palm3.createutils.foundation.block_entities.behaviour.scroll_value;

import com.palm3.createutils.foundation.mixins.create.accessors.ISVBAccessorMixin;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.*;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Abstract class providing simple implementation for scroll values
 * that need to be used alongside another scroll behaviour in a SmartBlockEntity.
 * A builder is provided.
 */
public abstract class CompatibleScrollValueBehaviour extends ScrollValueBehaviour {

    // Dev note: row index 0 is a negative value.

    protected final String clipboardKey;
    protected final int netId;
    protected final String valueNbtTagName;
    protected final boolean allowsZero;

    protected CompatibleScrollValueBehaviour(Builder<?> builder) {
        super(builder.label, builder.sbe, builder.slot);
        clipboardKey = builder.clipboardKey;
        netId = builder.netId;
        valueNbtTagName = builder.valueNbtTagName;
        allowsZero = builder.allowsZero;
        if (!allowsZero)
            setValue(1);
    }

    @Override
    public abstract BehaviourType<?> getType();

    @Override
    public String getClipboardKey() {
        return clipboardKey;
    }

    @Override
    public int netId() {
        return netId;
    }

    @Override
    public void write(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        nbt.putInt(valueNbtTagName, value);
    }

    @Override
    public void read(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        value = nbt.getInt(valueNbtTagName);
    }

    /**
     * @return {@code true} if the behaviour allows zero as a value.
     */
    public boolean allowsZero() {
        return allowsZero;
    }

    /**
     * @return The current maximum value of this behaviour.
     * Can be different from the one this instance has been created with if
     * modified with {@link #between(int, int)}.
     */
    public int getCurrentMaxValue() {
        return super.max;
    }

    //===== VALUE SETTINGS =====

    @Override
    public abstract ValueSettingsBoard createBoard(Player player, BlockHitResult hitResult);

    @Override
    public abstract void setValueSettings(Player player, ValueSettingsBehaviour.ValueSettings valueSetting, boolean ctrlHeld);

    @Override
    public abstract ValueSettingsBehaviour.ValueSettings getValueSettings();

    public static abstract class Builder<C extends CompatibleScrollValueBehaviour> {

        protected final SmartBlockEntity sbe;
        protected final ValueBoxTransform slot;

        protected Component label = Component.literal("Compatible Scroll Value");
        protected String clipboardKey = "CompatibleScrollClipboardKey";
        protected String valueNbtTagName = "CompatibleScrollValue";
        protected int netId = 1;
        protected boolean allowsZero = false;


        /**
         * <b>Default values:</b>
         * <ul>
         *     <li>Label: {@code ompatible Scroll Value}</li>
         *     <li>Clipboard key: {@code CompatibleScrollClipboardKey}</li>
         *     <li>Value NBT BE tag name: {@code CompatibleScrollValue}</li>
         *     <li>Network ID: {@code 1}</li>
         *     <li>Allows zero: {@code false}</li>
         * </ul>
         * @param sbe The {@link SmartBlockEntity}.
         * @param slot The scroll value slot.
         */
        public Builder(SmartBlockEntity sbe, ValueBoxTransform slot) {
            this.sbe = sbe;
            this.slot = slot;
        }

        /**
         * The label this behaviour will have. Default is {@code Compatible Scroll Value}.
         * @param label The label to use.
         * @return This builder instance.
         */
        public Builder<C> setLabel(Component label) {
            this.label = label;
            return this;
        }

        /**
         * @param clipboardKey The clipboard key this behaviour will use.
         *                     Default is {@code CompatibleScrollClipboardKey}.
         * @return This builder instance.
         */
        public Builder<C> clipboardKey(String clipboardKey) {
            this.clipboardKey = clipboardKey;
            return this;
        }

        /**
         * Sets if the scroll value should allow zero as a value (disabled by default).
         * The scroll value will be set to 1 when created if this is {@code true},
         * instead of the default init value 0.
         * @param allowsZero The value, {@code true} or {@code false}.
         * @return This builder instance.
         */
        public Builder<C> allowZero(boolean allowsZero) {
            this.allowsZero = allowsZero;
            return this;
        }

        /**
         * @param valueNbtTagName The NBT tag name the value of this behaviour
         *                        will be saved with in the BE.
         *                        <b>Important:</b> pay attention and don't use the same NBT tag for other tags!
         *                        Default is {@code CompatibleScrollValue}.
         *                        Create default should be {@code ScrollValue} for every behaviour.
         * @return This builder instance.
         */
        public Builder<C> withNbtTag(String valueNbtTagName) {
            this.valueNbtTagName = valueNbtTagName;
            return this;
        }

        /**
         * @param netId The network ID of this behaviour.
         *              <b>Important:</b> if you have a BE with more behaviours,
         *              it's vital to set a different ID for each one, otherwise values
         *              will have strange behaviours! All Create behaviours should use 0, this default is 1.
         * @return This builder instance.
         */
        public Builder<C> netId(int netId) {
            this.netId = netId;
            return this;
        }

        /**
         * @return A new {@link C} instance.
         */
        public abstract C build();
    }
}
