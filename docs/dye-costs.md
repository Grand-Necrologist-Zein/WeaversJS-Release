# Authoritative dye pricing

Fresh batches charge configured pigment prices per bottle. See the vessel authoring guide for its separately validated source, container return and batch rules. [Vessels and batches](dye-vessels.md)

Place a UTF-8 `weaversjs-dye-costs.json` in the server's config folder and restart. Enable the table or barrel individually with the corresponding authoritative option. A missing file, omitted section or unmatched application retains the native price of one. The native modes use their ordinary payment paths. [Settlement contract](dye-settlement.md)

The file accepts three optional arrays. Selectors use canonical namespaced IDs and tag values omit the leading `#`. The file is limited to 64 KiB and each array to 128 entries. Unknown keys, duplicated fields and selectors, bad types, empty supported matches and unresolved overlaps fail startup. Semantic validation applies to the enabled workstation's sections. Disabled workstation sections still follow the file's JSON shape. Costs require positive JSON integer literals.

| Section | Fields and limits |
| --- | --- |
| `pigments` | Exactly one `item` or `tag` and a `count` from 1 to 64. Matches resolve against items admitted by the native pigment tags at startup. |
| `charges` | Required `region` and `cost` from 1 to 10. Optional `dye` matches an exact registered native or authored effect. Optional `item` or `tag` restricts the rule to supported native garments. Omitting both matches all native garments with that region. |
| `garments` | Exactly one `item` or `tag` and a boolean `allow`. An unmatched native item keeps native admission. This restriction gates authoritative offers and payment. Players can recover a denied garment through the ordinary input slot. |

An exact item beats a tag. For charges, a tag beats the all-garments rule. Within that garment rank, a named dye beats an omitted dye. Rules of equal winning rank cannot overlap, even if their prices agree. Regions are `base` and `stencil` for single-sided garments and `left_base`, `left_stencil`, `right_base` and `right_stencil` for double-sided garments. An exact item with the wrong layout rejects the generation. Tag expansion ignores members that lack the required native layout.

The startup generation snapshots concrete item matches. A datapack reload can change native slot admission and retires open offers. It takes a full restart to resolve new price tags. Prepare the effect definitions and any example tags before restarting. [Example JSON](../examples/kits/dye-table/config/weaversjs-dye-costs.json) · [Example item tags](../examples/kits/dye-table/server_scripts/dye_cost_tags.js) · [Authored Tidal effect](../examples/kits/dye-effects/config/weaversjs-dye-effects.json)

## What the price counts

Every occupied, admitted physical table pigment slot pays its selected material count. Admission and color contribution are distinct. A tagged material with no native sample still pays. Averaging uses the existing native sampler and optional palette, with one sample per contributing slot. Changing a unit price cannot change its weight. The bottle, glass and optional core use their established payment. A stack smaller than the required cost cannot produce a payable offer.

An applicable barrel region pays once from its corresponding bottle. An insufficient applicable bottle rejects the entire claim. Final-charge glass replaces its bottle in place. An unused overlay bottle, unsupported side, pattern and unrelated garment fields keep their established custody. A zero-charge stencil-only or unchanged collection is still eligible by default. [Receipt fields](manufacturing-events.md)

## Persistent fault indication for release review

Version 0.26.0-alpha persists a prepared incident before any physical write. A detected mismatch holds the station by family, dimension and position across server restarts. The operator can list incidents and acknowledge one after manual reconciliation. [Storage, save boundaries and recovery commands](settlement-recovery.md)
