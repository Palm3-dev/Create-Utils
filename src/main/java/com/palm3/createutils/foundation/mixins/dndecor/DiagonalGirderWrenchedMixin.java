package com.palm3.createutils.foundation.mixins.dndecor;

import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "dev.lopyluna.dndecor.content.blocks.diagonal_girder.DiagonalGirderBlock")
public abstract class DiagonalGirderWrenchedMixin implements IWrenchable {

    @Shadow
    public static @Final BooleanProperty FACING_UP;

    @Shadow
    public static @Final DirectionProperty FACING;

    @Inject(
            at = @At("HEAD"),
            method = "onWrenched",
            cancellable = true
    )
    public void onWrenched(BlockState state, UseOnContext context, CallbackInfoReturnable<InteractionResult> ci) {
        InteractionResult onWrenched = IWrenchable.super.onWrenched(state, context);
        if (!onWrenched.consumesAction()){
            ci.setReturnValue(onWrenched);
            return;
        }
        var pos = context.getClickedPos();
        var level = context.getLevel();
        Direction face = context.getClickedFace();
        // Why you didn't add this guys?
        if (face == Direction.UP || face == Direction.DOWN) {
            level.setBlock(pos, state.setValue(FACING, state.getValue(FACING).getClockWise()),2);
            ci.setReturnValue(onWrenched);
            return;
        }

        level.setBlock(pos,state.setValue(FACING_UP,!state.getValue(FACING_UP)),2);
        AllSoundEvents.WRENCH_ROTATE.playOnServer(level, pos, 1, level.random.nextFloat() + .5f);
        ci.setReturnValue(onWrenched);
    }
}
