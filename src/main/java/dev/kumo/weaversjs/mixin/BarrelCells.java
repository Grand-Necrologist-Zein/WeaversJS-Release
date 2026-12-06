package dev.kumo.weaversjs.mixin;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import xox.labvorty.weaversparadise.blocks.entities.DyeingBarrelBlockEntity;

/** Weavers Paradise 1.6.4.1 exposes a sided handler at the barrel. Access the backing
 * list for preflight and verified writes so no handler can split an in-progress payment. */
@Mixin(value = DyeingBarrelBlockEntity.class, remap = false)
public interface BarrelCells {
    @Accessor("stacks")
    NonNullList<ItemStack> weaversjs$cells();
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
