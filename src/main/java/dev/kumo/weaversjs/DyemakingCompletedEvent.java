package dev.kumo.weaversjs;

import dev.latvian.mods.kubejs.event.EventJS;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Detached observation of one committed table payment. Each stack accessor copies the private
 * receipt so one listener cannot change a player's item or the next listener's observations. */
public final class DyemakingCompletedEvent extends EventJS {
    private final DyeTableSettlement.Receipt receipt;
    DyemakingCompletedEvent(DyeTableSettlement.Receipt receipt) { this.receipt=receipt; }

    public UUID getActorUuid() { return receipt.actor(); }
    public BlockPos getPosition() { return receipt.position(); }
    public ResourceLocation getDimension() { return receipt.dimension(); }
    public String getOperation() { return receipt.operation(); }
    public String getDestination() { return receipt.destination(); }
    /** Historical single-stack getter. A batch returns its first legal one-bottle stack. */
    public ItemStack getProduct() { return receipt.products().get(0).m_41777_(); }
    /** Every delivered bottle appears once. Copies stay independent of each destination. */
    public List<ItemStack> getDeliveredProducts() {
        // A public list implementation also permits Rhino to invoke indexed access.
        var copies=new ArrayList<ItemStack>(receipt.products().size());
        for (ItemStack stack : receipt.products()) copies.add(stack.m_41777_());
        return copies;
    }
    public int getQuantity() { return receipt.products().size(); }
    public List<ItemStack> getConsumedItems() { return receipt.consumed().stream().map(ItemStack::m_41777_).toList(); }
    public List<ItemStack> getReturnedItems() { return receipt.returned().stream().map(ItemStack::m_41777_).toList(); }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
