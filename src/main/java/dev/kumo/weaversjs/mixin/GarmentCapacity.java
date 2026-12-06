package dev.kumo.weaversjs.mixin;

import dev.kumo.weaversjs.DurabilitySession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Weavers Paradise 1.6.4.1 declares this Forge stack-aware overload separately
 * on each audited graded garment below. Forge callers for breakage, repair and
 * the bar already use this virtual method. An unconfigured stack stays native.
 * Jewelry, fixed-capacity garments and other item classes are outside these targets.
 */
@Mixin(targets = {
    "xox.labvorty.weaversparadise.items.clothing.CapItem",
    "xox.labvorty.weaversparadise.items.clothing.CapeCottonItem",
    "xox.labvorty.weaversparadise.items.clothing.CottonCropTopLongSleevedItem",
    "xox.labvorty.weaversparadise.items.clothing.CottonHoodieItem",
    "xox.labvorty.weaversparadise.items.clothing.HandWarmersCottonItem",
    "xox.labvorty.weaversparadise.items.clothing.HandWarmersSilkItem",
    "xox.labvorty.weaversparadise.items.clothing.HandWarmersWoolItem",
    "xox.labvorty.weaversparadise.items.clothing.LongSleeveCottonItem",
    "xox.labvorty.weaversparadise.items.clothing.OverallsItem",
    "xox.labvorty.weaversparadise.items.clothing.PantsCottonItem",
    "xox.labvorty.weaversparadise.items.clothing.PantsJeansItem",
    "xox.labvorty.weaversparadise.items.clothing.PantsSilkItem",
    "xox.labvorty.weaversparadise.items.clothing.PantsWoolItem",
    "xox.labvorty.weaversparadise.items.clothing.PomponHatItem",
    "xox.labvorty.weaversparadise.items.clothing.PonchoItem",
    "xox.labvorty.weaversparadise.items.clothing.ShirtCottonItem",
    "xox.labvorty.weaversparadise.items.clothing.ShirtSilkItem",
    "xox.labvorty.weaversparadise.items.clothing.CapeSilkItem",
    "xox.labvorty.weaversparadise.items.clothing.SweaterWoolItem",
    "xox.labvorty.weaversparadise.items.clothing.TShirtItem",
    "xox.labvorty.weaversparadise.items.clothing.TankTopItem",
    "xox.labvorty.weaversparadise.items.clothing.ThighHighsCottonItem",
    "xox.labvorty.weaversparadise.items.clothing.ThighHighsSilkItem",
    "xox.labvorty.weaversparadise.items.clothing.ThighHighsWoolItem",
    "xox.labvorty.weaversparadise.items.clothing.UshankaItem",
    "xox.labvorty.weaversparadise.items.clothing.CapeWoolItem",
    "xox.labvorty.weaversparadise.items.clothing.WoolHoodieItem",
    "xox.labvorty.weaversparadise.items.clothing.WoolVestItem"
}, remap = false)
abstract class GarmentCapacity extends Item {
    /** The target owners all descend from Item through native clothing classes. */
    protected GarmentCapacity(Properties properties) { super(properties); }
    /**
     * The Forge method name is unmapped in the pinned production SRG JAR.
     * Requiring the injection for each owner catches dependency drift at load.
     * This callback reads the tag and never clamps or writes damage.
     */
    @Inject(method = "getMaxDamage(Lnet/minecraft/world/item/ItemStack;)I",
        at = @At("HEAD"), cancellable = true, require = 1)
    private void weaversjs$configuredCapacity(ItemStack stack, CallbackInfoReturnable<Integer> result) {
        int capacity = DurabilitySession.capacity((Item) (Object) this, stack);
        if (capacity > 0) result.setReturnValue(capacity);
    }

    /**
     * Every audited target inherits the Forge-mapped Item bar width. Add an
     * override on these owners only so an exhausted configured stack cannot
     * produce a negative width. Delegate all other queries to the inherited
     * calculation, including any upstream per-stack color or visibility behavior.
     */
    @Override public int m_142158_(ItemStack stack) {
        int capacity = DurabilitySession.capacity(this, stack);
        return capacity > 0 && stack.m_41773_() >= capacity ? 0 : super.m_142158_(stack);
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
