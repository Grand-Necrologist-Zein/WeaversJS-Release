// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

// Optional server_scripts example. Give each station input one effective recipe.
// The machine checks your inclusive intervals on completion. The gap at 71–79 is intentional.
ServerEvents.recipes(event => {
    event.recipes.weaversparadise.clothcrafting(
        'minecraft:prismarine_shard', 'minecraft:stick', 480,
        [
            {min_score: 0, max_score: 70, result: {item: 'minecraft:paper'}, count: 1},
            {min_score: 80, max_score: 99, result: {item: 'weaversparadise:cotton_cloth', nbt: '{quality:4}'}, count: 2},
            {min_score: 100, max_score: 127, result: {item: 'weaversparadise:silk_cloth', nbt: '{quality:9,example:1b}'}, count: 3}
        ],
        4, 2
    ).id('example:graded_weave');
    event.recipes.weaversparadise.spinning_jenny(
        'weaversparadise:wool_spool', 'minecraft:brick', 'weaversparadise:empty_spool', 3, 20
    ).id('example:three_brick_spool');
});
