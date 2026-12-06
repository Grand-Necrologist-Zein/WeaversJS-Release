package dev.kumo.weaversjs;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Shared server-thread checks used at the fixed-cell boundary of both dye services.
 * Payment planning, inventory ownership and event dispatch stay with their callers. */
final class DyeCommit {
    private DyeCommit() {}

    /** Include the station family so replacing a block cannot resume the uncertain service. */
    record Location(String family, ResourceLocation dimension, BlockPos position) {}
    static boolean blocked(Location location) { return SettlementFaults.blocked(SettlementFaults.station(location)); }

    /** Compare item identity, metadata and physical stack quantity. */
    static boolean same(ItemStack first, ItemStack second) {
        return first.m_41613_() == second.m_41613_() && ItemStack.m_150942_(first, second);
    }

    /** Do not route the commit through a storage API that can run per-slot callbacks. */
    static boolean fixed(NonNullList<ItemStack> cells, int size) {
        return cells.getClass() == NonNullList.class && cells.size() == size;
    }

    /** Read back the full committed range, including the reserved physical preview cell. */
    static boolean matches(List<ItemStack> actual, List<ItemStack> expected) {
        if (actual.size() != expected.size()) return false;
        for (int i = 0; i < actual.size(); i++)
            if (!same(actual.get(i), expected.get(i))) return false;
        return true;
    }

}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
