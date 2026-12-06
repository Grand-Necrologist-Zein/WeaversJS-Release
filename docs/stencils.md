# Author a native stencil

Place [the startup example](../examples/kits/stencil/startup_scripts/stencil_foundations.js) in `kubejs/startup_scripts`. Supply your own matching masks and item texture through `kubejs/assets` or a resource pack using the exact paths in the example. Use a pack-owned item ID, choose one or more otherwise supported garments, and supply two distinct mask resources for each. Install matching startup scripts on server and client. Launch a new process for registration changes.

```js
StartupEvents.registry('item', event => {
    event.create('weavers_example:signal_stencil', 'weaversjs:stencil')
.garment('weaversparadise:t_shirt',
            'weavers_example:textures/stencils/shirt_base.png',
            'weavers_example:textures/stencils/shirt_overlay.png')
.texture('weavers_example:item/signal_stencil')
.displayName('Signal Stencil');
});
```

`garment(itemId, baseMask, overlayMask)` selects an exact native garment. The first resource is tinted by the base dye. The second is tinted by the stencil dye. Texture names include `textures/` and `.png`, so the asset begins at `assets/<namespace>/textures/`. The ordinary KubeJS item icon takes an item texture ID such as `weavers_example:item/signal_stencil`. Author acquisition and any recipes through normal KubeJS. The add-on ships with zero authored stencils.

Use the `weaversparadise:` namespace for every item below.

| Garment IDs | Native renderer and material | Mask size | Selection |
| --- | --- | --- | --- |
| `t_shirt`, `tank_top`, `wool_vest` | `tops` with cotton, silk, wool | 32×32 | Single |
| `hand_warmers_cotton`, `hand_warmers_silk`, `hand_warmers_wool` | `hand_warmers` with cotton, silk, wool | 16×16 | Left and right |
| `long_sleeve_cotton`, `sweater_wool` | `pullover` with cotton, wool | 32×32 | Single |
| `poncho` | `poncho` with cotton | 32×32 | Single |
| `overalls` | `overalls` with cotton | 32×32 | Single |
| `pants_cotton`, `pants_jeans`, `pants_silk`, `pants_wool` | `pants` with cotton, jeans, silk, wool | 32×32 | Single |
| `thigh_highs_cotton`, `thigh_highs_silk`, `thigh_highs_wool` | `thigh_highs` with cotton, silk, wool | 16×16 | Left and right |

The builder keeps the stencil reusable, unstackable and free of durability. It accepts 1–36 associations per stencil, covering up to 29 distinct audited garments, and up to 64 authored items per process. A repeated target or an unsupported garment rejects setup. KubeJS rejects duplicate item IDs during registry startup. The common integration rejects an already occupied authored stencil name when binding eligibility. In the client texture lookup, an existing exact native tuple keeps precedence.

A registered item such as `weavers_example:signal_stencil` stores `weaversjs/weavers_example/signal_stencil` on the garment. Keep item IDs stable for saved equipment. Unavailable registration or a missing, unreadable or incorrectly sized mask uses the native default appearance for that garment and material while retaining the saved stencil name. In-game resource reload re-evaluates the masks. Built-in name, item and eligibility tables retain their native behavior. The native hand-warmer and thigh-high models share a pair across both sides. The choker and ushanka resolve two independent pairs.

[Coverage catalogue](catalogues/stencil-layout-catalogue.json)

## Specialized garments

Use the three-argument method for the cap and pompon hat (64×64) and for the cotton, silk and wool capes (64×32). Each cape uses one pair for the item, barrel, cape layer and elytra layer. Author the entire rectangular sheet so both geometries can sample it.

For an item with two associations, call `garmentVariant(itemId, variant, baseMask, overlayMask)` twice on the same builder. Both masks in a pair must have the dimensions below. Each path is a canonical namespaced PNG resource. An incomplete set fails common setup before native eligibility is written.

| Native item IDs | Accepted selectors | Mask size |
| --- | --- | --- |
| `shirt_cotton`, `shirt_silk` | `closed`, `open` | 32×32 |
| `cotton_hoodie`, `wool_hoodie`, `cotton_crop_top_long_sleeved` | `regular`, `sagging` | 32×32 |
| `choker` | `primary`, `secondary` | 32×32 |
| `ushanka` | `primary`, `secondary` | 64×64 |

The native barrel's left stencil slot writes the primary association and the right slot writes the secondary association on the choker and ushanka. The renderer draws both on the same model. Use distinct UV areas for the two designs to control occlusion. Missing assets fall back per tuple. Exact native registrations retain priority.

The normal upperwear control toggles a stack in the Curios upperwear slot. By default, the two native shirts store `is_open` and continue to display the closed design. WeaversJS offers an exact-item client opt-in that allows the installed key control to select the open design. Hoodies and the crop top select their second pair. The crop top can also opt into a central barrel preview.

## Optional native presentation corrections

On the physical client, create `config/weaversjs-visual-fixes.txt` and restart. Put one exact option on each line. An absent or empty file preserves stock presentation. Blank lines are allowed. The file is limited to 256 bytes. Unknown or duplicate names reject setup. [JEI option example](../examples/config/weaversjs-visual-fixes.txt)

| Option | Native behavior enabled |
| --- | --- |
| `shirt_shapes` | The exact cotton and silk shirts read their stored native boolean in client presentation. The existing key toggles shirts equipped in the Curios upperwear slot. Native texture lookup selects either authored pair or the native fallback. |
| `crop_top_barrel_preview` | The central Dyeing Barrel panel draws its existing result stack using the native cotton crop-top model and both dye passes. A saved sagging or regular flag follows the existing native mask selection and the screen's rotation. |
