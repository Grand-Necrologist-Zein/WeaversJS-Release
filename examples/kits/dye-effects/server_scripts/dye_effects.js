// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

ServerEvents.recipes(event => {
    // Pack-owned acquisition for an existing native core. No new item or transaction handler.
    const blank = Item.of('weaversparadise:dye_core',
        '{dyeType:"default",lightValue:14,"weaversjs:inherit_fresh_light":1b,"weaversjs:fresh_charges":2}');
    event.shapeless(blank, ['minecraft:slime_ball', 'minecraft:gold_nugget']).id('example:prepared_dye_core');
    event.recipes.weaversjs.dye_core_transition('minecraft:clay_ball', 'default',
        'weavers_example:secondary/lantern_station_swatch', 1, 1).id('example:lantern_core');
});
