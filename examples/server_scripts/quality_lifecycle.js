// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

// Put the recipe examples in a server_scripts file in a pack that opts in.
ServerEvents.recipes(event => {
    // A single damaged cape in the middle, with one cotton cloth from
    // each of two other occupied slots. Native cotton eligibility still applies.
    event.recipes.weaversjs.quality_repair(
        'weaversparadise:cotton_cape', 'weaversparadise:cotton_cloth',
        2, 17, 'native'
    ).id('example:repair/cotton_cape');

    // Declare the named tags before installing this recipe. Here the author
    // deliberately uses checked grades in place of the native repair predicate.
    /** @type {WeaversRepairArguments} */
    const shirtRepair = [
        '#example:repairable_shirts', '#example:shirt_repair_fabric',
        1, 24, 'at_least_target', 6
    ];
    event.recipes.weaversjs.quality_repair(...shirtRepair).id('example:repair/shirt_tag');
});

// These operations return detached copies. The caller owns any inventory action.
const sample = Item.of('weaversparadise:wool_cape', '{quality:10,Damage:42,CustomModelData:7}');
const sameDamage = WeaversQuality.transition(sample, 5, 'preserve_raw');
const sameWear = WeaversQuality.transition(sample, null, 'preserve_ratio');

// Plain KubeJS can query native behavior directly.
const material = Item.of('weaversparadise:wool_cloth', '{quality:7}');
const nativeAccepts = sameDamage.getItem().isValidRepairItem(sameDamage, material);
const nativeCapacity = sameDamage.getMaxDamage();
