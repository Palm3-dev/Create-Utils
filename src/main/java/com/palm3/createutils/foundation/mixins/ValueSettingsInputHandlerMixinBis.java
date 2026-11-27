package com.palm3.createutils.foundation.mixins;

import com.palm3.createutils.config.CUConfigs;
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

import static com.palm3.createutils.foundation.items.ksvb_modifier.IKSVBModifier.hasBehaviour;

// Disables the scroll value screen opening when condition are met (set in configs).

@Mixin(targets = "com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsInputHandler")
public abstract class ValueSettingsInputHandlerMixinBis {

    @Inject(
            method = "canInteract",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void canInteract(Player player, CallbackInfoReturnable<Boolean> cir) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel cLevel = mc.level;

        if (!(mc.hitResult instanceof BlockHitResult hitResult))
            return;

        if (cLevel == null)
            return;

        BlockEntity clickedBE = cLevel.getBlockEntity(hitResult.getBlockPos());

        if (!(clickedBE instanceof SmartBlockEntity sbe) || !hasBehaviour(sbe))
            return;

        cir.setReturnValue(!CUConfigs.server().disableKineticScrollValues.get());
    }
}
