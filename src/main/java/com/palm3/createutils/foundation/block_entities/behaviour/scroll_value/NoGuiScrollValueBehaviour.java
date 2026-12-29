package com.palm3.createutils.foundation.block_entities.behaviour.scroll_value;

import com.google.common.collect.ImmutableList;
import com.palm3.createutils.foundation.items.svb_modifier.implementations.NoGuiSVBModifier;
import com.simibubi.create.AllKeys;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.*;
import com.simibubi.create.foundation.utility.CreateLang;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;

public class NoGuiScrollValueBehaviour extends CompatibleScrollValueBehaviour {

    // Dev note: row index 0 is a negative value.

    public static final BehaviourType<NoGuiScrollValueBehaviour> TYPE = new BehaviourType<>();

    protected boolean beingModifiedOnClient = false;

    protected NoGuiScrollValueBehaviour(Builder builder) {
        super(builder);
    }

    @Override
    public BehaviourType<?> getType() {
        return TYPE;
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

    public static class Builder extends CompatibleScrollValueBehaviour.Builder<NoGuiScrollValueBehaviour> {
        public Builder(SmartBlockEntity sbe, ValueBoxTransform slot) {
            super(sbe, slot);
        }

        @Override
        public NoGuiScrollValueBehaviour build() {
            return new NoGuiScrollValueBehaviour(this);
        }
    }
}
