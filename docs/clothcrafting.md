# Clothcrafting tiers and returns

The server builder is `event.recipes.weaversparadise.clothcrafting(ingredient, spool_return, game_duration, tiers, spool_cost?, spool_return_count?)`. The exact resource type is `weaversparadise:clothcrafting`. Travel through the native station contract and use a unique effective input. Omitting cost uses the native default. Omitting `spool_return_count` uses six, subject to the returned item's capacity. Write both explicitly when their values matter. See the [tested full example](../examples/server_scripts/cloth_score_rewards.js).

| Entry | Meaning |
| --- | --- |
| `min_score`, `max_score` | Exact nonnegative signed 32-bit integers. Bounds are inclusive, with each new minimum strictly greater than the previous maximum. |
| `result` | Native stack object such as `{item:'weaversparadise:cotton_cloth', nbt:'{quality:4}'}`. |
| `count` | Positive whole number within the selected result item's capacity. Defaults to one. A nested result count may be one or agree with the tier count. |
| `spool_return`, `spool_return_count` | Auxiliary stack and its independent delivery count, which may be zero. |

For quality progression, use the same cloth ID with `nbt:'{quality:2}'` at 0–70 and `nbt:'{quality:6}'` at 71–99, keeping `count:1`. For quantity progression, omit the grade and use `count:1` and `count:3` over those intervals. To vary material, set a different `result.item` in each interval. These are alternative policies for the same source input.

A seeded trial paid four shards and found two cotton cloths at 99 and three silk cloths at 100 and 127. The sampled gap and out-of-range scores produced no tier. The optional companion used its refund path. There is no silent fallback tier. A finite maximum can intentionally leave higher scores uncovered. The configured duration and bounds do not change how the minigame awards points. Test attainability and payment in your pack before using tight boundaries.

KubeJS output replacement can traverse tier outputs and their metadata. Auxiliary returns are independent of replaced products. The optional JEI adapter displays the actual terms on the pinned version. [JEI](jei.md)
