package dev.kumo.weaversjs.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Slice;
import xox.labvorty.weaversparadise.blocks.DyemakingBlock;
import xox.labvorty.weaversparadise.blocks.entities.DyemakingBlockEntity;
import xox.labvorty.weaversparadise.init.WeaversParadiseItems;

/**
 * Weavers Paradise 1.6.4.1 allocates the fresh potion-branch result in local 22 of its
 * scheduled server tick. This slice ends at the first output publication, before the separate
 * existing-bottle branch reuses that local. The required single match pins this to the audited
 * production method. Native slot selection, mixing, preview synchronization and payment continue.
 */
@Mixin(value = DyemakingBlock.class, remap = false)
abstract class FreshBottleLight {
    /** An author opts in on the actual core. Missing, wrongly typed or invalid light leaves native defaults. */
    @ModifyVariable(method = "m_213897_", index = 22, at = @At("STORE"), require = 1, allow = 1,
        slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/Item;m_7968_()Lnet/minecraft/world/item/ItemStack;"),
            to = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraftforge/items/wrapper/SidedInvWrapper;setStackInSlot(ILnet/minecraft/world/item/ItemStack;)V")))
    private ItemStack weaversjs$freshProperties(ItemStack fresh, BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
        if (!(world.m_7702_(pos) instanceof DyemakingBlockEntity table)) return fresh;
        ItemStack core = table.getItemHandler().getStackInSlot(12);
        var data = core.m_41783_();
        if (!core.m_150930_(WeaversParadiseItems.DYE_CORE.get()) || data == null) return fresh;
        // Native charge display has a ten-charge scale. A marked paid core may lower the
        // initial amount. The existing-bottle branch owns its previous charge balance.
        if (data.m_128425_("weaversjs:fresh_charges", 3)) {
            int charges = data.m_128451_("weaversjs:fresh_charges");
            if (charges >= 1 && charges <= 10) fresh.m_41784_().m_128405_("amount", charges);
        }
        if (data.m_128425_("weaversjs:inherit_fresh_light", 1) && data.m_128445_("weaversjs:inherit_fresh_light") == 1
                && data.m_128425_("lightValue", 3)) {
            int light = data.m_128451_("lightValue");
            if (light >= 0 && light <= 15) fresh.m_41784_().m_128405_("lightValue", light);
        }
        return fresh;
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
