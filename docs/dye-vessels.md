# Authoritative table vessels and fresh batches

Authored table and barrel events require physical readback after settlement notifications and retirement of the world-local incident. A late save or listener failure can still lose an observation. [Operator procedure and M6a limits](settlement-recovery.md)

Enable the authoritative Dye-Making Table and place `weaversjs-dye-vessels.json` in the server config directory. The file is a JSON array. Restart to resolve the selectors against Forge's registered items and loaded tags. Missing files and unmatched items retain the accepted individual prices, vessel requirements and returns. [Vessel example](../examples/kits/dye-table/config/weaversjs-dye-vessels.json) · [Batch example](../examples/kits/dye-table/config/weaversjs-dye-batch.json) · [Tag script](../examples/kits/dye-table/server_scripts/dye_vessel_tags.js)

| Field | Contract |
| --- | --- |
| `role` | `vessel` selects the glass-vessel cell 10 on either branch. `fresh_source` selects a substitute for the potion in cell 11. The secondary branch consumes the real existing dye bottle and returns native glass in cell 11. |
| `item` or `tag` | Exactly one canonical namespaced selector. Exact registered items override tags in the same role. Duplicate selectors and unresolved tag overlap reject the generation. Matching rules are independent across roles. |
| `count` | A positive integer from 1 to 64 per output. Validation checks the registered item's stack limit. Physical stock, including its actual item stack limit, is checked again when a quote is created. |
| `batch` | Optional positive integer from 1 to 4 on a `fresh_source` rule. The default is one. A batch requires a source that can hold the entire input debit in one cell, so a native unstackable potion cannot pay for multiple outputs. |
| `return_item`, `return_count`, `return_to` | Set together to create one return template per output, or omit all return fields. Use a registered item, positive count within one legal stack and `input` or `inventory`. The first location means the same station cell that supplied the debit. The template may include `return_nbt` as an SNBT compound string of up to 2,048 characters. |

The compiler caps the file at 64 KiB, the list at 128 rules and each role at 64 resolved items. It rejects unsupported identities, empty supported selections, malformed definitions and batches whose source debit or source-cell return exceeds stack capacity. Air and the native bottled dye are excluded from authored inputs and returns. A selected combination can still lack capacity for the chosen vessel or return at runtime. When that happens the offer or claim rejects before any debit.

### Native calculation and metadata

Authoritative block opening synchronizes concrete item admission to the client via version 3 menu data. The native input slots continue to use their actual container handler, geometry and selection. Integrations opening the menu programmatically can use `DyeTableSession.writeTableMenu(position, buffer)` to send the same data. A position-only opener still has native client admission. Use matched peers for the new opening format.

The two vessel reads in the native scheduled sampler can see detached canonical glass or potion sentinels. Physical stack identities, NBT and quantities remain in the claim snapshot and exact debit ledger. Fresh substitute metadata is consumed as authored and has no effect on product metadata. The existing-bottle branch continues to copy the actual bottle and apply native secondary color and optional core behavior.

### Batch accounting

A batch repeats the sample's native one-count result. Pigment prices, glass-vessel costs, fresh source costs and authored return counts are per output. The optional core costs one item per claim. A single marked core supplies the effect, light and initial charges to each output in its claim. This is explicit because the native core is unstackable. Color sampling remains one sample per contributing pigment slot. Returns resolve after debits and product reservations. The barrel keeps its separate region and charge policies.

The screen labels a virtual one-count bottle with the batch quantity and shift-click action. An ordinary pickup rejects a multi-bottle claim. Quick move reserves an empty cell for each bottle and never over-stacks. One legal bottle can still use the cursor. Inventory returns first merge exact item and metadata matches, then occupy available main-inventory cells. Origin returns can replace an exhausted stack or merge with compatible retained units up to the legal cell limit. Origin rules that cannot merge with residual material reject the entire claim. The planner checks all destinations together before consuming any inputs.

A single commit verifies station and player storage identities, exact residuals, the complete inventory and cursor. Any exception or readback mismatch after mutation begins suppresses the receipt and quarantines the location. Partial writes require manual reconciliation. [Fault boundary](dye-costs.md) · [Receipt example](../examples/kits/dye-table/server_scripts/observe_dye_batch.js)
