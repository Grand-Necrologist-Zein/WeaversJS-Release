package dev.kumo.weaversjs.mixin;

import org.spongepowered.asm.mixin.Mixin;

/** Requests post-weave inspection of the regular sculk sensor's native Weavers callback. */
@Mixin(targets = "net.minecraft.world.level.block.entity.SculkSensorBlockEntity$VibrationUser", remap = false)
abstract class SculkAbilitySite {}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
