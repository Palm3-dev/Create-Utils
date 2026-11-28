package com.palm3.createutils.content.items.screwdriver;

import com.mojang.logging.LogUtils;
import com.palm3.createutils.foundation.items.IFilterSelector;
import com.palm3.createutils.foundation.items.ksvb_modifier.IKSVBModifier;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import net.createmod.catnip.lang.FontHelper;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.List;

@ParametersAreNonnullByDefault
public class ScrewdriverItem extends Item implements IFilterSelector, IKSVBModifier {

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

        if (clickedBE instanceof SmartBlockEntity sbe && IKSVBModifier.hasBehaviour(sbe))
            return setTargetBlock(context);  // For compatibility with IKSVBModifier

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
