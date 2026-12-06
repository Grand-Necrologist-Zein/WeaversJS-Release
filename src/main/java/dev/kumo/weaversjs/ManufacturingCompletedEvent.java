package dev.kumo.weaversjs;

import dev.latvian.mods.kubejs.event.EventJS;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * A read-only observation of one native manufacturing commit. The product and
 * the returned material are separate roles, even when a recipe gives them the
 * same item identity. Stack accessors return fresh detached copies so a script
 * cannot change the station, the evidence, or what another listener observes.
 */
public final class ManufacturingCompletedEvent extends EventJS {
    private final String workstation;
    private final ResourceLocation dimension;
    private final BlockPos position;
    private final ResourceLocation recipeId;
    private final ItemStack product;
    private final List<ItemStack> returnedItems;
    private final Integer score;
    private final UUID actor, round;
    private final String origin;

    ManufacturingCompletedEvent(String workstation, ResourceLocation dimension, BlockPos position,
                                ResourceLocation recipeId, ItemStack product, List<ItemStack> returnedItems,
                                @Nullable Integer score) {
        this(workstation, dimension, position, recipeId, product, returnedItems, score, null, null, null);
    }

    ManufacturingCompletedEvent(String workstation, ResourceLocation dimension, BlockPos position,
                                ResourceLocation recipeId, ItemStack product, List<ItemStack> returnedItems,
                                Integer score, UUID actor, UUID round, String origin) {
        this.actor = actor;
        this.round = round;
        this.origin = origin;
        this.workstation = workstation;
        this.dimension = dimension;
        this.position = position.m_7949_();
        this.recipeId = recipeId;
        this.product = product.m_41777_();
        this.returnedItems = returnedItems.stream().map(ItemStack::m_41777_).toList();
        this.score = score;
    }

    public String getWorkstation() { return workstation; }
    public ResourceLocation getDimension() { return dimension; }
    public BlockPos getPosition() { return position; }
    public ResourceLocation getRecipeId() { return recipeId; }
    public int getQuantity() { return product.m_41613_(); }
    public ItemStack getProduct() { return product.m_41777_(); }
    public List<ItemStack> getReturnedItems() { return returnedItems.stream().map(ItemStack::m_41777_).toList(); }

    /** The score the native resolver consumed. Spinning has no score. */
    @Nullable public Integer getScore() { return score; }

    /** Co-installed protection does not itself constitute an event authority contract. */
    public String getScoreTrust() {
        if (round != null) return "integrity_verified";
        return score == null ? "not_applicable" : "native_unverified";
    }

    /** Collection, proximity, and native packets do not establish completion ownership. */
    @Nullable public UUID getActorUuid() { return actor; }

    /** Native observation has no stable round identifier or durable event receipt. */
    @Nullable public UUID getTransactionId() { return round; }
    public String getTransactionProvenance() { return round == null ? "unavailable" : "weaving_integrity:v2_paid_round"; }
    public String getCompletionKind() { return round == null ? "native_commit" : "verified_commit"; }

    /** A native commit can follow a reopened active job without exposing its history. */
    @Nullable public String getRecoveryKind() { return origin; }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
