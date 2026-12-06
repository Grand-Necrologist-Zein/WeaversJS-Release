# Configurable native durability

WeaversJS supports the 28 audited quality-dependent garments in Weavers Paradise 1.6.4.1. The [owner catalogue](supported-garments.md) lists the supported IDs, native classes, formulas and exclusions. The optional file is `config/weaversjs-durability.json` in the server's game directory or the client instance hosting an integrated world. A missing file or empty rules array preserves native behavior. The server reads it once at startup after effective item tags become available. Restart after changing rules or tag membership. The table stays frozen through recipe reload.

```json
{
  "rules": [
    { "tag": "example:custom_durability", "base": 85, "per_grade": 7 },
    { "item": "weaversparadise:wool_cape", "base": 120 }
  ]
}
```

Define `example:custom_durability` as an ordinary item tag, or use the [KubeJS example](../examples/server_scripts/native_durability.js). Use a namespaced ID without a leading `#` in the JSON `tag` field. Exact-item rules override tags regardless of list order. Two tag rules selecting the same supported item are rejected unless an exact rule overrides both for that item. Duplicate selectors, tags selecting no supported item and exact selectors for unsupported items are rejected. Other members of a mixed tag retain their original behavior.

Capacity is `base + per_grade × quality`. An omitted or zero `per_grade` makes capacity fixed. Use a positive integer base and a nonnegative integer scale with a maximum capacity of 32,767 across grades 0–10. A configured curve reads only a valid native integer grade within that range. Absence, byte, short, string, floating point or out-of-range quality uses base capacity without modifying NBT. Unconfigured items retain the pinned native grade interpretation.

The server resolves tag selectors and sends the resulting ID table during Forge login. WeaversJS uses durability protocol **2** on the `weaversjs:durability` channel. It carries exactly 28 ordered slots, each with a presence flag and two bounded integers when present. The channel requires its matching version on both ends. Match the complete client and server builds. Integrated testing verifies the local login message and the shared server table. Authenticated remote transport, reconnects and the live cross-version rejection remain separate qualifications. [Protocol negotiation](https://docs.minecraftforge.net/en/1.20.1/networking/simpleimpl/)

A standalone client is designed to use the snapshot associated with its active connection. Outside an active server or play connection, capacity queries use native values. Scripts can read effective capacity through `stack.getMaxDamage()`. The existing quality transition and repair recipe use the same stack-aware method. Anvil and Mending keep their native amount, eligibility and equipment logic.

Use KubeJS server tags to author selector membership and the JSON file to author curves. This keeps definition ownership, validation, and the frozen server snapshot in one place after tags bind. Startup script registrations would need a second definition source with explicit side and priority rules. Datapack-authored curves would need reload staging and conflict handling. Both are beyond the restart-only JSON contract.

## Existing equipment

Changing capacity leaves stored damage, quality and other tags intact. An existing article can load at or above the new limit. An exhausted configured garment displays zero bar width and a durability line such as `Durability: 0 / 80 (exhausted)`. Normal and advanced tooltips get the status. The line describes current usability. The underlying damage may be greater than the new capacity. The next applicable damage operation can still break the article through the normal vanilla path. A qualifying repair can recover it if the result fits the active capacity.

### Prepare a detached migration

1. Stop the server and take an independent backup of the save and the configuration. Retain the old add-on and Weavers JARs, item-tag data, scripts and the effective old rules. With the old rules active in an isolated copy, record the actual old capacity of each specimen before changing them.
2. Start an independent copy with the proposed new rule and inspect its effective capacity, raw damage, and equipment metadata. If the previous capacity for a specimen cannot be established from the old stack and its authoritative rules, defer migration for that specimen.
3. Preview `WeaversQuality.migrateWear(stack, previousCapacity, wearMode)` with that exact positive integer. The helper reads the destination capacity from the active stack and returns an independent copy. Review the resulting tags and wear before committing a replacement through an operation that owns the slot and revalidates its contents.
4. Keep the backup until the reviewed outcome survives a cold reopen. Reverting rules alone cannot restore items already broken during gameplay. Existing worlds and inventories remain the owner's responsibility.

`'preserve_raw'` keeps raw damage if it fits the active capacity. `'preserve_ratio'` rounds `oldDamage × newCapacity / previousCapacity` up. It rejects exhausted historical wear. Both reject results at or above the new limit, malformed damage, and a zero-capacity destination. Quality and unrelated metadata are carried through intact. The helper accepts neither missing historical capacity nor a guessed default. A supplied number still needs provenance from the caller. The independent quality transition is for changing the grade under the active rules. [Examples](../examples/server_scripts/native_durability.js)

## Repair presentation

The authored repair matches a particular damaged article, paid materials and, optionally, their real grades. Its static result is empty by design. Installed JEI 15.56.0.205 bypasses the static output check for special recipes but still checks whether the crafting category can supply an extension. A meaningful presentation would need the actual target and material selectors, center-slot layout, count of independently paid slots, eligible grades and selected output grade. Any illustrated output should be a labeled example with concrete input damage, grade, and active capacity. Opening a JEI page should never simulate a claim. Recipe transfer should stay disabled until it can distinguish an appropriate actual equipment stack, pay one unit per separate material slot, and preserve Forge remainders. A later optional JEI category extension can present this without putting generic fabricated results in the native crafting recipe. [Quality crafting and repair authoring](quality.md)
