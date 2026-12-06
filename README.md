# WeaversJS

![WeaversJS release banner with the project’s purple ram](assets/branding/banner.png)

WeaversJS adds typed recipes and opt-in KubeJS authoring to [Weavers Paradise](https://www.curseforge.com/minecraft/mc-mods/weavers-paradise) on Minecraft 1.20.1. Pack authors can choose how cloth is produced, what quality means for a recipe, and how garments, dyes, decorative items and lootboxes fit their pack. WeaversJS is independently developed. Installing it leaves the native gameplay rules in charge until you author an opt-in recipe, rule or definition.

**We provide the capabilities. The modpack developer decides the rules.**

> [!WARNING]
> **Experimental payment options.** Authoritative dye table, barrel and tagged armor-lootbox settlement are off by default. A demonstrated split save lost an item even after a transaction appeared complete. Synchronous incident writes can stall server ticks. Use coordinated stopped backups, test on a spare copy, and reconcile holds before resuming affected play. A backup or incident marker cannot guarantee recovery of every lost item. [Recovery](docs/settlement-recovery.md) · [Alpha limitations](docs/known-limitations.md)

## Contents

- [In-game gallery](#in-game-gallery)
- [Installation and compatibility](#installation-and-compatibility)
- [Quick start](#quick-start)
- [Spinning Jenny](#spinning-jenny)
- [Clothcrafting Station](#clothcrafting-station)
- [Quality system](#quality-system)
- [Durability and repair](#durability-and-repair)
- [Manufacturing and settlement events](#manufacturing-and-settlement-events)
- [Dye customization](#dye-customization)
- [Dye effects](#dye-effects)
- [Stencils](#stencils)
- [Equipment abilities](#equipment-abilities)
- [Decorative items](#decorative-items)
- [Lootboxes](#lootboxes)
- [JEI](#jei)
- [ProbeJS and Rhino](#probejs-and-rhino)
- [Multiplayer](#multiplayer)
- [Troubleshooting and recovery](#troubleshooting-and-recovery)
- [Known limitations](#known-limitations)
- [Attribution and licensing](#attribution-and-licensing)

## In-game gallery

[![Native Jenny recipe page showing three bricks and a wool spool](assets/platform/01-spinning-jenny.png)](assets/gallery/01-spinning-jenny.png)

[![Authored clothcrafting tier for 100–127 points](assets/platform/02-clothcrafting-rewards.png)](assets/gallery/02-clothcrafting-rewards.png)

[![Native crafting screen with a grade-five Cotton Cape tooltip](assets/platform/05-quality-crafting.png)](assets/gallery/05-quality-crafting.png)

See the [full gallery](GALLERY.md) for the native and corrected JEI pair, garment durability, pigments and both phases of an animated dye.

## Installation and compatibility

| Component | Tested version | Scope |
| --- | --- | --- |
| Minecraft Java Edition / Forge / Java | 1.20.1 / 47.4.28 / 17 | On each runtime |
| WeaversJS | 1.0.0-alpha.1 | Same build on every client and server |
| Weavers Paradise / KubeJS | 1.6.4.1 / 2001.6.5-build.26 | Required on both sides |
| VortyLib / Curios | 1.2.6.2 / 5.14.1+1.20.1 | Native runtime dependencies |
| Architectury / Rhino | 9.2.14 / 2001.2.3-build.10 | KubeJS runtime dependencies |
| JEI / ProbeJS / LootJS | 15.56.0.205 / 6.0.1 / 2.13.1 | Optional client viewer, declaration generator and loot authoring |

Put the JAR and required dependencies in `mods/`. Use `kubejs/server_scripts/` for recipes and observers. Use `kubejs/startup_scripts/` on both sides for matching stencil registries. Use `kubejs/client_scripts/` for JEI information. Read which settings require a full restart before deploying scripts and configuration. [Installation](docs/installation.md) · [Configuration](docs/configuration.md)

## Quick start

Save this file as `kubejs/server_scripts/spinning.js`. Launch a copied instance or run `/reload` from a world with operator permissions. Put three bricks and an empty spool into the Spinning Jenny. The operation pays those inputs and makes one wool spool after 20 ticks.

```js
ServerEvents.recipes(event => {
    event.recipes.weaversparadise.spinning_jenny(
        'weaversparadise:wool_spool', 'minecraft:brick',
        'weaversparadise:empty_spool', 3, 20
    ).id('example:three_brick_spool')
})
```

Check the KubeJS server log for registration, script or validation errors. An existing specialized schema can own the same serializer. Choose one owner before proceeding. Use an input with one effective recipe. To retire an earlier rule deliberately, add `event.remove({ id: 'yourpack:old_spinning_recipe' })` before registering its replacement. Replace the sample ID with the exact ID in your pack, and verify the station again after reload. [Recipe reference](docs/recipes.md)

## Spinning Jenny

| Builder argument | Meaning |
| --- | --- |
| `result` | One legal result stack of quantity one. An item object can supply NBT. |
| `input` | Fiber ingredient, as an item ID or eligible Forge ingredient such as `'#minecraft:wool'`. |
| `catalyst` | Separate ingredient, commonly an empty spool. |
| `count_required` | Positive whole number of input units the station debits. Choose a count the input slot can hold. |
| `craft_time` | Optional positive whole number of ticks. With it omitted, the native decoder supplies its default. |

Change the last two arguments independently to tune the material cost and time. Match catalyst eligibility and stack size with actual station payment. [Complete spinner and loom script](examples/server_scripts/cloth_score_rewards.js)

## Clothcrafting Station

```js
ServerEvents.recipes(event => {
    event.recipes.weaversparadise.clothcrafting(
        'minecraft:prismarine_shard', 'minecraft:stick', 480,
        [
            {min_score: 0, max_score: 70, result: {item: 'minecraft:paper'}, count: 1},
            {min_score: 80, max_score: 99, result: {item: 'weaversparadise:cotton_cloth', nbt: '{quality:4}'}, count: 2},
            {min_score: 100, max_score: 127, result: {item: 'weaversparadise:silk_cloth', nbt: '{quality:9,example:1b}'}, count: 3}
        ], 4, 2
    ).id('example:graded_weave')
})
```

| Builder argument | Meaning |
| --- | --- |
| `ingredient` | Spool ingredient. Use a unique effective item or tag input. |
| `spool_return` | Auxiliary return, which can be a different item. |
| `game_duration` | Positive duration in ticks. |
| `tiers` | Nonempty ordered array. Inclusive exact integer endpoints are in 0–2,147,483,647 and must advance without overlap. |
| `spool_cost` / `spool_return_count` | Input debit and auxiliary return count. The return count may be zero. |
| `result` / `count` within a tier | Item and metadata, followed by quantity. Keep quantity within the item's stack capacity. |

The example pays four shards and uses a 480-tick round. Matched tiers also produce two sticks. Score 99 yields two grade-4 cotton cloths. Scores 100 through 127 yield three grade-9 silk cloths. Scores 71–79 and 128 or higher have no matching tier. Test what happens to a paid round at an uncovered score on your installation. An optional companion can take an unsupported-round refund path.

For quantity-only rewards, keep one ungraded result across tiers and vary `count`. For quality progression, keep the result ID and quantity and vary the integer NBT grade. The number of tiers is author-controlled. Changing eligible scores leaves the point-awarding algorithm in place. The 100-point boundary was qualified with a seeded score, so playability at that threshold depends on your settings and gameplay. [Tier formats, examples and boundaries](docs/clothcrafting.md)

## Quality system

Grades are integer NBT `quality` values from 0 to 10. A stack with no key is ungraded. A string or out-of-range value supplies no valid sample. Ordinary native quality recipes use native assembly. Use the opt-in `weaversjs:quality_shaped` or `weaversjs:quality_shapeless` serializer for explicit policies.

```js
ServerEvents.recipes(event => {
    event.recipes.weaversjs.quality_shapeless(
        {item: 'minecraft:paper', count: 3, nbt: '{CustomModelData:7}'},
        ['minecraft:iron_nugget', 'minecraft:gold_nugget'],
        {mode: 'inherit', calculation: 'lowest', ungraded: 'ignore'}
    ).id('example:low_grade_paper')
})
```

| Policy | Result |
| --- | --- |
| `{mode: 'inherit'}` | Averages valid occupied-slot grades, rounding down. Skips ungraded inputs by default. |
| `calculation: 'lowest'` or `'highest'` | Picks the lowest or highest included grade. |
| `ungraded: 'ignore'` or an integer 0–10 | Skips missing/invalid grades or includes your fallback value. With no valid or fallback samples, the result is ungraded. |
| `{mode: 'fixed', value: 6}` / `{mode: 'remove'}` | Sets the stated grade or clears the grade key. Retains other output metadata. |

`WeaversQuality.read(stack)` returns a valid grade or `null`. `withQuality(stack, 6)` and `withoutQuality(stack)` return copies with raw damage and unrelated metadata preserved. Pay or replace an inventory stack through the operation that owns it. [Full quality reference](docs/quality.md) · [Policy scripts](examples/server_scripts/quality_calculations.js)

## Durability and repair

Put `{"rules":[{"item":"weaversparadise:wool_cape","base":180,"per_grade":3}]}` in `config/weaversjs-durability.json` on the server and restart. A grade-4 cape has capacity 192. An omitted `per_grade` uses zero. Capacities for all grades must fit 1–32,767. Malformed or missing grade uses base for a selected item. Exact items override tag rules, and any remaining tag overlap rejects the table. Other equipment uses its native capacities.

```js
const regraded = WeaversQuality.transition(cape, 6, 'preserve_ratio')
const migrated = WeaversQuality.migrateWear(cape, 180, 'preserve_raw')
```

Pass an equipped item's actual previous effective capacity to `migrateWear`. These helpers produce detached copies. A ratio rounds damage up. A raw-preserving transition fails if wear would exhaust the destination. Changing config itself leaves saved raw damage in place. Test a backup before lowering capacities.

For paid repair, register `event.recipes.weaversjs.quality_repair('weaversparadise:cotton_cape', 'weaversparadise:cotton_cloth', 2, 17, 'native')`. Use a damaged cape in the center of a 3×3 grid and one cloth in each of two other slots. This removes up to 17 raw damage and preserves quality. Material checks can use `native`, `at_least_target` or `any`. [Capacity and migration](docs/durability.md) · [Repair parameters](docs/quality.md#author-a-repair-recipe)

## Manufacturing and settlement events

```js
WeaversEvents.clothcraftingCompleted(event => {
    const returns = []
    event.getReturnedItems().forEach(stack => returns.push(String(stack.id)))
    console.info(String(event.getRecipeId()) + ' produced ' + event.getQuantity()
        + ' at score ' + event.getScore() + ' with returns ' + returns.join(', '))
})
```

| Subscription | Authority and timing |
| --- | --- |
| `WeaversEvents.spinningCompleted` | Observes native Jenny commitment. |
| `WeaversEvents.clothcraftingCompleted` | Observes native loom completion. The optional companion gives stronger actor and score provenance. |
| `WeaversEvents.dyemakingCompleted` / `dyeingCompleted` | Experimental authoritative table / barrel claims only. Detached observations are dispatched at server tick end after physical readback. |
| `WeaversLootboxEvents.opened` | Experimental authored lootbox after verified delivery, synchronously in the server operation. |

Use the server script callbacks to log or queue a best-effort notification to an external system. Getters provide detached copies. Listener exceptions cannot undo payment. Completion events are in-memory observations and do not replay after a crash. Durable rewards need their own idempotence and reconciliation design. [All event getters and authority](docs/manufacturing-events.md) · [Lootbox getters](docs/lootboxes.md#observe-a-verified-delivery)

## Dye customization

Add an item to `weaversparadise:custom_dyes` and map it to a color with `[{"item":"minecraft:brick","rgb":"#123456"}]` in `config/weaversjs-pigments.json`. Restart before sampling. An exact item can override tag selection. Vanilla dye membership keeps priority.

```js
event.recipes.weaversjs.dye_core_transition('minecraft:flint', 'lamp', 'lamp', -3, 1)
    .id('example:dim_core')
```

This crafting-table recipe pays one flint and a valid lamp core. The resulting copy has light reduced by three and clamped to 0–15. The core can opt into fresh-bottle light inheritance with the byte marker `"weaversjs:inherit_fresh_light":1b` and set initial charges with integer `"weaversjs:fresh_charges":3` (1–10). Existing-bottle mixing retains its source bottle's own values where described in the reference.

`WeaversDyes.withBottle(garment, 'base', bottle)` copies the validated region properties without paying from inventory. `inspect` reports a detached region and `resetRegion` restores its native template. Double-sided garments use `left_base`, `left_stencil`, `right_base` or `right_stencil`. Paid experimental table rules can price pigments, choose vessels or source items, return containers and produce batches of one to four fresh bottles. The separately opted-in barrel can price changes per region. [Dye API](docs/dyes.md) · [Pricing](docs/dye-costs.md) · [Vessels and returns](docs/dye-vessels.md)

## Dye effects

Put the sample definitions in `config/weaversjs-dye-effects.json` on both peers and restart. A row defines a stable ID, translation key, optional presentation choices and built-in render descriptor. The sample uses `swatch_color: "ping_pong"`, `garment_color: "ping_pong"` and `period_ticks: 80` to interpolate between the native primary and secondary bottle colors. The period must be even and 20–24,000 ticks. Before a world clock exists, the primary color is used. Stored render light affects the supported surfaces without placing a world light source. [Fields and bounds](docs/dye-effects.md) · [Animated example](examples/kits/dye-effects)

## Stencils

Register on both sides using `StartupEvents.registry('item', ...)`. In the callback create a `weaversjs:stencil` and call `.garment(garmentId, baseMask, overlayMask)`. The sample registers a Signal Stencil with masks for a native T-shirt and hand warmers. An item can use `.garmentVariant(garmentId, variant, baseMask, overlayMask)` for the layout variants in the catalogue. Keep IDs stable on saved garments. Restart after semantic changes and reload client resources after artwork changes. Missing masks use the applicable native fallback. [Exact variants and texture paths](docs/stencils.md) · [Signal example](examples/kits/stencil)

## Equipment abilities

```json
{"gracefulPercent":150,"toughAsNailsPercent":125,"soundMuffler":true}
```

Save as server `config/weaversjs-abilities.json` and restart. Graceful (0–400%) scales its native digging bonus. Tough as Nails (0–600%) scales the native deflection chance, up to certainty. Sound Muffler controls suppression for the regular sculk sensor. A separate integer file, `config/weaversjs-vampirism.txt`, scales native healing from 0–200%. The relevant native ability toggle, eligible equipment, enchantment levels, source and event context still decide whether a path runs. [Ability formulas and files](docs/abilities.md)

## Decorative items

Use `Item.of('weaversparadise:blahaj').item.getDefaultInstance()` to initialize a detached native Blahaj. Then call `WeaversDyes.withBottle(shark, 'left_base', bottle)` using a valid native bottle. Supply the result through your own recipe or loot policy. Its placed and dropped state follow the native item/block paths.

For a player plushie, author a native rename recipe or use ordinary KubeJS recipes and loot with the `SkullOwner` profile fields. Inventory labels and rendered profile identity are separate. Native survival-custody and asynchronous lookup issues remain open. [Decorative recipes and custody](docs/decorative-items.md) · [Detached example](examples/server_scripts/decorative_items.js)

## Lootboxes

**Experimental.** Add the exact native armor box to `data/weaversjs/tags/items/custom_armor_lootbox.json` and supply `data/weaversjs/armor_lootbox/contents.json`. Install the paired sample only in a disposable copy. One to four bounded pools can specify one or two constant rolls each, direct items, and supported bounded count, metadata and condition forms. Before rolling, the server reserves an empty eligible cell per possible stack, even when compatible partial stacks exist. An insufficient-capacity or empty roll keeps the box. A recorded uncertainty blocks authored openings for that player until reconciliation. [Table format and outcomes](docs/lootboxes.md) · [Complete sample](examples/kits/lootbox)

## JEI

With JEI **15.56.0.205** installed on the client, put `jei_recipe_terms` on its own line in `config/weaversjs-visual-fixes.txt` and restart. Native Jenny and loom ingredient overlays then show effective input quantities, and the loom displays finite upper score bounds. Leave the option absent for native presentation. Input-sensitive repair, quality and dye recipes assemble from the actual grid.

```js
JEIEvents.information(event => {
    event.addItem('minecraft:paper', ['For the clipped-paper recipe, valid input grades are averaged and rounded down.'])
})
```

Put this companion in `kubejs/client_scripts/` alongside the example recipe's server script. Ordinary information pages can explain cost and grade rules without promising a static item or adding workstation transfer. [Viewer support](docs/jei.md) · [Information examples](examples/client_scripts)

## ProbeJS and Rhino

Generate declarations with ProbeJS in a matching environment. For Java collections prefer `forEach` and `size()`. To index consistently, push values into a JavaScript array first. Use the armor lootbox event's explicit indexed getters when available.

```js
WeaversLootboxEvents.opened(event => {
    for (let i = 0; i < event.getRewardCount(); i++) {
        console.info(String(event.getReward(i).id))
    }
})
```

Rhino's reflective `.get(0)` raised access errors for several native list implementations. Use the patterns above for script portability. [Declaration and collection reference](docs/probejs.md)

## Multiplayer

Install matching builds and semantic dye and stencil definitions. Server reload synchronizes recipes and applicable datapack data. The server owns settled costs, incident state, authoritative loot and resolved ability/durability policies. Artwork bytes, UI translations and JEI or other visual corrections are local. Previous qualification covered one authenticated loopback player, a definition mismatch, corrected rejoin and bounded cold custody. The exact release smoke uses Forge status to compare matched builds. [Network contract](docs/multiplayer.md)

## Troubleshooting and recovery

- **Schema skipped or recipe missing.** Find the exact ID and serializer in the KubeJS log. Check for multiple schema or recipe owners, an empty input tag, malformed data or an unearned tier.
- **Startup rule rejected.** Check filenames, UTF-8 syntax, valid values and exact versus tag rules. Restart once the intended registry and tags are in place.
- **Forge rejects the connection.** Confirm the same JAR and restart with equivalent shared stencil associations and dye definitions.
- **Settlement hold.** Use `/weaversjs-settlement list`, stop further affected claims, preserve a consistent stopped backup and reconcile actual custody. Only then use `/weaversjs-settlement resolve <incident-uuid>`. Acknowledgement does not alter stacks.
- **Rollback or upgrade.** Test the complete world, player data, region state, fault store, scripts, tags, config and matching binaries together in a separate copy. Before downgrading, finish active rounds and assess saved custom item IDs.

[Diagnostics and rollback](docs/troubleshooting.md) · [Incident procedure](docs/settlement-recovery.md)

## Known limitations

Native recipe authoring, scoped crafting, visual definitions and the documented compatible versions have bounded qualification. Optional authored settlement remains experimental. Split saves, interrupted payment, sustained multi-user workload and real network latency still constrain deployment. Water Strider prediction, skin-service rendering and certain broader visual layouts remain open. [Support scope](docs/known-limitations.md)

## Attribution and licensing

WeaversJS is maintained under the GitHub pseudonym **Grand-Necrologist-Zein**. Weavers Paradise is by **Vortianski**. References to that mod, KubeJS, Forge and Minecraft identify compatibility. This independent add-on has no implied upstream endorsement. Covered source is under the **Mozilla Public License 2.0**. Obtain the corresponding release source archive alongside the JAR. Pack inclusion is welcome under the license and the distribution terms of each dependency. [Credits](CREDITS.md) · [License](LICENSE) · [Source and build](BUILDING.md)
