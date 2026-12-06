# Native recipe coverage

Use these recipes in `kubejs/server_scripts`. For a same-ID override, verify the existing owner and ingredients before replacing the recipe. Avoid installing overlapping variants that match the same grid or workstation input.

## Stonecutting

```js
event.recipes.weaversparadise.stonecutter_crafting(
    '2x minecraft:book', 'minecraft:amethyst_shard',
    '{CustomModelData:39}', 'example_bookbinding'
).id('example:stonecutting/books')
```

The builder accepts a deterministic result stack, one ingredient, optional compound SNBT, and an optional group. The ingredient can be an item, a tag or a Forge ingredient encoded as a single object. The native 1.6.4.1 parser expects an ingredient object. A top-level array of alternatives will be rejected. The builder uses KubeJS's standard stonecutting output adapter and checks the count against the item's capacity. It serializes the output ID and count separately, as the upstream serializer requires. Pass metadata through the SNBT argument because the upstream recipe reads `nbt` beside `result`.

Use `event.replaceInput` and `event.replaceOutput` with the exact ID of an existing recipe and explicit item filters. Changing the result item leaves the recipe's separate SNBT intact. When moving across item families, check that those tags still make sense. Vanilla Client RecipeManager and JEI see the configured item and count. Weavers Paradise 1.6.4.1 attaches the custom SNBT during server assembly, so previews can omit tags that the player receives.

## Dye-core upgrading

```js
/** @type {WeaversDyeCoreUpgradeJson} */
const dyeUpgrade = {
    type: 'weaversparadise:dye_core_upgrade',
    ingredients: [
        {item: 'weaversparadise:dye_core'},
        {item: 'minecraft:glowstone_dust'},
        {item: 'minecraft:flint'}
    ],
    result: {item: 'weaversparadise:dye_core', count: 1},
    group: 'example_upgrade'
}
event.custom(dyeUpgrade).id('example:dye_core/three_input_upgrade')
```

The native matcher uses the JSON ingredient array. The stock recipe's second slot references `#weaversparadise:dye_core_upgrade_ingredients`. Changing this item tag changes matching. It does not expand the assembler's list of recognized upgrades. The native assembler copies the configured result stack and takes `dyeType` and `lightValue` from the input core. It may overwrite those two fields. It does not copy arbitrary input-core metadata. A redstone dust slot increases light for an eligible redstone or lamp core, clamped to 0 through 15. Glowstone dust converts a redstone core to lamp. An already-lamp core plus glowstone matches the stock recipe and keeps its light value. Extra ingredients in a custom recipe are consumed by the crafting menu, even if the native algorithm gives them no effect.

The native serializer reads the group, ingredients and result. The category is fixed internally. KubeJS's ordinary `event.custom`, ID filters and ingredient filters cover these operations. Editing the stock recipe or tag is a pack decision.

## Plushie renaming

```js
/** @type {WeaversPlushieRenamingJson} */
const plushieRename = {
    type: 'weaversparadise:plushie_renaming',
    ingredients: [
        {item: 'weaversparadise:player_plushie'},
        {item: 'weaversparadise:player_plushie_rename_token'},
        {item: 'minecraft:string'}
    ],
    result: {item: 'weaversparadise:player_plushie', count: 1},
    category: 'misc',
    group: 'example_rename'
}
event.custom(plushieRename).id('example:plushie/three_input_rename')
```

The native serializer reads normal Forge shapeless fields. Matching uses the configured ingredients. On a matching grid with a rename token, the assembler makes one new player plushie from the token's custom name. The unnamed-token default is `Steve`. It does not copy the input plushie's unrelated NBT or use the configured template count for this branch. A custom recipe with no token uses the configured result stack as a fallback. The native loader ignores extra RGB keys in the bundled definition. KubeJS input/output filters operate on the declared ingredients and template, so a filter on the preview does not promise a dynamic assembled item.

Both dynamic recipes report the vanilla shapeless serializer when queried. The tested integrated client still receives the upstream recipe classes through the pinned KubeJS environment. A recipe preview has the configured template, and assembly uses the grid. The server remains authoritative for the result that enters inventory and any material consumption.

Copy [the optional ProbeJS declarations](../examples/probejs/probejs-weavers-native.d.ts) into your script tooling if you want type hints for the native JSON passed to `event.custom`. The generated dump discovers the registered names and the stonecutting builder. The ordinary recipe builder and filters do not model dynamic outcomes from names, ingredient identities or tags.

## Spinning, clothcrafting and quality

See the [spinner builder and parameters](../README.md#spinning-jenny), [clothcrafting schema](clothcrafting.md) and [native quality recipes](quality.md#native-recipes). [Additional working recipes](../examples/server_scripts/native_recipes.js)
