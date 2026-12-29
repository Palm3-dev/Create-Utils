package com.palm3.createutils.foundation.mixins.create.accessors;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour")
public interface ISVBAccessorMixin {
    @Accessor
    int getMin();
}
