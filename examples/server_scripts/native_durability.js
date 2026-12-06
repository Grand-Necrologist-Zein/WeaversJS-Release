// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

// Enable the separate config example only in a pack that opts in.
// Tags are ordinary server assets or KubeJS tags, and are resolved at server start.
ServerEvents.tags('item', event => {
    event.add('example:custom_durability', 'weaversparadise:cotton_cape');
    event.add('example:custom_durability', 'weaversparadise:wool_cape');
    event.add('example:custom_durability', 'weaversparadise:pants_silk');
});

// Inspect the active capacity through the ordinary stack method.
// Run this under an active logical server, such as inside a player event.
function describeExampleCape() {
    const cape = Item.of('weaversparadise:cotton_cape', '{quality:5,Damage:60}');
    const lowerGrade = WeaversQuality.transition(cape, 2, 'preserve_ratio');
    return [cape.getMaxDamage(), lowerGrade.getMaxDamage(), lowerGrade.getDamageValue()];
}

// Call only after the proposed new rules have started in a disposable world.
// recordedCapacity comes from this specimen under the authoritative old rules.
function previewExampleMigration(stack, recordedCapacity) {
    return WeaversQuality.migrateWear(stack, recordedCapacity, 'preserve_ratio');
}
