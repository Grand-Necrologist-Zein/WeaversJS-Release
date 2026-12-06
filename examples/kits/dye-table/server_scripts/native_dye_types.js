// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

// The server freezes palette membership at startup. Native slot admission is a separate tag.
ServerEvents.tags('item', event => {
    event.add('example:earth_pigments', ['minecraft:flint', 'minecraft:brick']);
    event.add('weaversparadise:custom_dyes', '#example:earth_pigments');
});

ServerEvents.recipes(event => {
    // A marked starting core can be acquired through a pack-defined ordinary shapeless recipe.
    var core = Item.of('weaversparadise:dye_core',
        '{dyeType:"default",lightValue:1,"weaversjs:inherit_fresh_light":1b,"weaversjs:fresh_charges":3}');
    event.shapeless(core, ['minecraft:slime_ball', 'minecraft:flint']).id('example:small_batch_core');
    // This opt-in transition requires one material slot and retains the marker on the input core.
    event.recipes.weaversjs.dye_core_transition('minecraft:clay_ball','default','rainbow',3,1)
        .id('example:rainbow_core');
});
