// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

// Copy into kubejs/server_scripts only in a pack that wants these recipes.
ServerEvents.tags('item', event => {
    // Native menu admission is independent of the color in config/weaversjs-pigments.json.
    event.add('weaversparadise:custom_dyes', 'minecraft:brick');
    event.add('example:core_materials', 'minecraft:clay_ball');
});

ServerEvents.recipes(event => {
    // Use two occupied material slots. The table takes one item from each.
    event.recipes.weaversjs.dye_core_transition('#example:core_materials', 'redstone', 'lamp', 4, 2)
        .id('example:brighten_core');
    // A same-type transition is useful for dimming. At zero light it has no output.
    event.recipes.weaversjs.dye_core_transition('minecraft:flint', 'lamp', 'lamp', -3, 1)
        .id('example:dim_core');
});
