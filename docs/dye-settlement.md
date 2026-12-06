# Native dye payment and delivery

The authoritative table supports table vessel substitutions, capacity-checked container returns and up to four fresh bottles per claim. Shift-click reserves one slot per bottle and verifies all destinations as a single transaction. [Vessel and batch contract](dye-vessels.md)

The authoritative stations accept optional restart-only prices and garment restrictions for authoritative claims. Both workstation services verify backing storage identity, every station residual and the delivery destination after commitment. Detected uncertainty suppresses the success receipt and quarantines the station family, dimension and position until explicit operator reconciliation. [Prices, eligibility and fault handling](dye-costs.md)

## Authoritative Dyeing Barrel

Set `config/weaversjs-dye-barrel.txt` to `authoritative` and restart. Omitting the file or selecting `native` runs the stock barrel. The table setting is independent. An enabled station uses the native screen and input admission, a per-view result in menu slot 1, and a server-owned inventory of eight physical cells. Its stock result cache is cleared on load. The scheduled heartbeat is retained so a restart in native mode can resume native maintenance. The enabled heartbeat leaves unused supplies on the station for retrieval.

The legacy barrel payment notice names a position and sides. It carries neither a bound menu generation nor a verified delivery. The restart option therefore covers every native barrel in the server lifetime. It retires only barrel notices, including notices received after switching menus. The shared claim channel requires matched version 2 peers. The sender's active menu determines the applicable service.

| Physical cell | Payment and custody |
| --- | --- |
| 0 | One native garment supplies the full-stack copy and vacates the cell on success. |
| 1 | Empty in authoritative storage. Each viewer receives a synchronized display with an ephemeral offer token. |
| 2, 3 | A reusable stencil admitted by native registration selects the applicable side's pattern. The pattern stays in its original cell. A single-sided garment uses cell 2 only. |
| 4, 6 | The base dye applies to the corresponding supported side. Cell 6 is unused for a single-sided garment. |
| 5, 7 | The overlay dye applies only while that side has a physically admitted stencil. A previously stored pattern alone does not charge an overlay bottle. |
| Each applicable bottle | One positive integer charge pays for its region. Non-final bottles keep their metadata and remaining charges. A final bottle becomes exactly one plain glass bottle in the same cell. An overstacked applicable bottle cannot reserve that return and the offer is rejected. |

Left and right base and stencil regions are calculated separately. Each selected region takes the supplying bottle's effect identity, two RGB triplets and light. Other fields retain their literal representation, including an absent field, garment quality, raw damage, name, existing effects and unrelated tags. A pattern supplied without dye can change the stencil at zero charge. A garment collected with no applicable supplies can pass through at zero charge. Event consumers can inspect the original, product and charge count to distinguish those cases. Pickup requires an empty cursor. Quick move reserves one empty player inventory cell. Creative and survival follow the same settlement rules.

All mutation and verification take place on the logical server. A quote snapshots the complete station. Input changes retire it even when the resulting appearance is identical. Menu closure, station replacement, definition reload or a competing paid request invalidates its use. Drag, throw, clone, number-key, offhand and double-click collection of the result are rejected. A failed claim resynchronizes the active menu.

Immediately before payment the service rechecks the actor, menu, exact live barrel, offer, eight-cell backing list, vanilla 36-cell player storage and reserved destination. All residuals, delivery stacks and receipt data are allocated before writes. Only fixed cells and the carried field are written, under a station guard. A verified persistent intent precedes the first physical write. After dirty notifications, offer refresh and full synchronization the service compares the complete station, bag and cursor against the plan. Uncertain payment holds the station across shutdown. Player and region data can reach disk separately. [Manual reconciliation and persistence boundary](settlement-recovery.md)

### Future Weaving Integrity interoperability

Weaving Integrity remains the general-purpose companion for independently confirmed native defects. A future barrel correction would need a common negotiation step before either mod replaces result handling, scheduled maintenance or legacy debit. Agree on one owner per workstation family per server lifetime. If both request ownership, fail startup with the two contenders named. Only the selected owner may mutate inputs and deliver results. A passive WeaversJS binding could consume a versioned, post-verification receipt from a companion owner after checking its advertised semantics. No companion barrel contract is currently implemented.  · [Completion getters](manufacturing-events.md)

## Authoritative table contract

Select `authoritative` in `config/weaversjs-dye-table.txt` and restart the server. A missing file or `native` keeps the stock table. The choice covers every native Dye-Making Table on that server. The legacy payment notice lacks an originating menu identity, which prevents safe per-view toggling. The barrel retains its native menu. Matched builds are required for the added menu type and version 1 claim channel.

The scheduled native calculation selects pigments, RGB, effect, light and charge data. Its enabled result becomes a detached quote after the physical inputs agree across sampling. Storage slot zero stays empty. Loading a previous native save discards its derived slot-zero cache and retains its twelve physical slots. Menu synchronization renders an independent display for each viewer. A temporary UUID identifies that viewer's offer. The paid item and event use the original product metadata.

| Claim surface | Enabled behavior |
| --- | --- |
| Ordinary pickup | Deliver one bottle to a compatible cursor. The native bottle is unstackable. A conflicting or full cursor rejects the claim. |
| Quick move | Resolve one complete destination in the native reverse inventory order. One free inventory slot suffices because slot 11 receives the return vessel. |
| Numeric or offhand swap, throw, clone, drag and double-click collection | The result cell rejects these operations. Other input and inventory slots keep ordinary behavior. Creative players pay on supported actions. |
| Hopper, item handler and plain container | Storage contains only inputs and the vessel return. Sided transfers exclude slot zero. The menu display rejects removal and insertion. Other physical slots remain available to automation. |
| Legacy payment notice | The enabled server retires the native table notice before payment work is queued. This also covers closure, a station switch and replacement. |

A claim binds the sender's active menu, live station object and dimension, per-view offer, rule generation, exact physical inputs and intended destination. A change in payment can invalidate a quote even if the color remains identical. Reload invalidates outstanding offers. The revision represents an observed snapshot. An edit and reversal between observations can leave all current terms identical.

The plan charges one unit per occupied admitted input, including the source vessel and optional core. Slot 11 must hold exactly one valid source and receives one glass bottle. Fresh bottles retain native defaults or marked-core properties. Secondary mixing keeps other source metadata. A rejection resynchronizes the menu so the player can review the current offer.

The service prepares all residuals, deliveries and receipt stacks on copies. Immediately before commitment it rechecks the inputs, bound menu and destination. The mutation sequence writes to existing positions in the pinned fixed-size lists and to the vanilla carried field. The exact table class and backing list sizes are checked. These writes invoke no inventory handler or world entity creation. The station guard covers the writes and dirty notifications. After the service returns a receipt, scripts observe it at server tick end. Compatibility with other transformations requires them to preserve these storage semantics. [Event authoring](manufacturing-events.md)

This audit applies to Weavers Paradise 1.6.4.1 on Forge 47.4.28. It distinguishes the item a station displays, the item a player receives, and the materials the station charges.

[Operator procedure and experimental risks](settlement-recovery.md)
