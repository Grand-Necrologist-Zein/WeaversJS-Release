package dev.kumo.weaversjs.mixin;

import dev.kumo.weaversjs.ClothCommit;
import dev.kumo.weaversjs.ManufacturingEvents;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;
import xox.labvorty.weaversparadise.blocks.ClothcraftingStationBlock;
import xox.labvorty.weaversparadise.blocks.entities.ClothcraftingStationBlockEntity;
import xox.labvorty.weaversparadise.data.recipe.ClothcraftingRecipe;
import xox.labvorty.weaversparadise.data.recipe.ClothcraftingRecipeInput;

/** Inspects only the settlement branch in the pinned Weavers 1.6.4.1 scheduled server tick. */
@Mixin(value = ClothcraftingStationBlock.class, remap = false)
abstract class ClothcraftingCompletion {
    // A block class is a singleton. Keep the transient witness confined to the
    // executing thread, and verify station identity before using it.
    @Unique private static final ThreadLocal<ClothCommit> weaversjs$settlement = new ThreadLocal<>();

    /**
     * The live recipe and score are already selected here and neither stock
     * merge has occurred. Unsupported scores create no witness.
     */
    @Inject(method = "m_213897_", locals = LocalCapture.CAPTURE_FAILHARD, require = 1,
        at = @At(value = "INVOKE",
            target = "Lxox/labvorty/weaversparadise/data/recipe/ClothcraftingRecipe;getSpoolReturn()Lnet/minecraft/world/item/ItemStack;"))
    private void weaversjs$before(BlockState state, ServerLevel level, BlockPos pos, RandomSource random,
                                 CallbackInfo ci, BlockEntity entity, ClothcraftingStationBlockEntity station,
                                 ItemStack input, ClothcraftingRecipeInput wrapped, Optional<?> selected,
                                 ClothcraftingRecipe recipe, int score, List<ItemStack> queue) {
        weaversjs$settlement.remove();
        if (!ManufacturingEvents.observesCloth()) return;
        try {
            var witness = ClothCommit.before(station, recipe, score, queue);
            if (witness != null) weaversjs$settlement.set(witness);
        } catch (RuntimeException exception) {
            ManufacturingEvents.observationFailed(exception);
        }
    }

    /**
     * This invocation follows the queue write inside settlement and precedes
     * the hopper branch. Integrity may retire its journal at this same site.
     * Its ordering is immaterial because KubeJS runs later and the witness
     * relies on committed products, not on private journal state.
     */
    @Inject(method = "m_213897_", require = 1,
        at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lxox/labvorty/weaversparadise/blocks/entities/ClothcraftingStationBlockEntity;setGameOn(Z)V"))
    private void weaversjs$after(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        var witness = weaversjs$settlement.get();
        if (witness == null) return;
        weaversjs$settlement.remove();
        try {
            if (level.m_7702_(pos) instanceof ClothcraftingStationBlockEntity station) witness.after(level, station);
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
