// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

// Optional pack example. The author selects the garment, payment and region.
ServerEvents.recipes(event => {
    var garment = 'weaversparadise:t_shirt';
    event.shapeless(garment, [garment, 'minecraft:clay_ball'])
        .modifyResult((grid, template) => {
            var input = grid.find(garment);
            try {
                var cleaned = WeaversDyes.resetRegion(input, 'base');
                // An already clean or malformed region supplies no result to take.
                return cleaned.nbt.equals(input.nbt) ? Item.empty : cleaned;
            } catch (error) {
                return Item.empty;
            }
        })
        .id('example:clean_shirt_base');
});
