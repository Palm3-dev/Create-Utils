package com.palm3.createutils.content.items.screwdriver;

import com.google.common.collect.ImmutableList;
import com.palm3.createutils.foundation.items.IFilterSelector;
import com.palm3.createutils.foundation.items.svb_modifier.ISVBMMouseInteraction;
import com.palm3.createutils.foundation.items.svb_modifier.ISVBModifier;
import com.palm3.createutils.foundation.items.svb_modifier.SVBMClientEvents;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import net.createmod.catnip.lang.FontHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.List;

@ParametersAreNonnullByDefault
public class ScrewdriverItem extends Item implements IFilterSelector, ISVBModifier {

    public ScrewdriverItem(Properties properties) {
        super(properties);
    }

    public @NotNull InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        return IFilterSelector.setTargetBlockTo(player, usedHand, Blocks.AIR);
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null)
            return InteractionResult.PASS;

        BlockEntity clickedBE = context.getLevel().getBlockEntity(context.getClickedPos());

        if (clickedBE instanceof SmartBlockEntity sbe) {
            ImmutableList<ISVBMMouseInteraction> modifiers = SVBMClientEvents.getModifiers();
            if (modifiers != null) {
                for (ISVBMMouseInteraction modifier : modifiers) {
                    if (modifier.getModifier().hasBehaviour(sbe))
                        return setTargetBlock(context);
                    /*
                        For compatibility with SVBModifier.
                        If looking at a target BE (valid for the modifier), set the block.
                        The eventual shift call is already checked in SVBMClientEvents.
                     */
                }
            }
        }

        Block clickedBlock = context.getLevel().getBlockState(context.getClickedPos()).getBlock();
        return player.isShiftKeyDown() && !IFilterSelector.implementsUseItemOn(clickedBlock.getClass()) ? IFilterSelector.setTargetBlockTo(context, Blocks.AIR) : setTargetBlock(context);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Block target = getTargetedBlock(stack);

        if (target == Blocks.AIR)
            return;

        tooltip.add(CommonComponents.EMPTY.plainCopy()
                .append(
                        Component.translatable("item.create_utils.screwdriver.normal_tooltip.targeted_block")
                                .withStyle(FontHelper.Palette.YELLOW.primary()))
                .append(CommonComponents.space())
                .append(
                        Component.literal(BuiltInRegistries.BLOCK.getKey(getTargetedBlock(stack)).toString())
                        .withStyle(FontHelper.Palette.YELLOW.highlight()))
        );
    }
}
