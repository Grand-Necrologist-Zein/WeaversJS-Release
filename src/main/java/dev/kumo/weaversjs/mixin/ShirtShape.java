package dev.kumo.weaversjs.mixin;

import dev.kumo.weaversjs.ClientVisualOptions;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xox.labvorty.weaversparadise.init.WeaversParadiseItems;
import xox.labvorty.weaversparadise.items.clothing.defined.SingleSidedClothingItem;

/**
 * The exact two shirts in Weavers Paradise 1.6.4.1 inherit this constant false getter.
 * The upstream key already writes the flag. Only the physical client reads it here,
 * so Curios, the armor layer and item preview use their native shape and texture paths.
 */
@Mixin(value = SingleSidedClothingItem.class, remap = false)
abstract class ShirtShape {
    @Inject(method = "getFlag", at = @At("RETURN"), cancellable = true, require = 1)
    private void weaversjs$shirtFlag(ItemStack stack, CallbackInfoReturnable<Boolean> result) {
        if (!ClientVisualOptions.enabled(ClientVisualOptions.SHIRTS)
                || (!stack.m_150930_(WeaversParadiseItems.SHIRT_COTTON.get())
                 && !stack.m_150930_(WeaversParadiseItems.SHIRT_SILK.get()))) return;
        var data = stack.m_41783_();
        // Read the existing native NBT byte without creating a tag during rendering.
        if (data != null && data.m_128425_("is_open", Tag.f_178194_))
            result.setReturnValue(data.m_128471_("is_open"));
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
