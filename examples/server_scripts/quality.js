// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

// Disposable examples. Keep IDs unique and check for matching recipes in the target pack.
ServerEvents.recipes(event => {
    const result = {item: 'minecraft:paper', count: 3, nbt: '{CustomModelData:7}'};

    // A two-slot recipe inherits the valid integer grades of those ingredients.
    event.recipes.weaversjs.quality_shaped(
        result, ['AB'], {A: 'minecraft:iron_nugget', B: 'minecraft:gold_nugget'},
        {mode: 'inherit'}
    ).id('example:quality/clipped_paper');

    // The native milk bucket returns its empty bucket. The grade is explicit.
    event.recipes.weaversjs.quality_shapeless(
        result, ['minecraft:milk_bucket', 'minecraft:wheat'],
        {mode: 'fixed', value: 6}
    ).id('example:quality/fixed_paper');

    // Only the quality key is cleared. The output retains CustomModelData.
    event.recipes.weaversjs.quality_shaped(
        {item: 'minecraft:paper', count: 3, nbt: '{quality:8,CustomModelData:7}'},
        ['A'], {A: 'minecraft:bone'}, {mode: 'remove'}
    ).id('example:quality/ungraded_paper');
});
