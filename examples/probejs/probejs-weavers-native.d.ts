// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

/** Optional types for the pinned Forge 1.20.1 native JSON passed to event.custom. */
type WeaversNativeIngredient = {item: string} | {tag: string} |
    ({type: string} & Record<string, unknown>);
type WeaversNativeResult = {item: string; count?: number; nbt?: string | Record<string, unknown>};

type WeaversDyeCoreUpgradeJson = {
    type: "weaversparadise:dye_core_upgrade";
    group?: string;
    ingredients: (WeaversNativeIngredient | WeaversNativeIngredient[])[];
    result: WeaversNativeResult;
};

type WeaversPlushieRenamingJson = Omit<WeaversDyeCoreUpgradeJson, "type"> & {
    type: "weaversparadise:plushie_renaming";
    category?: "building" | "redstone" | "equipment" | "misc";
};
