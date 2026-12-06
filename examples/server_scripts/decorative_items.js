// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

// Call from the recipe or loot rule that owns the output.
function dyeDecorativeShark(bottle) {
    const shark = Item.of('weaversparadise:blahaj').item.getDefaultInstance();
    return WeaversDyes.withBottle(shark, 'left_base', bottle);
}
