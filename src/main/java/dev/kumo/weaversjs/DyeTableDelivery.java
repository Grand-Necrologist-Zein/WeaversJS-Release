package dev.kumo.weaversjs;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Reserves cursor, inventory and station returns against detached lists. Delivery uses the
 * native reverse menu order. Inventory returns merge exact metadata before taking free cells. */
final class DyeTableDelivery {
    private final SettledDyeMenu menu;
    final List<ItemStack> before;
    final List<ItemStack> after;
    final ItemStack cursorBefore;
    private ItemStack cursorAfter;

    DyeTableDelivery(SettledDyeMenu menu, ServerPlayer player) {
        this.menu = menu;
        before = player.m_150109_().f_35974_.stream().map(ItemStack::m_41777_).toList();
        after = new ArrayList<>(before);
        cursorBefore = menu.m_142621_().m_41777_();
        cursorAfter = cursorBefore;
    }

    /** Reserve one physical result per call. Cursor delivery requires an empty hand. */
    boolean product(ItemStack stack, boolean inventory) {
        if (inventory) return putInInventory(stack,false);
        if (!cursorAfter.m_41619_()) return false;
        cursorAfter = stack;
        return true;
    }

    ItemStack cursorAfter() { return cursorAfter; }

    /** A return to the origin can occupy a vacated cell or join exact residual metadata. */
    boolean returned(List<ItemStack> stock, int slot, ItemStack stack, DyeVessels.Destination destination) {
        if (stack.m_41619_()) return true;
        if (destination == DyeVessels.Destination.INVENTORY) return putInInventory(stack,true);
        ItemStack retained=stock.get(slot);
        if (!retained.m_41619_() && !ItemStack.m_150942_(retained,stack)) return false;
        int count=retained.m_41613_()+stack.m_41613_();
        if (count>Math.min(64,stack.m_41741_())) return false;
        stock.set(slot,stack.m_255036_(count));
        return true;
    }

    /** Run merge and empty passes separately. The simulation accounts for every earlier
     * product and return so two entries can never reserve the same capacity. */
    private boolean putInInventory(ItemStack stack, boolean merge) {
        int remaining=merge ? add(stack,stack.m_41613_(),true) : stack.m_41613_();
        return add(stack,remaining,false)==0;
    }

    private int add(ItemStack stack, int remaining, boolean merge) {
        for (int i=menu.f_38839_.size()-1; i>=13 && remaining>0; i--) {
            int index=menu.m_38853_(i).getSlotIndex();
            if (index<0 || index>=36) continue;
            ItemStack existing=after.get(index);
            boolean fits=merge ? !existing.m_41619_() && ItemStack.m_150942_(existing,stack) : existing.m_41619_();
            if (!fits) continue;
            int change=Math.min(remaining,Math.min(64,stack.m_41741_())-existing.m_41613_());
            if (change<=0) continue;
            after.set(index,stack.m_255036_(existing.m_41613_()+change));
            remaining-=change;
        }
        return remaining;
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
