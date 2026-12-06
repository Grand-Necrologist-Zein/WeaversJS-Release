// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

// Server-side tags for the sample rule file. The authoritative table resolves them at startup.
ServerEvents.tags('item', event => {
    event.add('weavers_example:table_vessels', ['minecraft:iron_nugget', 'minecraft:copper_ingot']);
    event.add('weavers_example:table_sources', ['minecraft:clay_ball', 'minecraft:paper']);
});
