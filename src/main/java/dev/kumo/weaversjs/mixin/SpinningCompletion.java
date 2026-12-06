package dev.kumo.weaversjs.mixin;

import dev.kumo.weaversjs.ManufacturingEvents;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.IItemHandlerModifiable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;
import xox.labvorty.weaversparadise.blocks.SpinningJennyBlock;
import xox.labvorty.weaversparadise.blocks.entities.SpinningJennyBlockEntity;
import xox.labvorty.weaversparadise.data.recipe.SpinningJennyRecipe;

/** Observes the pinned Weavers 1.6.4.1 server tick's successful slot replacement. */
@Mixin(value = SpinningJennyBlock.class, remap = false)
abstract class SpinningCompletion {
    /**
     * The first dirty mark follows the fiber debit, product placement and
     * progress reset. The other dirty mark only advances time. Locals use the
     * production SRG layout and give the exact chosen slot and recipe.
     */
    @Inject(method = "m_213897_", locals = LocalCapture.CAPTURE_FAILHARD, require = 1,
        at = @At(value = "INVOKE", ordinal = 0, shift = At.Shift.AFTER,
            target = "Lxox/labvorty/weaversparadise/blocks/entities/SpinningJennyBlockEntity;m_6596_()V"))
    private void weaversjs$observe(BlockState state, ServerLevel level, BlockPos pos, RandomSource random,
                                  CallbackInfo ci, BlockEntity entity, SpinningJennyBlockEntity frame,
                                  IItemHandlerModifiable slots, ItemStack fiber, Optional<?> selected, int spoolSlot,
                                  SpinningJennyRecipe recipe, int progress, ItemStack written) {
        try {
            ManufacturingEvents.spinning(level, pos, recipe.m_6423_(), written, slots.getStackInSlot(spoolSlot));
        } catch (RuntimeException exception) {
            ManufacturingEvents.observationFailed(exception);
        }
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
