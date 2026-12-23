package com.palm3.createutils.foundation.block_entities.behaviour;

import com.google.common.collect.ImmutableList;
import com.palm3.createutils.foundation.items.svb_modifier.implementations.NoGuiSVBModifier;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;

/**
 *
 */
public class NoGuiScrollValueBehaviour extends ScrollValueBehaviour {

    // Dev note: row index 0 is a negative value.

    public static final BehaviourType<NoGuiScrollValueBehaviour> TYPE = new BehaviourType<>();

    protected final String clipboardKey;
    protected final int netId;
    protected final String valueNbtTagName;
    protected final boolean allowsZero;
    protected boolean beingModifiedOnClient = false;

    protected NoGuiScrollValueBehaviour(Builder builder) {
        super(builder.label, builder.sbe, builder.slot);
        clipboardKey = builder.clipboardKey;
        netId = builder.netId;
        valueNbtTagName = builder.valueNbtTagName;
        allowsZero = builder.allowsZero;
        if (!allowsZero)
            setValue(1);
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
    public int netId() {
        return netId;
    }

    @Override
    public void write(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        nbt.putInt(valueNbtTagName, value);
    }

    @Override
    public void read(CompoundTag nbt, HolderLookup.Provider registries, boolean clientPacket) {
        /*
            Necessary because when the SBE is ticked it updates itself and syncs the client value
            (the one the player is modifying) of this scroll behaviour to the server value.
            What we want is the client being different from the server and being
            the new value that will be applied when NoGuiSVBModifier.tryUpdateServer(...) is called.
            This requires correct setting of beingModifiedOnClient with provided method.

            CONDITIONS:
            If on server (clientPacket == false) -> update value on the server (always). Value comes from packet.
            If on client -> if being modified, don't update with server value.
                         -> if not being modified, update with server value.
         */
        if (!clientPacket || !beingModifiedOnClient)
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

    /**
     * Sets if this behaviour is being modified on the client via {@link NoGuiSVBModifier#modifyScrollValueOnClient(int, boolean)}.
     * This will prevent the scroll value to be updated from the server
     * resetting the client displayed value, so the player can modify the value
     * and then apply it with
     * {@link NoGuiSVBModifier#tryUpdateServer(BlockEntity, Level)}.
     * <br>
     * See this class {@link #read(CompoundTag, HolderLookup.Provider, boolean)} method for some more info.
     * @param value The boolean value.
     */
    public void setModifiedOnClient(boolean value) {
        beingModifiedOnClient = value;
    }

    //===== VALUE SETTINGS =====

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
        return new ValueSettings(value > 0 ? 1 : 0, Math.abs(value));
    }

    public static class Builder {

        private final SmartBlockEntity sbe;
        private final ValueBoxTransform slot;

        private Component label = Component.literal("No Gui Scroll Value");
        private String clipboardKey = "NoGuiScrollClipboardKey";
        private String valueNbtTagName = "NoGuiScrollValue";
        private int netId = 1;
        private boolean allowsZero = false;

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
         *                     Default is {@code NoGuiScrollClipboardKey}.
         * @return This builder instance.
         */
        public Builder clipboardKey(String clipboardKey) {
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
        public Builder allowZero(boolean allowsZero) {
            this.allowsZero = allowsZero;
            return this;
        }

        /**
         * @param valueNbtTagName The NBT tag name the value of this behaviour
         *                        will be saved with in the BE.
         *                        <b>Important:</b> pay attention and don't use the same NBT tag for other tags!
         *                        Default is {@code NoGuiScrollValue}.
         *                        Create default should be {@code ScrollValue} for every behaviour.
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
         *              will have strange behaviours! All Create behaviours should use 0, this default is 1.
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
