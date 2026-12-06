// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

/** Optional local declarations for ProbeJS 6.0.1. Recipe builder names are documented in QUALITY-API.md. */
type WeaversQualityGrade = 0 | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10;
type WeaversQualityCalculation = "average" | "lowest" | "highest";
type WeaversWearMode = "preserve_raw" | "preserve_ratio";
type WeaversRepairRequirement = "native" | "at_least_target" | "any";
type WeaversQualityPolicy =
    | { mode: "inherit"; calculation?: WeaversQualityCalculation; ungraded?: "ignore" | WeaversQualityGrade }
    | { mode: "remove" }
    | { mode: "fixed"; value: WeaversQualityGrade };

/** An optional JSDoc type for callers who need stricter types than the generated binding. */
interface WeaversQualityBindings {
    read(stack: Internal.ItemStack_): number | null;
    withQuality(stack: Internal.ItemStack_, grade: WeaversQualityGrade): Internal.ItemStack;
    withoutQuality(stack: Internal.ItemStack_): Internal.ItemStack;
    transition(stack: Internal.ItemStack_, grade: WeaversQualityGrade | null, wearMode: WeaversWearMode): Internal.ItemStack;
    migrateWear(stack: Internal.ItemStack_, previousCapacity: number, wearMode: WeaversWearMode): Internal.ItemStack;
}

/** Optional JSDoc for the ProbeJS weaversjs.quality_repair recipe builder arguments. */
type WeaversRepairArguments = [
    target: InputItem_,
    material: InputItem_,
    materialCost: number,
    repairAmount: number,
    requirement: WeaversRepairRequirement,
    outputGrade?: WeaversQualityGrade
];

/** Shape of config/weaversjs-durability.json. The server reads it at start. */
type WeaversDurabilityGarment =
    | "weaversparadise:cap"
    | "weaversparadise:cotton_cape"
    | "weaversparadise:cotton_crop_top_long_sleeved"
    | "weaversparadise:cotton_hoodie"
    | "weaversparadise:hand_warmers_cotton"
    | "weaversparadise:hand_warmers_silk"
    | "weaversparadise:hand_warmers_wool"
    | "weaversparadise:long_sleeve_cotton"
    | "weaversparadise:overalls"
    | "weaversparadise:pants_cotton"
    | "weaversparadise:pants_jeans"
    | "weaversparadise:pants_silk"
    | "weaversparadise:pants_wool"
    | "weaversparadise:pompon_hat"
    | "weaversparadise:poncho"
    | "weaversparadise:shirt_cotton"
    | "weaversparadise:shirt_silk"
    | "weaversparadise:silk_cape"
    | "weaversparadise:sweater_wool"
    | "weaversparadise:t_shirt"
    | "weaversparadise:tank_top"
    | "weaversparadise:thigh_highs_cotton"
    | "weaversparadise:thigh_highs_silk"
    | "weaversparadise:thigh_highs_wool"
    | "weaversparadise:ushanka"
    | "weaversparadise:wool_cape"
    | "weaversparadise:wool_hoodie"
    | "weaversparadise:wool_vest";
type WeaversDurabilityRule = ({ item: WeaversDurabilityGarment; tag?: never } | { tag: string; item?: never })
    & { base: number; per_grade?: number };
interface WeaversDurabilityConfig {
    rules: WeaversDurabilityRule[];
}
