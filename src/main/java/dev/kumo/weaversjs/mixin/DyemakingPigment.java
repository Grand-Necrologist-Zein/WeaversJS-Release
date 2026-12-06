package dev.kumo.weaversjs.mixin;

import dev.kumo.weaversjs.PigmentRules;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import xox.labvorty.weaversparadise.blocks.DyemakingBlock;

/** Weavers 1.6.4.1 gathers slots 1–9 into a temporary list before its native RGB average. */
@Mixin(value=DyemakingBlock.class, remap=false)
abstract class DyemakingPigment {
    /** The first List.add gathers the actual input. Later adds accumulate integer channels. */
    @ModifyArg(method="m_213897_", at=@At(value="INVOKE", ordinal=0,
        target="Ljava/util/List;add(Ljava/lang/Object;)Z"), index=0, require=1)
    private Object weaversjs$sample(Object original) {
        return PigmentRules.sample((ItemStack)original);
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
