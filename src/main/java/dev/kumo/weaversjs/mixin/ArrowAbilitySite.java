package dev.kumo.weaversjs.mixin;

import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;

/** Requests post-weave inspection of the pinned native arrow callback by the ability plugin. */
@Mixin(AbstractArrow.class)
abstract class ArrowAbilitySite {}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
