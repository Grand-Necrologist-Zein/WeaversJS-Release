# Quality crafting and stack helpers

Weavers Paradise stores quality in the root ItemStack NBT key `quality`. Use integral grades from 0 to 10. A stack with no key and a stack with an integer zero are different. This API does not use Seams garment grades.

## Native recipes

In `kubejs/server_scripts`, use the same native serializers as existing recipes. The shaped builder takes a result, a row pattern and a symbol map. The shapeless builder takes a result and an ingredient array. Both accept optional group and category after the required values. Ingredient strings, tags and replacement filters use KubeJS semantics.

```js
ServerEvents.recipes(event => {
    event.recipes.weaversparadise.quality_crafting(
        'minecraft:book', ['AB'], {A: 'minecraft:paper', B: 'minecraft:string'}
    ).id('example:native_book');

    event.recipes.weaversparadise.quality_shapeless_crafting(
        {item: 'minecraft:paper', count: 2}, ['minecraft:feather', 'minecraft:stick']
    ).id('example:native_paper');
});
```

Native shaped assembly creates the item's default stack and can discard the configured count and metadata. Native shapeless keeps the configured count and metadata, and writes quality zero if no input provides quality. The typed builders leave those manufacturing behaviors in place.

## Explicit output policies

Choose one of the WeaversJS serializers to preserve the configured stack and opt in to a recipe-specific quality rule. For an intended replacement, check the current owner and inputs first, then remove or replace that exact ID. Duplicate recipes with matching ingredients can make selection ambiguous.

| Rule | Assembled result |
|---|---|
| `{mode: 'inherit'}` | Average valid integer grades 0–10 across occupied slots, rounding down. This is the default and works with existing recipes. |
| `{mode: 'remove'}` | Clear the `quality` key and keep other metadata. |
| `{mode: 'fixed', value: 6}` | Write the given native integer grade, independently of input quality. |

The inherit rule accepts optional `calculation` values `'average'`, `'lowest'` and `'highest'`. Each eligible slot contributes one grade regardless of its stack size. The optional `ungraded` value is `'ignore'` by default. An integer from 0 to 10 makes an occupied slot without a `quality` key contribute that grade. Empty slots and present but invalid grades never contribute. Only native integer NBT of 0 to 10 is valid. Byte, short, floating-point, string and out-of-range NBT are ignored. If every slot is excluded, the output keeps its configured grade or absence of grade.

```js
/** @type {WeaversQualityPolicy} */
const weakest = {mode: 'inherit', calculation: 'lowest', ungraded: 0}
event.recipes.weaversjs.quality_shapeless(
    {item: 'minecraft:paper', count: 3, nbt: '{CustomModelData:7}'},
    ['#minecraft:wool', 'minecraft:string'], weakest
).id('example:quality/lowest_sample')
```

Use the same WeaversJS build on the server and clients when using the new calculation settings. The accepted fixed, remove and default-inherit packet forms retain their encoding. The recipe preview still displays the configured template because it has no grid to evaluate.

```js
ServerEvents.recipes(event => {
    event.recipes.weaversjs.quality_shaped(
        {item: 'minecraft:paper', count: 3, nbt: '{CustomModelData:7}'},
        ['AB'], {A: 'minecraft:iron_nugget', B: 'minecraft:gold_nugget'},
        {mode: 'inherit'}
    ).id('example:inherit_paper');

    event.recipes.weaversjs.quality_shapeless(
        {item: 'minecraft:paper', count: 3, nbt: '{CustomModelData:7}'},
        ['minecraft:milk_bucket', 'minecraft:wheat'], {mode: 'fixed', value: 6}
    ).id('example:fixed_paper');
});
```

A datapack uses `weaversjs:quality_shaped` or `weaversjs:quality_shapeless`, the corresponding Forge crafting fields and a required `quality_policy` object. Use SNBT in output definitions for numeric type fidelity. Client recipe sync carries the same rule. An inherited recipe's static preview displays the template because an empty preview has no ingredient grades. Ingredient matching and remainders delegate to Forge crafting and registered item behavior. KubeJS-specific crafting callbacks, custom ingredient actions and mirroring overrides are outside the two serializers' policy contract.

## Apply a rule to an individual stack

```js
const original = Item.of('minecraft:paper', '{CustomModelData:7}')
const graded = WeaversQuality.withQuality(original, 6)
const ungraded = WeaversQuality.withoutQuality(graded)
const grade = WeaversQuality.read(graded)
```

`read` returns the stored integer or `null`. Both write helpers return an independent stack and preserve its raw damage. On native garments, changing the grade can lower maximum durability below the copied damage or change which materials can repair it. If your policy selects an item or tag, do that explicitly through a recipe ingredient or before calling a detached-stack helper. Native creation and recycling can write quality again. See [the native lifecycle and durability audit](quality.md).

## Change quality with explicit wear handling

`WeaversQuality.transition(stack, grade, wearMode)` returns a detached copy. Set the grade to a whole number from 0 to 10 or use `null` to remove it. Both modes evaluate the native maximum damage on the copy before and after changing quality.

| Wear mode | Behavior |
|---|---|
| `'preserve_raw'` | Keep the existing raw damage. A previously over-capacity item can receive a higher grade if it fits the new capacity. |
| `'preserve_ratio'` | Round `oldDamage × newMax / oldMax` up to a whole damage point. Rounding up avoids granting back a fraction of durability. The source must be below its old capacity. |

Both modes reject results at or beyond the new capacity, including when rounding reaches the boundary. They reject empty input, malformed or out-of-range stored quality, and malformed or negative damage on wear-bearing items. An absent grade is supported and uses the pinned item's native interpretation. Items with zero capacity both before and after the change keep their existing metadata and use no wear calculation. A capacity changing between zero and a positive value is rejected. An unbreakable tag is preserved. The wear check uses stack capacity even when unbreakable.

```js
const cape = Item.of('weaversparadise:wool_cape', '{quality:10,Damage:121,CustomModelData:7}')
const ungraded = WeaversQuality.transition(cape, null, 'preserve_ratio')
// Result uses 46 of 72 durability. Source keeps 121 of 192.
```

Validation failures throw an exception and leave the original stack untouched. Callers committing an inventory operation must own the server-side slot, confirm the expected input, and handle placement or rejection themselves. Use the existing detached helpers when a caller explicitly needs the historical unchecked raw-damage behavior.

## Author a repair recipe

Use `event.recipes.weaversjs.quality_repair(target, material, materialCost, repairAmount, requirement, outputGrade?)` in server scripts. Target and material are Forge ingredients. Use an exact item ID or a tag written as `'#namespace:tag'`. The 3×3 crafting table takes one damaged, unstackable equipment item in the center and exactly `materialCost` other occupied slots. Each paid slot gives one material unit and may return its ordinary Forge crafting remainder. A stack of two in one slot still pays one unit. The center slot is represented solely by the result.

| Requirement | Material check |
|---|---|
| `'native'` | Each material must also pass the target item's stack-aware `isValidRepairItem(target, material)` predicate, including its literal material rules. |
| `'at_least_target'` | Each material and the target must carry a valid integer grade from 0 to 10. Material grade must meet or exceed the original target grade. |
| `'any'` | The authored material selector supplies the complete material check. |

Cost ranges from 1 to 8 slots. Repair amount ranges from 1 to 32,767 raw damage points per claim and stops at zero damage. The target's source grade, including absence, is preserved when the optional output grade is omitted. An explicit output grade replaces it after payment eligibility is checked. The finished stack must have positive capacity and damage strictly below that capacity. An eligible damaged target may be recovered from over-capacity wear if the repair amount is sufficient. The target must have a valid stored grade or no grade, regardless of material rule. Unbreakable equipment is ineligible under the standard stack damageability check.

```js
ServerEvents.recipes(event => {
    event.recipes.weaversjs.quality_repair(
        'weaversparadise:cotton_cape', 'weaversparadise:cotton_cloth', 2, 17, 'native'
    ).id('example:repair/cotton_cape');
});
```

A datapack recipe uses type `weaversjs:quality_repair` and keys `target`, `material`, `material_cost`, `repair_amount`, `quality_requirement` and optional `output_grade`. The result is assembled from the actual equipment, so the dynamic recipe has no representative static preview for the recipe book or JEI. Match and assembly are read-only operations. The server crafting result slot owns consumption, remainder delivery and the full-inventory behavior. Version-match server and clients.

Each recipe has one target selector. Use disjoint tags and exact-item recipes to avoid two recipe IDs competing for the same grid, or replace an intentional earlier rule by ID. Forge reloads ingredient tags normally. There is no cross-recipe selector priority; see the precedence proposal for any future shared rule selection. [Quality lifecycle and repair audit](quality.md)

ProbeJS 6.0.1 discovery uses the installed Java signatures and the registered recipe schema. The optional [ProbeJS declarations](../examples/probejs/probejs-weavers-quality.d.ts) define stricter grades, wear modes and recipe arguments for script authors. See the , [practical examples](../examples/server_scripts/quality_lifecycle.js) and .

## Configured native capacity

An optional restart-only server rule can change the native capacity of a supported garment. The same stack-aware maximum applies to the transition and repair APIs above. The table is authored as JSON and Forge tags. Ordinary scripts read its effective capacity through `stack.getMaxDamage()`. [Durability rules and migration limits](durability.md)

Use `WeaversQuality.migrateWear(stack, previousCapacity, wearMode)` when previewing an author-directed wear migration under changed capacity rules. It returns a detached copy, retains quality, and requires the old effective capacity as an explicit positive integer. The active `stack.getMaxDamage()` supplies the new capacity. `'preserve_raw'` retains raw damage if it fits. `'preserve_ratio'` rounds up and rejects exhausted historical wear. Both reject an exhausted result. Use the backup and review procedure before committing any replacement. [Migration procedure](durability.md#prepare-a-detached-migration)
