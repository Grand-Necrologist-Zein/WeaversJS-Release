package dev.kumo.weaversjs;

import dev.latvian.mods.kubejs.event.EventJS;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Detached observation of one committed barrel payment. Each stack accessor copies the private
 * receipt so one listener cannot change a player's item or the next listener's observations. */
public final class DyeingCompletedEvent extends EventJS {
    private final BarrelSettlement.Receipt receipt;
    DyeingCompletedEvent(BarrelSettlement.Receipt receipt) { this.receipt=receipt; }

    public UUID getActorUuid() { return receipt.actor(); }
    public BlockPos getPosition() { return receipt.position(); }
    public ResourceLocation getDimension() { return receipt.dimension(); }
    public ItemStack getOriginalGarment() { return receipt.original().m_41777_(); }
    /** Region names align with the detached costs and bottle transitions in native slot order. */
    public List<String> getAffectedRegions() { return receipt.regions(); }
    /** Sum actual paid charges, including a multi-charge application in a single region. */
    public int getChargesConsumed() { return receipt.costs().stream().mapToInt(Integer::intValue).sum(); }
    public List<Integer> getRegionChargeCosts() { return receipt.costs(); }
    /** Distinguish a paid dye application from pattern-only and exact pass-through claims. */
    public String getOperation() { return receipt.operation(); }
    public List<ItemStack> getBottlesBefore() { return receipt.bottles().stream().map(ItemStack::m_41777_).toList(); }
    public List<ItemStack> getBottlesAfter() { return receipt.residuals().stream().map(ItemStack::m_41777_).toList(); }
    public String getDestination() { return receipt.destination(); }
    public ItemStack getProduct() { return receipt.product().m_41777_(); }
    public List<ItemStack> getConsumedItems() { return receipt.consumed().stream().map(ItemStack::m_41777_).toList(); }
    public List<ItemStack> getReturnedItems() { return receipt.returned().stream().map(ItemStack::m_41777_).toList(); }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
