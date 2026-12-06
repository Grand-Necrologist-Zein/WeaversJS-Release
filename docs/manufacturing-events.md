# Native manufacturing completion

Authored table and barrel events require physical readback after settlement notifications and retirement of the world-local incident. A late save or listener failure can still lose an observation. [Operator procedure and M6a limits](settlement-recovery.md)

Use `forEach` to read Java collection getters in Rhino. For parallel lists or indexed access, push the elements into script-owned arrays first. [Matched Rhino access matrix](probejs.md)

## Opt-in Dyeing Barrel

Register `WeaversEvents.dyeingCompleted` in a KubeJS server script. The event is queued after an enabled barrel verifies both payment and delivery and is dispatched at server tick end. Listener errors occur after commitment. Previews, blocked requests, stale offers, empty repeats and cold restores emit nothing.

| Getter | Meaning |
| --- | --- |
| `getActorUuid()`, `getDimension()`, `getPosition()` | Actor and exact server workstation. |
| `getOriginalGarment()`, `getProduct()` | Independently copied input and delivered garment, including their full metadata. |
| `getAffectedRegions()`, `getRegionChargeCosts()`, `getChargesConsumed()` | Ordered region names and actual per-region costs, followed by their sum. The order matches both bottle lists. Pattern-only and unchanged collections have empty lists and total zero. |
| `getOperation()` | `dye` when at least one bottle paid, `stencil_only` when only pattern identity changed, or `unchanged` when the delivered garment matches its input. |
| `getBottlesBefore()`, `getBottlesAfter()` | Matching ordered lists for the charged regions. Each pair shows the actual charge reduction or replacement with glass. |
| `getConsumedItems()` | The original garment and any exhausted filled bottles. A partially depleted bottle stays in the station and does not count as a consumed item. |
| `getReturnedItems()` | One participating reusable tool per admitted pattern and the glass from each exhausted bottle. These stay in their source cells. Unused supplies remain separately in place. |
| `getDestination()` | `cursor` for pickup or `inventory` for quick move. |

Every stack accessor returns a fresh copy. A stack appearing in both a charge transition and the item ledger describes a single physical vessel. Count those views independently when writing audit code. Receipts have server-lifetime observational semantics. [Server script example](../examples/kits/dye-table/server_scripts/observe_barrel.js) · [Settlement contract](dye-settlement.md)

## Opt-in Dye-Making Table

`WeaversEvents.dyemakingCompleted` runs in server scripts after a successful authoritative table settlement. Production of a fresh bottle reports `fresh`. Coloring an existing bottle reports `secondary`. A successful pickup reports `cursor` and a successful quick move reports `inventory`.

| Getter | Receipt field |
| --- | --- |
| `getActorUuid()` | UUID of the server player whose active menu paid and received the bottle |
| `getDimension()`, `getPosition()` | Dimension ID and immutable table position |
| `getOperation()`, `getDestination()` | Operation and delivery classifications above |
| `getProduct()` | One detached bottle with the exact delivered metadata. In a batch it is the first delivered stack. |
| `getQuantity()` | Total delivered bottle count in this one transaction. |
| `getDeliveredProducts()` | Fresh list of detached legal stacks. Each bottle appears once. |
| `getConsumedItems()` | Detached actual material debits in ascending station-slot order, skipping empty slots |
| `getReturnedItems()` | Detached return material stacks, including authored metadata. The native default is one glass bottle in station cell 11. |

Listener failures occur after payment. A rejected claim, native-mode claim, barrel claim or loaded preview produces no table event. Script reload replaces listeners. Pending observations are in memory and disappear at server shutdown. The event supplies no persistent transaction ID or crash-safe rewards. [Example server script](../examples/kits/dye-table/server_scripts/dyemaking_completion.js) · [Server option](dye-settlement.md)

A fresh batch emits one event after all bottles and returns verify. Use the quantity and list getters when a script needs the entire product. [Batch receipt example](../examples/kits/dye-table/server_scripts/observe_dye_batch.js)

## Spinning Jenny and Clothcrafting Station

These two observational events describe committed native production batches. A loom claim, a hopper extraction, or a timer reaching zero does not create another completion.

```js
WeaversEvents.spinningCompleted(event => {
    console.info(`Jenny ${event.getPosition()} committed ${event.getProduct().id}`);
});

WeaversEvents.clothcraftingCompleted(event => {
    console.info(`Loom ${event.getRecipeId()} committed ${event.getQuantity()} at score ${event.getScore()}`);
});
```

## Snapshot

| Accessor | Value |
|---|---|
| `getWorkstation()` | `spinning_jenny` or `clothcrafting_station` |
| `getDimension()`, `getPosition()` | Dimension ID and immutable block position |
| `getRecipeId()` | The actual recipe selected by the pinned native tick at commitment |
| `getProduct()`, `getQuantity()` | Detached product ItemStack with NBT and its count before later extraction |
| `getReturnedItems()` | Read-only list of newly copied stacks, separate from the product. Empty for a Jenny or a zero-return loom recipe |
| `getScore()` | Integer consumed by the loom resolver. Null for a Jenny |
| `getScoreTrust()` | `native_unverified` for native loom observations, `integrity_verified` for a negotiated paid round and `not_applicable` for a Jenny |
| `getActorUuid()`, `getTransactionId()` | Bound initiating UUID and paid-round UUID for a verified commit. Null for native observations |
| `getTransactionProvenance()` | `weaving_integrity:v2_paid_round` for verified commits, otherwise `unavailable` |
| `getCompletionKind()` | `native_commit` or `verified_commit` |
| `getRecoveryKind()` | Native observations return null. Integrity reports `live_start` or `preexisting_active` |

ItemStack accessors return fresh copies on every call. A listener can read or edit its copy without changing the original queue or a later listener's observation. The release does not expose a live level, player, station inventory, or packet handler. [ProbeJS type guidance](../examples/probejs/probejs-weavers-events.d.ts) · [Example server script](../examples/server_scripts/manufacturing_completion.js)

## Commit boundaries

The Jenny's scheduled tick selects one matching input and catalyst position. It advances progress while the current match has enough fiber. In the success branch it debits the configured fiber count, writes one result to the selected catalyst slot, resets progress, and marks the block entity dirty. The observation checks the actual slot after that branch's dirty mark. Failed matches, a missing catalyst, lost input, machine removal, and idle progression take other paths. Jenny inventory and working progress are serialized by the native block entity. Its slot replacement is autonomous, so its event supplies no actor, score, or separate returned item.

The loom opens its own menu. Its start handler selects the recipe, copies the input descriptor, debits the spools and starts the countdown. The native screen and server exchange score updates. A score read on the server is still an unverified native resolver input. In the scheduled tick, expiry looks up the live recipe against the saved descriptor, resolves its first supported tier, merges the separate spool return and product, writes the queue, clears the score, and sets the station inactive. The observation checks the queue increase for each stack identity at that point, before the same tick can move output into a hopper. When the two roles share an identity it checks their combined increase and returns each role's configured contribution. Native queue capacity is determined by ordinary stack merging with additional list entries. Occupied hopper slots and a full player inventory can delay delivery without changing successful commitment.

An unsupported native score can still return spools while producing no fabric. That emits no completion. An absent recipe can leave native state active without a product. A cancelled or removed station has no successful branch. Removal can drop the physical and pending inventory through native code. A hopper and the claim handler deliver existing queued items. Chunk unloading follows native scheduled-tick and persistence behavior. The hooks leave these mechanisms in place.

## Delivery and recovery

The hooks are pinned to Weavers Paradise 1.6.4.1 and Forge 47.4.28. The Mixin checks its exact instruction and local layout at load. Once it proves the write, it queues an in-memory snapshot. Forge dispatches the batch at the end of the logical server tick, after the station is finished mutating its own state. The handlers have no result contract for cancellation or output editing.

An exception in a listener occurs after production. WeaversJS does not retry the batch or change its contents because of an exception. KubeJS controls logging and whether other handlers of the same notification run. Subsequent native jobs remain independent. A script reload replaces the event listeners. Only listeners available during the observation and dispatch can receive it. There is no history replay or catch-up for a newly registered listener.

Completed queues that are merely loaded from disk do not re-emit. A resumed active job can emit when it reaches and proves a new native commitment. Normal shutdown discards leftover in-memory notifications when the server stops. Event observation is not a durable transaction receipt. A crash between commitment, dispatch and save can lose a notification or replay a not-yet-saved job. External rewards or crash-safe deduplication require separate persisted receipt and reconciliation design.
