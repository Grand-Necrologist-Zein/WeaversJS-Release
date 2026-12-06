package dev.kumo.weaversjs;

import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import xox.labvorty.weaversparadise.blocks.entities.ClothcraftingStationBlockEntity;
import xox.labvorty.weaversparadise.data.recipe.ClothcraftingRecipe;

/**
 * Short-lived evidence from one native settlement path. The native merge
 * mutates its list in place, so record counts before it begins. Nothing is
 * written to the station or the companion mod's private transaction journal.
 */
public final class ClothCommit {
    private final ClothcraftingStationBlockEntity station;
    private final ResourceLocation recipe;
    private final int score;
    private final ItemStack product;
    private final ItemStack returned;
    private final long priorProduct;
    private final long priorReturn;
    private final boolean sharedIdentity;

    private ClothCommit(ClothcraftingStationBlockEntity station, ResourceLocation recipe, int score,
                        ItemStack product, ItemStack returned, List<ItemStack> queue) {
        this.station = station;
        this.recipe = recipe;
        this.score = score;
        this.product = product;
        this.returned = returned;
        sharedIdentity = !returned.m_41619_() && ItemStack.m_150942_(product, returned);
        priorProduct = count(queue, product);
        priorReturn = sharedIdentity ? 0 : count(queue, returned);
    }

    /** Use the exact recipe local and final score that the native settlement is about to use. */
    public static ClothCommit before(ClothcraftingStationBlockEntity station, ClothcraftingRecipe recipe,
                                    int score, List<ItemStack> queue) {
        var tier = recipe.resolve(score).orElse(null);
        if (tier == null || tier.count() <= 0 || tier.result().m_41619_()) return null;
        ItemStack product = tier.result().m_41777_();
        product.m_41764_(tier.count());
        ItemStack returned = recipe.getSpoolReturn().m_41777_();
        returned.m_41764_(recipe.getSpoolReturnCount());
        return new ClothCommit(station, recipe.m_6423_(), score, product, returned, queue);
    }

    /**
     * Test the actual entitlement increase after the native list commit and
     * inactive write, but before the same scheduled tick can feed a hopper.
     * If product and return share an item identity, require their combined
     * increase and retain each role's known native contribution in the event.
     */
    public void after(ServerLevel level, ClothcraftingStationBlockEntity settled) {
        if (settled != station || settled.getGameOn()) return;
        var queue = settled.getItemsList();
        int returnCount = returned.m_41619_() ? 0 : returned.m_41613_();
        long expectedProduct = product.m_41613_() + (sharedIdentity ? (long) returnCount : 0);
        if (count(queue, product) - priorProduct != expectedProduct) return;
        if (!sharedIdentity && count(queue, returned) - priorReturn != returnCount) return;
        ManufacturingEvents.cloth(level, settled.m_58899_(), recipe, product, returned, score);
    }

    /** Match the same item and tags that Weavers uses when merging pending stacks. */
    private static long count(List<ItemStack> queue, ItemStack specimen) {
        if (specimen.m_41619_()) return 0;
        long amount = 0;
        for (ItemStack stack : queue) {
            if (!stack.m_41619_() && ItemStack.m_150942_(stack, specimen)) amount += stack.m_41613_();
        }
        return amount;
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
