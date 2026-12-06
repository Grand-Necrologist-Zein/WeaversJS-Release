package dev.kumo.weaversjs;

import dev.latvian.mods.kubejs.event.EventJS;
import java.util.List;
import java.util.UUID;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/** A server-thread observation after verified inventory custody. Accessors give each listener
 * detached stacks. Indexed access avoids Rhino's inconsistent treatment of Java List.size. */
public final class LootboxOpenedEvent extends EventJS {
    private final UUID actor;
    private final InteractionHand hand;
    private final ItemStack box;
    private final List<ItemStack> rewards;
    private final boolean creative;

    LootboxOpenedEvent(UUID actor, InteractionHand hand, ItemStack box, List<ItemStack> rewards, boolean creative) {
        this.actor=actor; this.hand=hand; this.box=box.m_41777_();
        this.rewards=rewards.stream().map(ItemStack::m_41777_).toList(); this.creative=creative;
    }

    public UUID getActorUuid() { return actor; }
    public String getOpeningHand() { return hand.name(); }
    public ItemStack getOriginalBox() { return box.m_41777_(); }
    public boolean isCreative() { return creative; }
    public int getConsumedBoxes() { return creative ? 0 : 1; }
    public int getRewardCount() { return rewards.size(); }
    public ItemStack getReward(int index) { return rewards.get(index).m_41777_(); }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
