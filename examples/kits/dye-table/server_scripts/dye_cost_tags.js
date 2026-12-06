// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

// Server script for the pricing example. Use your own selector tags and pigment palette.
ServerEvents.tags('item', event => {
    event.add('weavers_example:paid_pigments', ['minecraft:red_dye', 'minecraft:blue_dye', 'minecraft:brick', 'minecraft:stick', 'minecraft:paper']);
    event.add('weaversparadise:custom_dyes', ['minecraft:brick', 'minecraft:stick', 'minecraft:paper']);
    event.add('weavers_example:costly_garments', ['weaversparadise:t_shirt', 'weaversparadise:tank_top', 'weaversparadise:hand_warmers_cotton']);
});
