# WeaversJS 1.0.0-alpha.1

WeaversJS adds opt-in KubeJS authoring for Weavers Paradise. The initial alpha supports custom Spinning Jenny and Clothcrafting Station recipes, inclusive reward tiers, quality inheritance and repair, configurable garment durability, pigments, animated dye effects, stencil associations, equipment policies and manufacturing observations. The optional JEI correction displays effective workstation costs and finite loom score ranges.

## Compatibility

- Minecraft Java Edition 1.20.1, Forge 47.4.28 and Java 17.
- Weavers Paradise 1.6.4.1 and KubeJS 2001.6.5-build.26. Install compatible dependencies and the same WeaversJS build on each peer.
- JEI 15.56.0.205 is optional. To enable the native recipe display correction, add `jei_recipe_terms` to the client configuration and restart. The matched minimum peers passed the localhost Forge status check. In a separate smoke test, the client with JEI and the server without JEI displayed Forge's general incompatibility flag. That check did not attempt an authenticated login.

## Experimental settlement

Native payment remains the default. Authored dye table, barrel and armor-lootbox settlement are experimental opt-ins. A split save can lose items even after an apparent success. Synchronous incident-store writes can stall ticks. Preserve consistent stopped backups and use the operator reconciliation procedure before clearing a hold. Completion observations do not provide crash-atomic progression rewards.

## Downloads and attribution

Use `weaversjs-1.0.0-alpha.1.jar` for installation and `weaversjs-1.0.0-alpha.1-source.zip` for the exact corresponding MPL-2.0 source. Verify both with `SHA256SUMS.txt`. The tagged repository includes the full gallery and current artwork credits. The ram icon was hand-drawn by the project owner. The promotional banner is an AI-assisted composition based on that artwork.
