# Authoring pigments and dye-core transitions

Authoritative tables accept declared vessels and repeat fresh-bottle outputs through a single capacity-checked claim. Custom materials use the native sampling path. [Vessel and batch API](dye-vessels.md)

Configure pigment material counts, per-region bottle charge costs and native garment restrictions in authoritative mode. Color sampling and the accepted detached-stack APIs remain independent of pricing. [Pricing contract and examples](dye-costs.md)

A paid application at an opted-in barrel exposes the actual original and delivered garment, ordered regions and charge transitions in server scripts. [Completion API](manufacturing-events.md) · [Example](../examples/kits/dye-table/server_scripts/observe_barrel.js)

The optional table integration supports server-owned single-bottle settlement and the `WeaversEvents.dyemakingCompleted` event. Install the one-line server option and restart to enable the native table integration. Omitting the option keeps native payment. Later versions add server-owned pigment and region prices, garment eligibility, vessel returns and bounded fresh batches. [Prices](dye-costs.md) and [vessels](dye-vessels.md) describe the current contract. [Example option](../examples/kits/dye-table/config/weaversjs-dye-table.txt) · [Settlement contract](dye-settlement.md)

These opt-in interfaces target Weavers Paradise 1.6.4.1, Forge 47.4.28 and KubeJS 2001.6.5-build.26 on Minecraft 1.20.1. A pack can use either interface independently. The JAR ships with an empty palette and zero transition recipes.

## Give an existing item a mixing color

1. Place a UTF-8 JSON array in `config/weaversjs-pigments.json`. Each entry has `rgb` in `#RRGGBB` and exactly one selector. Use `item` with a registered item ID, or `tag` with a namespaced item tag ID without a leading `#`.
2. Add the item to `weaversparadise:custom_dyes` in an ordinary KubeJS item-tag event or datapack. Keep the native pigment in that tag. Keep both items outside `weaversparadise:vanilla_dyes`, which the native station checks first.
3. Restart the server or reopen the integrated server. Place the item in a pigment slot at the Dye-Making Table. For the sample brick (`#123456`) and one slot of native red dye, the resulting primary color is `#61313E`. Stacking more items in either slot changes how many times the operation can be paid.

The palette accepts up to 256 definitions and 65,536 bytes. The server resolves all exact-item rules first, then expands the tags against the startup registry. An exact rule wins even when two tags contain that item. Two unshadowed tag matches reject the entire file, including when their colors agree. Duplicate selectors, unknown items, invalid RGB, and tags with zero eligible members also reject it. Exact selectors for air, native pigment or vanilla-tagged dyes are invalid. Mixed tags skip those protected members. A missing file supplies an empty palette. Startup validation can occur after world preparation.

On data reload, the startup colors stay frozen. Removing an item from the palette's selector tag leaves its resolved color intact. Adding an item to that tag gives it no new color until restart. Current membership in `weaversparadise:custom_dyes` still gates sampling, and current `vanilla_dyes` membership wins. Removing the native pigment from custom admission disables the temporary pigment sample. Restart after changing the palette or its intended selector membership. The server sends ordinary native result stacks. Install a matched WeaversJS build on the client to decode expanded transition names.

[Exact-item palette](../examples/kits/dye-table/config/weaversjs-pigments.json) · [Tag with an exact exception](../examples/kits/dye-table/config/weaversjs-tag-pigments.json) · [Companion item tags and recipes](../examples/kits/dye-table/server_scripts/native_dye_types.js)

## Change one existing dye core at a crafting table

```js
ServerEvents.recipes(event => {
    event.recipes.weaversjs.dye_core_transition('minecraft:flint', 'lamp', 'lamp', -3, 1)
.id('example:dim_core');
});
```

| Parameter | Contract |
| --- | --- |
| `material` | An ordinary KubeJS input ingredient, including an item or `#namespace:tag`. |
| `from_type`, `to_type` | Exact stored names in the pinned native catalogue or the [configured effect set](dye-effects.md). The source core must carry its selected name and an integer `lightValue` from 0 through 15. |
| `light_delta` | Whole number from −15 through 15. Add it to the old light and clamp to 0 through 15. A change of type permits zero delta. |
| `material_cost` | Whole number from 1 through 8. Use exactly that many occupied material slots with one core in its own slot. A taller material stack still counts as one occupied slot. |

The result copies the input core with count one, retaining its display name and other metadata. The recipe updates only the type and light fields. Standard crafting handles ingredient debits and remainders on claim. A same-type recipe with zero delta is invalid. A valid definition that reaches a clamped no-op returns an empty result, as does a malformed input core. Use distinct inputs to avoid overlap with another shapeless recipe. Recipe ordering is the pack author's responsibility.

For fixed-output recipes use ordinary KubeJS. For the native redstone/glowstone behavior use the accepted native upgrade template. The opt-in serializer has no output quantity control. Additional result fields are invalid in its direct JSON format. Vanilla crafting and native bottle production have distinct light behavior. A lamp core at light 4 produced a fresh lamp bottle at light 15.

Matched ProbeJS discovery generated this call signature on the installed build:

```ts
dye_core_transition(material: InputItem_, from_type: string, to_type: string, light_delta: number, material_cost: number): Special.Recipes.DyeCoreTransitionWeaversjs
```

The palette is server configuration. Its keys do not appear as recipe arguments. [Native lifecycle](dyes.md)

## fresh-bottle light

A pack author can set the byte flag `"weaversjs:inherit_fresh_light":1b` on a native core. The server reads the core in slot 12 when the pinned native table constructs a fresh bottle. It copies an integer `lightValue` from 0 through 15. Omitting the flag keeps stock behavior. Missing cores, missing or differently typed light, an out-of-range integer and a string-valued flag all gave the native fresh light of 15 in the fixture. The existing-bottle branch keeps the bottle's own light. Repeated paid operations with valid marked cores at light 4 each delivered a fresh bottle at light 4.

```js
// Supply the resulting stack through the author's own recipe, loot or other policy.
var dimLampCore = Item.of('weaversparadise:dye_core',
    '{dyeType:"lamp",lightValue:4,"weaversjs:inherit_fresh_light":1b}');
```

The marker is author-controlled stack NBT and survives normal copies of that core. It needs no client configuration. Light here is stored item metadata. The trial measured the synced preview and delivered bottle. World lighting and individual rendered effects require separate tests.

## detached garment operations

Choose `base` or `stencil` for a native single-sided garment. For a double-sided garment use `left_base`, `left_stencil`, `right_base` or `right_stencil`. These methods accept items in the native namespace whose class implements the corresponding native layout.

| Call | Result |
| --- | --- |
| `WeaversDyes.inspect(garment, region)` | A detached compound with `type`, `light`, `primaryRed/Green/Blue` and `secondaryRed/Green/Blue`. It reports the stored effect name. Changing this compound leaves the garment alone. |
| `WeaversDyes.withBottle(garment, region, bottle)` | A garment copy with eight region fields taken from a valid native bottled dye. Use a supported native or configured effect. The caller controls any subsequent payment. |
| `WeaversDyes.resetRegion(garment, region)` | A garment copy with precisely that region restored from the concrete item's fresh template. Both RGB triplets, effect and light are restored together. The garment keeps its stencil and can display that region again. |

RGB fields must be native integers in 0–255 and light must be an integer in 0–15. A present, nonblank string is required for the stored type. Unsupported items, side names, incomplete source regions or invalid values raise an error. A stencil-region edit changes stored color even when there is no visible stencil. Add or remove an actual stencil through its own mechanic. Use ordinary KubeJS NBT access when one known field is sufficient.

```js
// jacket and swatch are stacks supplied by the caller.
var before = WeaversDyes.inspect(jacket, 'base');
var preview = WeaversDyes.withBottle(jacket, 'base', swatch);
var reset = WeaversDyes.resetRegion(preview, 'base');
```

The optional paid example uses KubeJS's existing shapeless recipe with `modifyResult`. A dyed shirt and one author-chosen material yield the same shirt with its base region restored. It rejects an already clean shirt. Clay is the example pack's choice. The add-on supplies no default cleaning recipe. A real server-side crafting result-slot claim validated both the changed output and the material debit. [Working example](../examples/server_scripts/dye_region_cleaning.js) · [Matched ProbeJS signatures](../examples/probejs/probejs-weavers-dyes.d.ts)

## Choosing a native effect

Use the stored spelling in the catalogue, including underscores. `default` selects the fallback descriptor. All other listed names have their own registered entry. The paid transition and detached bottle writer reject unregistered names. Inspection can still report a pre-existing string. Some stock recipes omit `lightValue`. Choose a valid starting core or author an explicit input template. Use matched builds and effect definitions on both sides. The serializer permits names up to 64 characters in the recipe decoder. [Complete native catalogue](catalogues/native-dye-catalogue.json) · [Declarative effects](dye-effects.md)

## Set the initial charges of a fresh bottle

Put the integer NBT field `"weaversjs:fresh_charges":3` on the core consumed in the fresh-potion branch. Valid integers are 1–10, the native full-bottle limit. A missing field, string, zero or out-of-range value keeps the native 10. An existing bottle mixed with a secondary color retains its previous charge count. The light flag is independent. A barrel using a one-charge bottle returns glass on a successful application. Each station uses native payment by default. A server can independently enable its authoritative settlement option.

The example supplies a paid starting core and a paid transition from `default` to `rainbow`. Substitute an ingredient or use a different registered native effect in a pack-owned recipe. [Practical authoring example](../examples/kits/dye-table/server_scripts/native_dye_types.js)

## Decorative Blahaj

The three detached region operations also accept the exact native `weaversparadise:blahaj` block item. Its four region names and strict field validation match the double-sided layout. Start with the native default stack. The paid barrel and wearable stencil authoring retain their established input contracts. [Decorative state and examples](decorative-items.md)
