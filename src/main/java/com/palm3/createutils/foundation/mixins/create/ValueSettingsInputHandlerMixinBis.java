package com.palm3.createutils.foundation.mixins.create;

import com.google.common.collect.ImmutableList;
import com.palm3.createutils.config.CUConfigs;
import com.palm3.createutils.foundation.items.svb_modifier.ISVBMMouseInteraction;
import com.palm3.createutils.foundation.items.svb_modifier.SVBMClientEvents;
import com.palm3.createutils.foundation.items.svb_modifier.implementations.KSVBModifier;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Disables the kinetic scroll value screen opening when condition are met (set in configs).

@Mixin(targets = "com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsInputHandler")
public abstract class ValueSettingsInputHandlerMixinBis {

    @Inject(
            method = "canInteract",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void canInteract(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (!CUConfigs.server().disableKineticScrollValues.get())
            return;

        Minecraft mc = Minecraft.getInstance();
        ClientLevel cLevel = mc.level;

        if (cLevel == null)
            return;

        if (!(mc.hitResult instanceof BlockHitResult hitResult))
            return;

        BlockEntity clickedBE = cLevel.getBlockEntity(hitResult.getBlockPos());

        if (clickedBE instanceof SmartBlockEntity sbe) {
            ImmutableList<ISVBMMouseInteraction> modifiers = SVBMClientEvents.getModifiers();
            if (modifiers != null) {
                for (ISVBMMouseInteraction modifier : modifiers) {
                    if (modifier.getModifier() instanceof KSVBModifier ksvbm && ksvbm.hasBehaviour(sbe))
                        cir.setReturnValue(false);
                }
            }
        }
    }
}
