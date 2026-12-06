# Declarative dye effects

Place the [example configuration](../examples/kits/dye-effects/static/weaversjs-dye-effects.json) in `config/weaversjs-dye-effects.json` on both client and server. Restart each game process after changing definitions. An absent file supplies zero custom effects. Ordinary KubeJS can supply a native core recipe, and ordinary language assets can supply the tooltip text. [Paid example](../examples/kits/dye-effects/server_scripts/dye_effects.js) · [Example language assets](../examples/kits/dye-effects/resourcepacks/dye-effect-text/assets/weavers_example/lang/en_us.json)

```json
[
  {
    "id": "weavers_example:secondary/lantern_station_swatch",
    "translation": "weavers_example.dye.lantern",
    "icon": "minecraft:gold_nugget",
    "swatch_color": "secondary",
    "garment_color": "secondary",
    "render": "entity_translucent",
    "packed_light": "stored"
  }
]
```

| Field | Contract |
| --- | --- |
| `id` | Canonical namespaced Minecraft resource location, up to 64 ASCII characters. Keep this ID stable across saves. The `minecraft`, `weaversparadise` and `weaversjs` namespaces and native names are reserved. |
| `translation` | The translation key for the tooltip row. Use lowercase ASCII letters, digits, underscores, periods and hyphens. Length is 3–96 characters, with a letter, digit or underscore first. Supply the localized string through a resource pack or KubeJS assets. An absent translation displays its key. |
| `icon` | An existing canonical item ID. Air, the native bottle and the native core are excluded. A bottle or core icon could re-enter native icon rendering in Shift mode. |
| `swatch_color` | `primary`, `secondary` or `ping_pong`. Selects the color of the native bottle tint layer and the effect's tooltip text. |
| `garment_color` | `primary`, `secondary` or `ping_pong`. Selects one stored triplet within the region that carries the effect. It never reads a neighboring garment region. |
| `render` | `entity_translucent`. Reuses the native standard primitive with the original garment texture and masks. |
| `packed_light` | `ambient` retains incoming render light. `stored` uses the region's stored integer 0–15 for both block and sky lightmap coordinates. An out-of-range numeric value reaching the renderer uses the incoming light. This affects rendering only. Native getters can normalize malformed or missing NBT before they call the renderer. |

The strict JSON array accepts at most 64 definitions and 32 KiB. Each row contains the seven string fields exactly once. A row using `ping_pong` also requires one integer `period_ticks`. An invalid file prevents startup before a partially loaded custom catalogue can be used. The compiled add-on contains no custom policy or asset.

## Pay for a transition and use a native bottle

```js
ServerEvents.recipes(event => {
    event.recipes.weaversjs.dye_core_transition('minecraft:clay_ball', 'default',
        'weavers_example:secondary/lantern_station_swatch', 1, 1).id('example:lantern_core');
});
```

The starting core must carry the declared source and valid integer light. A transition can use a registered custom ID as its source or destination. A fresh bottle starts with the native secondary color. Supply a second paid mixing step if the effect displays a different secondary color. The native table copies the core's identity into the bottle, and the native barrel transfers it with both RGB triplets and the light into the paid region. The current bottle and core count and light rules still apply.

`WeaversDyes.withBottle` accepts a native bottle with a registered custom ID and copies one region. `inspect` reports the exact stored string even if its registration is unavailable. `resetRegion` restores that region's native template. These detached operations retain the accepted signatures and leave payment with the caller.

## Compatibility and unavailable definitions

The common startup log records the count and schema-v1 SHA-256 of the definition set. The UTF-8 canonical form starts with `weaversjs-dye-effects-v1` and a line feed. Each subsequent line is one tab-delimited record sorted by ID, with ID, translation key, icon ID, uppercase swatch selector, uppercase garment selector, render primitive and packed-light choice in that order. Lines end with a line feed. JSON ordering and whitespace have no effect on this pin. Forge compares the canonical digest on both peers. Texture pixels, translated text and client pack order remain local. [Multiplayer contract](multiplayer.md)

The transition packet retains its field layout and reads up to 64 characters per name. Receiving a custom-ID recipe requires a matching build and the matching definition. Remove dependent recipes before reopening a copied world without the definitions. Stored custom cores, bottles and garments keep their identifiers and colors. The client presents an unavailable identity through the native default icon, primary tint, translucent texture and ambient garment lighting. Runtime registry ownership remains with an exact native descriptor if another integration already registered the same name. Pack authors should choose isolated namespaces to avoid that collision.

ProbeJS continues to expose the same `dye_core_transition` and detached `WeaversDyes` signatures. Configured IDs remain ordinary strings in those declarations. The matrix qualifies integrated recipe synchronization and dedicated startup. [Dye API](dyes.md)

## Reusable animated colors

Set `swatch_color`, `garment_color` or both to `ping_pong`. The accompanying `period_ticks` must be even and between 20 and 24,000 inclusive. It is rejected on entirely static rows. [Animated and static definitions](../examples/kits/dye-effects/config/weaversjs-dye-effects.json) · [Paid core recipe](../examples/kits/dye-effects/server_scripts/animated_dye.js)

The client's synced level day time supplies the clock. Reduce it modulo the period. Tick zero selects primary, half the period selects secondary, and the second half returns to primary. Each RGB channel interpolates independently with nearest-integer rounding, with half values rounded up. The clock advances in whole ticks and follows changes to world time, including commands and paused daylight. The renderer reads both stored colors without writing to the item. A tooltip over a fresh bottle may interpolate toward its native white secondary color. Mix the bottle's second color through the native table to choose a different endpoint.

Native opaque ARGB and plain RGB endpoints are accepted. The result retains the primary value's alpha byte. A missing client world or unsupported alpha uses primary. The effect needs no wearer, target position, camera or entity. A missing wearer uses the same loaded-level clock. Stored light still uses the valid native 0–15 value. Ambient and invalid stored-light behavior follow the static contract.

Static-only sets retain their exact v1 fingerprint. A set containing an animated row uses header `weaversjs-dye-effects-v2` and adds a final tab-separated period column on every row. Static rows carry `0`. The version and digest must match across installations. No network payload field was added.
