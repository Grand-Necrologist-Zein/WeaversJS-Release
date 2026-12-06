package dev.kumo.weaversjs.mixin;

import dev.kumo.weaversjs.ClientDyeEffects;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xox.labvorty.weaversparadise.data.tooltip_components.DyeTypeRegistry;
import xox.labvorty.weaversparadise.data.tooltip_components.helper.DyeInstance;

/**
 * Weavers Paradise 1.6.4.1 uses this client lookup for tint, tooltip, icon and render type.
 * Extend only its default return so existing exact descriptors are untouched. The native
 * registry is never mutated. The Phase XV bottle and garment frames exercise this hook.
 */
@Mixin(value = DyeTypeRegistry.class, remap = false)
abstract class DyeEffectLookup {
    @Shadow @Final private static DyeInstance DEFAULT;

    @Inject(method = "getDyeType", at = @At("RETURN"), cancellable = true, require = 1)
    private static void weaversjs$authoredDescriptor(String name, CallbackInfoReturnable<DyeInstance> result) {
        if (result.getReturnValue() != DEFAULT) return;
        DyeInstance descriptor = ClientDyeEffects.descriptor(name, DEFAULT);
        if (descriptor != DEFAULT) result.setReturnValue(descriptor);
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
