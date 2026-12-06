# Configuration reference

Put these files in the instance `config/` directory for the indicated owner. Missing optional files preserve native behavior unless a separately authored policy applies. Tags used for restart-only tables resolve from the server’s effective startup data.

| Filename | Authority and validation | Reference |
| --- | --- | --- |
| `weaversjs-durability.json` | Server at restart. Exact supported item overrides tags. Each capacity must fit 1–32,767 for grades 0–10. | [Durability](durability.md) |
| `weaversjs-abilities.json`, `weaversjs-vampirism.txt` | Server at restart. Graceful 0–400%, Tough as Nails 0–600%, regular sensor boolean, Vampirism 0–200%. | [Abilities](abilities.md) |
| `weaversjs-pigments.json` | Server at restart. Valid selector and hex RGB, exact item before tags. | [Pigments](dyes.md#give-an-existing-item-a-mixing-color) |
| `weaversjs-dye-effects.json` | Shared definitions at process restart. Up to 64; even animated periods 20–24,000 ticks. | [Effects](dye-effects.md) |
| `weaversjs-dye-table.txt`, `weaversjs-dye-barrel.txt` | Experimental independently opt-in servers. Put `authoritative` in the chosen file and restart. | [Payment and recovery](dye-settlement.md) |
| `weaversjs-dye-costs.json`, `weaversjs-dye-vessels.json` | Experimental payment policies at restart. Pigment 1–64, region charge 1–10, fresh batch 1–4 with space and stack limits. | [Costs](dye-costs.md) · [Vessels](dye-vessels.md) |
| `weaversjs-visual-fixes.txt` | Client at restart. Up to 256 UTF-8 bytes, one unique exact option per line, blank lines allowed. Options are `shirt_shapes`, `crop_top_barrel_preview` and `jei_recipe_terms`. | [Native appearance](stencils.md#optional-native-presentation-corrections) · [JEI](jei.md) |

Recipe scripts, loot tables and participating tags use normal server data reload unless a restart-only resolved rule already references a tag. Save changed startup scripts on both sides before a full restart. Pixel and translation updates use resource reload. [Side ownership](multiplayer.md)
