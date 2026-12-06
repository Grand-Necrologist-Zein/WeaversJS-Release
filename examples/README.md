# Examples

Install only the individual example you want. Use your own namespace and choose unique recipe IDs and ingredients.

| Source folder | Destination and scope |
| --- | --- |
| [server_scripts](server_scripts) | `kubejs/server_scripts/`. Reload recipes and tags with `/reload`. Restart when a referenced config requires it. |
| [client_scripts](client_scripts) | `kubejs/client_scripts/`, JEI required. Pair the paper entry with `quality.js`. Pair repair and core info with `quality_lifecycle.js` and the dye kit's `dye_foundations.js`. |
| [config](config) | `config/` on the indicated side. See the [configuration reference](../docs/configuration.md). |
| [kits](kits) | Coordinated examples with per-kit installation steps. |
| [probejs](probejs) | Optional TypeScript interfaces for a matching ProbeJS environment. Generate your actual declarations with the installed versions. |

The native recipe example adds separate recipes. Existing vanilla or native recipe IDs are owned by their packs. The quick-start spinner and the spinner inside the cloth-score script share an ID. Choose one. The quality example scripts show alternate policies and may share input combinations. Use one effective recipe per grid. The lootbox example sets the global authored `weaversjs:armor_lootbox/contents` resource for tagged boxes and can replace a pack's existing resource at that path. Experimental dye examples belong in a copied test world.
