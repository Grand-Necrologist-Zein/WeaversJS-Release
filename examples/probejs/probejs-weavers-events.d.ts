// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

/** Optional application types for the server-side WeaversEvents bindings discovered by ProbeJS. */
interface WeaversDyemakingCompletion {
    getActorUuid(): Internal.UUID;
    getDimension(): Internal.ResourceLocation;
    getPosition(): Internal.BlockPos;
    getOperation(): "fresh" | "secondary";
    getDestination(): "cursor" | "inventory";
    getProduct(): Internal.ItemStack;
    getQuantity(): number;
    getDeliveredProducts(): Internal.List<Internal.ItemStack>;
    getConsumedItems(): Internal.List<Internal.ItemStack>;
    getReturnedItems(): Internal.List<Internal.ItemStack>;
}

interface WeaversManufacturingCompletion {
    getWorkstation(): "spinning_jenny" | "clothcrafting_station";
    getDimension(): Internal.ResourceLocation;
    getPosition(): Internal.BlockPos;
    getRecipeId(): Internal.ResourceLocation;
    getQuantity(): number;
    getProduct(): Internal.ItemStack;
    getReturnedItems(): Internal.List<Internal.ItemStack>;
    getScore(): number | null;
    getScoreTrust(): "not_applicable" | "native_unverified" | "integrity_verified";
    getActorUuid(): Internal.UUID | null;
    getTransactionId(): Internal.UUID | null;
    getTransactionProvenance(): "unavailable" | "weaving_integrity:v2_paid_round";
    getCompletionKind(): "native_commit" | "verified_commit";
    getRecoveryKind(): "live_start" | "preexisting_active" | null;
}

/** Source-level guide to the matched Internal.DyeingCompletedEvent server binding. */
interface WeaversDyeingCompletion {
    getActorUuid(): Internal.UUID;
    getDimension(): Internal.ResourceLocation;
    getPosition(): Internal.BlockPos;
    getOriginalGarment(): Internal.ItemStack;
    getProduct(): Internal.ItemStack;
    getDestination(): "cursor" | "inventory";
    getChargesConsumed(): number;
    getRegionChargeCosts(): Internal.List<number>;
    getOperation(): "dye" | "stencil_only" | "unchanged";
    getAffectedRegions(): Internal.List<string>;
    getBottlesBefore(): Internal.List<Internal.ItemStack>;
    getBottlesAfter(): Internal.List<Internal.ItemStack>;
    getConsumedItems(): Internal.List<Internal.ItemStack>;
    getReturnedItems(): Internal.List<Internal.ItemStack>;
}
