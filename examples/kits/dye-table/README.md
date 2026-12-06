# Dye table configurations

Start in a disposable world. Native pigment and core examples use `dye_foundations.js`, `weaversjs-pigments.json` and server item tags. The optional `native_dye_types.js` demonstrates prepared cores and tag pigments. Choose just one active palette filename `config/weaversjs-pigments.json` and one transition for each grid.

For experimental table prices, copy `weaversjs-dye-table.txt` and `weaversjs-dye-costs.json` into server `config/` and install `dye_cost_tags.js`. To test authored vessels, use `dye_vessel_tags.js` and select either `weaversjs-dye-vessels.json` or the optional `weaversjs-dye-batch.json` renamed to `weaversjs-dye-vessels.json`. Use `observe_dye_batch.js` or the single-event logger to inspect actual returns and quantities. If you select the sample price file for the barrel, first supply the Tidal effect from the dye-effect kit or remove that effect-specific pricing row. Enable the barrel separately with `weaversjs-dye-barrel.txt` and pair it with `observe_barrel.js`. Restart after config and tag edits.

Review the sample prices and selectors before paying. Read the [experimental settlement and recovery procedure](../../../docs/settlement-recovery.md).
