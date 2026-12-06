package dev.kumo.weaversjs.mixin;

import dev.kumo.weaversjs.AbilityPolicy;
import net.minecraftforge.event.entity.player.PlayerEvent.BreakSpeed;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import xox.labvorty.weaversparadise.events.AttributeEvents;

/**
 * Weavers Paradise 1.6.4.1 writes one additive coefficient after its native Curios,
 * durability and enchantment checks. Alter that constant at the native listener,
 * retaining its ordering and its untouched base speed on both logical sides.
 */
@Mixin(value = AttributeEvents.class, remap = false)
abstract class GracefulBonus {
    @ModifyConstant(method = "lambda$modifyMiningSpeed$4", constant = @Constant(floatValue = 0.1F),
        require = 1, allow = 1)
    private static float weaversjs$adjustBonus(float coefficient, BreakSpeed event, ICuriosItemHandler handler) {
        return AbilityPolicy.graceful(coefficient, event.getEntity());
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
