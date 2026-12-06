package dev.kumo.weaversjs.mixin;

import dev.kumo.weaversjs.ClientStencilTextures;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xox.labvorty.weaversparadise.data.texture.ItemTexture;
import xox.labvorty.weaversparadise.data.texture.TextureRegistry;

/**
 * Weavers Paradise 1.6.4.1 resolves a clothing/material/stencil tuple before selecting its two
 * tint passes. Extend the fallback result at the pinned client lookup so an exact native
 * entry still wins. The authoring fixtures compare the final rendered masks and reload fallback.
 * The native registry lacks removal and resource reload, so the client owns an immutable
 * resolved table. Server eligibility and the barrel's normal settlement use the native path.
 */
@Mixin(value = TextureRegistry.class, remap = false)
abstract class StencilTextureLookup {
    @Inject(method = "find", at = @At("RETURN"), cancellable = true, require = 1)
    private static void weaversjs$stencilMasks(String renderer, String stencil, String material,
            CallbackInfoReturnable<ItemTexture> result) {
        ItemTexture prior = result.getReturnValue();
        ItemTexture resolved = ClientStencilTextures.resolve(renderer, stencil, material, prior);
        if (resolved != prior) result.setReturnValue(resolved);
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
