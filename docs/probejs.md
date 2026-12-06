# Rhino access to event collections

The matrix uses KubeJS 2001.6.5-build.26, Rhino 2001.2.3-build.10, Java 17 and ProbeJS 6.0.1. The integrated fixture used the real client payment path for the table and barrel and native scheduled completion for a seeded loom round. Spinning and clothcrafting share `ManufacturingCompletedEvent`, so the nonempty loom return exercises the same getter. Counts record nonempty getter samples.

| Event | Getter | Samples | ProbeJS | `forEach` / `size()` | `.get(0)` | `[0]` | Fresh getter after mutation |
| --- | --- | ---: | --- | --- | --- | --- | --- |
| Table | `getDeliveredProducts` | 9 | List of stacks | Pass | Pass | Pass | Isolated |
| Table | `getConsumedItems` | 9 | List of stacks | Pass | Access error | Pass | Isolated |
| Table | `getReturnedItems` | 9 | List of stacks | Pass | Access error | Pass | Isolated |
| Barrel | `getAffectedRegions` | 4 | List of strings | Pass | Access error | Pass | Immutable values |
| Barrel | `getRegionChargeCosts` | 4 | List of integers | Pass | Access error | Pass | Immutable values |
| Barrel | `getBottlesBefore` | 4 | List of stacks | Pass | Access error | Pass | Isolated |
| Barrel | `getBottlesAfter` | 4 | List of stacks | Pass | Access error | Pass | Isolated |
| Barrel | `getConsumedItems` | 4 | List of stacks | Pass | Access error | Pass | Isolated |
| Barrel | `getReturnedItems` | 2 | List of stacks | Pass | Access error | Pass | Isolated |
| Manufacturing | `getReturnedItems` | 2 | List of stacks | Pass | Access error | Pass | Isolated |

Each row compares the generated declaration with actual Rhino calls. `size()` and `forEach` worked on all observed nonempty lists. Java-style `.get(0)` failed on nine getters with `IllegalAccessException` resolving a public member on Java's nonpublic `ImmutableCollections$ListN` implementation. Bracket access worked on the exact matched runtime. The table product list is a public `ArrayList`. Its copy allowed `clear()`. The other lists rejected structural mutation with `UnsupportedOperationException`. When a script mutated NBT on a returned stack, another call to the same getter reproduced the original value for every stack collection. Region strings and integer costs are immutable.

The shipped table, barrel and manufacturing examples use the qualified `forEach` pattern. Use `forEach` for portable iteration. Copy elements into a script-owned array when you need indexing across installed Rhino versions.

```js
WeaversEvents.dyeingCompleted(event => {
    const returned = [];
    event.getReturnedItems().forEach(stack => returned.push(stack));
    if (returned.length > 0) console.info(String(returned[0].id));
});
```

This matrix covers all script-facing public collection getters in this API. The static recipe map reader takes a collection as input. Forge's `QualityRepair` crafting remainder method is an implementation callback on a recipe class. They are outside the event accessor surface. Harmonizing Java collection implementations or advertising bracket indexing across versions remains a release qualification decision because collection mutability and compatibility are observable contracts.
