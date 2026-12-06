package dev.kumo.weaversjs.mixin;

import dev.kumo.weaversjs.VampirismPolicy;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import xox.labvorty.weaversparadise.events.AttributeEvents;

/**
 * Weavers Paradise 1.6.4.1 emits Vampirism's heal from the private callback used by
 * {@code AttributeEvents.entityHurt}. The production bytecode has one heal invocation in
 * that callback. Redirect only that call after the original Curios, global switch, wear,
 * enchantment and damage checks. Target literals use the installed SRG descriptors.
 * Integrated attacks and Forge damage controls in Phase XXIV verify the resulting health.
 */
@Mixin(value=AttributeEvents.class,remap=false)
abstract class VampirismHeal {
    @Redirect(method="lambda$entityHurt$2",
        at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/player/Player;m_5634_(F)V"),
        require=1,allow=1)
    private static void weaversjs$adjustNativeVampirism(Player attacker,float nativeAmount) {
        VampirismPolicy.heal(attacker,nativeAmount);
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
