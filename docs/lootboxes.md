# Authoring the native armor lootbox

Weavers Paradise 1.6.4.1 registers `weaversparadise:armor_lootbox`, with epic rarity and a stack limit of four. The packaged Forge global loot modifier has a 5% roll and its implementation requires the queried table path to start with `chests/`. It appends one box. Ordinary resources, LootJS and KubeJS already govern chest acquisition. The native item's server-side use method has its own catalogue, picks one index using the level random source, gives a fresh single cosmetic through Forge, and shrinks the actual held stack by one in survival. Creative keeps the stack. The unmodified client use returns PASS.

The unmodified native box displays its own weighted catalogue and has no authored delivery reservation.

## Author a pack opt-in

Put the two example files in the following paths under a data pack, or under `kubejs/data` using the corresponding namespace paths. Opting in applies to the existing native box, including one already held. It does not edit any stored stack. Removing tag membership restores stock opening and tooltip behavior.

| Data pack destination | Example |
| --- | --- |
| `data/weaversjs/tags/items/custom_armor_lootbox.json` | [Item tag](../examples/kits/lootbox/data/weaversjs/tags/items/custom_armor_lootbox.json) |
| `data/weaversjs/armor_lootbox/contents.json` | [Internal loot table](../examples/kits/lootbox/data/weaversjs/armor_lootbox/contents.json) |

Only the exact native item receives this integration. The one fixed internal resource ID prevents stacks or clients from selecting arbitrary server loot tables. A missing or invalid resource rejects an opted-in opening. The usual data-pack priority applies. Review KubeJS pack order when combining a world pack with a KubeJS data resource. Standard tag synchronization selects the generic “Pack-defined contents” tooltip. Conditional rewards carry no percentage claims. Server rule selection and resource lifetime follow the effective server resource manager. The first authored use in a generation validates and freezes that generation's table. Login and data reload synchronize the tag through vanilla.

## Supported loot table syntax

The pinned Forge custom-table loader supplies the pool parser context and freezes the table. Vanilla evaluates weighted choices, conditions and item functions. Raw generation deliberately excludes Forge global loot modifiers and external table replacement listeners from internal reward selection. Chest acquisition still uses its ordinary modifier path. A separate weighted catalogue would duplicate these existing calculations.

| Field | Supported values |
| --- | --- |
| Root | `type: "minecraft:empty"` and 1–4 pools, at most 32 KiB total |
| Pool | Constant integer rolls 1–2, 1–16 direct `minecraft:item` entries |
| Entry | Registered non-air item, optional integer weight 1–10,000, default 1 |
| Conditions | Up to two `minecraft:random_chance` on each pool or entry, numeric chance 0–1 |
| Functions | Up to four per entry. Constant `minecraft:set_count` 1–64, `minecraft:set_nbt` with valid SNBT up to 2,048 characters, or `minecraft:set_enchantments` with 1–8 registered effects at integer levels within native maxima |
| Finished roll | 1–8 legal stacks, at most 128 total items. Each stack fits its actual stack limit after metadata functions. An empty or excessive roll leaves the box intact. |

Nested tables, recursive or dynamic entries, table references, arbitrary number providers and source-dependent contexts reject the definition before generation. Each field is checked against its allowed scope. Pack authors control reward NBT. Item-specific ownership and third-party consumers of arbitrary reward metadata remain the author's responsibility. The example selects marked paper or enchanted boots, then three nuggets.

## What constitutes one opening

The client records an ordinary item use in a particular hand. The server's native item entry resolves the real actor and held object. Its challenge binds a random nonce, hand, slot, exact stack image, creative state, level, definition generation and 40-tick expiry. The client confirms once if the observed hand, slot, count and metadata fingerprint still match its own gesture. The server consumes the nonce before generating rewards. A processed confirmation cannot be retried. A physically identical replacement after the offer also invalidates it on the server.

The fixed `weaversjs:armor_box` channel uses protocol `1` on matched peers. The server challenge carries UUID, hand, selected slot and SHA-256 of the serialized stack. The client reply carries the UUID. Application handlers run on the logical game thread. The client sends no reward definition. Remote authentication and network conditions remain release qualifications.

Before rolling, require one empty eligible ordinary cell per possible direct reward stack, using the sum of constant pool rolls. Exclude the held main-hand cell. After admission, roll normally, merge exact compatible partial stacks and allocate outstanding units to empty cells. The conservative check can reject an otherwise mergeable result. Creative follows the same capacity rule and pays zero boxes. Authored empty rolls retain the box. [Capacity proof and tradeoffs](settlement-recovery.md)

Before payment the server rechecks the actor, hand, mode, level, expiry, table generation and complete holding. It verifies a persistent intent, writes the planned delivery, marks dirty, broadcasts and checks physical identity, residual box, offhand, cursor and all ordinary cells. Only verified delivery and incident retirement permit an opened event. An uncertain opening holds the actor across restarts until the operator resolves it. [Recovery procedure](settlement-recovery.md)

## Observe a verified delivery

```js
WeaversLootboxEvents.opened(event => {
    const delivered = [];
    for (let i = 0; i < event.getRewardCount(); i++) {
        const stack = event.getReward(i);
        delivered.push({item: String(stack.id), count: stack.count});
    }
    console.info(JSON.stringify({
        hand: String(event.getOpeningHand()),
        paid: event.getConsumedBoxes(),
        rewards: delivered
    }));
});
```

The original box includes its pre-debit count and metadata. Every stack getter returns a fresh copy. Index access avoids a dependency on Rhino's wrapper for a particular Java list implementation. The integrated fixture mutated both kinds of returned stacks and generated a listener exception after payment. Stored rewards and subsequent verified claims remained intact. The event applies only to the authored path. The [matched ProbeJS signatures](../examples/probejs/probejs-weavers-lootbox.d.ts) describe the observed scripting surface.

[Complete example kit](../examples/kits/lootbox)
