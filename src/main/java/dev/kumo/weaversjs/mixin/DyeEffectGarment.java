package dev.kumo.weaversjs.mixin;

import dev.kumo.weaversjs.ClientDyeEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import oshi.util.tuples.Pair;
import xox.labvorty.weaversparadise.renderers.helpers.ColorHandlers;

/**
 * The pinned garment renderer in Weavers Paradise 1.6.4.1 computes RGB and packed light
 * separately from its descriptor. Resolve these two values at the shared handler before its
 * native branches, for a registered authored identity only. Native barrel and equipped
 * render paths still choose their geometry, masks and storage independently.
 */
@Mixin(value = ColorHandlers.class, remap = false)
abstract class DyeEffectGarment {
    @Inject(method = "handle", at = @At("HEAD"), cancellable = true, require = 1)
    private static void weaversjs$authoredColor(String name, int primary, int secondary, int storedLight,
            LivingEntity wearer, int packedLight, int tick, CallbackInfoReturnable<Pair<Integer,Integer>> result) {
        var resolved = ClientDyeEffects.garment(name, primary, secondary, storedLight, packedLight);
        if (resolved != null) result.setReturnValue(resolved);
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
