package com.palm3.createutils.foundation.block_entities.behaviour.scroll_value;

import com.google.common.collect.ImmutableList;
import com.palm3.createutils.foundation.mixins.create.accessors.ISVBAccessorMixin;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.*;
import com.simibubi.create.foundation.utility.CreateLang;
import net.createmod.catnip.lang.LangBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;

public class FromZeroScrollValueBehaviour extends CompatibleScrollValueBehaviour {

    public static final BehaviourType<FromZeroScrollValueBehaviour> TYPE = new BehaviourType<>();

    protected final int milestonesInterval;
    protected final Component row;
    protected final boolean isPositive;

    protected FromZeroScrollValueBehaviour(Builder builder) {
        super(builder);
        milestonesInterval = builder.milestonesInterval;
        row = builder.row;
        isPositive = builder.isPositive;
    }

    @Override
    public BehaviourType<?> getType() {
        return TYPE;
    }

    @Override
    public ValueSettingsBoard createBoard(Player player, BlockHitResult hitResult) {
        ValueSettingsFormatter formatter = new ValueSettingsFormatter(valueSettings -> {
            LangBuilder builder= CreateLang.builder();
            int value = allowsZero ? valueSettings.value() : Math.max(1, valueSettings.value());
            if (!isPositive && value != 0)
                builder.add(Component.literal("-"));
            return builder.add(CreateLang.number(value)).component();
        });
        return new ValueSettingsBoard(
                label,
                isPositive ? super.max : Math.abs(((ISVBAccessorMixin) this).getMin()),
                milestonesInterval,
                ImmutableList.of(row),
                formatter
        );
    }

    @Override
    public void setValueSettings(Player player, ValueSettings valueSetting, boolean ctrlHeld) {
        int value = Math.max(allowsZero ? 0 : 1, valueSetting.value());  // Value already absolute
        if (!valueSetting.equals(getValueSettings()))
            playFeedbackSound(this);
        setValue(isPositive ? value : -value);
    }

    @Override
    public ValueSettings getValueSettings() {
        return new ValueSettings(0, Math.abs(value));
    }

    /**
     * Works similarly to super but caps the minimum and the maximum if outside the range.
     * E.g. if this behaviour is configured positive, the minimum must be {@code >= 0}
     * if zero is allowed or otherwise {@code > 0}. In this case, if the minimum given is -2,
     * it will get capped to 0 if zero is allowed, otherwise to 1. The same applies for the maximum.
     * @param min As super.
     * @param max As super.
     * @return This behaviour.
     */
    @Override
    public FromZeroScrollValueBehaviour between(int min, int max) {
        if (isPositive && min < 1) {
            min = allowsZero ? 0 : 1;
        } else if (!isPositive && max > -1) {
            max = allowsZero ? 0 : -1;
        }
        super.between(min, max);
        return this;
    }

    public static class Builder extends CompatibleScrollValueBehaviour.Builder<FromZeroScrollValueBehaviour> {

        protected int milestonesInterval = 32;
        protected Component row = Component.literal("Value");
        protected boolean isPositive = true;

        public Builder(SmartBlockEntity sbe, ValueBoxTransform slot) {
            super(sbe, slot);
        }

        /**
         * @param interval The milestones interval in the GUI. Default is 32.
         * @return This builder instance.
         */
        public Builder withMilestonesInterval(int interval) {
            milestonesInterval = interval;
            return this;
        }

        /**
         * @param row The {@link Component} for the row that the GUI will show.
         *            Default is {@code Value}, literal component.
         * @return This builder instance.
         */
        public Builder withRowComponent(Component row) {
            this.row = row;
            return this;
        }

        /**
         * @param isPositive If {@code true}, this scroll goes from 0 (or 1 if zero isn't allowed) to max integer, otherwise
         *                   from min integer to 0 (or -1 if zero isn't allowed). Positive by default.
         * @return This builder instance.
         */
        public Builder isPositive(boolean isPositive) {
            this.isPositive = isPositive;
            return this;
        }

        @Override
        public FromZeroScrollValueBehaviour build() {
            return new FromZeroScrollValueBehaviour(this);
        }
    }
}
