// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

// Optional recipes for your pack. Each uses a distinct input set.
ServerEvents.recipes(event => {
    event.recipes.weaversparadise.stonecutter_crafting(
        '2x minecraft:book', 'minecraft:amethyst_shard', '{CustomModelData:39}', 'example_bookbinding'
    ).id('example:stonecutting/books');

    // Flint is an additional cost in this example. Glowstone drives the native conversion.
    event.custom({type:'weaversparadise:dye_core_upgrade', group:'example_upgrade',
        ingredients:[{item:'weaversparadise:dye_core'}, {item:'minecraft:glowstone_dust'}, {item:'minecraft:flint'}],
        result:{item:'weaversparadise:dye_core',count:1}
    }).id('example:dye_core/three_input_upgrade');

    // The server takes the name from the rename token and creates a new plushie.
    event.custom({type:'weaversparadise:plushie_renaming', group:'example_rename',category:'misc',
        ingredients:[{item:'weaversparadise:player_plushie'},
            {item:'weaversparadise:player_plushie_rename_token'}, {item:'minecraft:string'}],
        result:{item:'weaversparadise:player_plushie',count:1}
    }).id('example:plushie/three_input_rename');
});
