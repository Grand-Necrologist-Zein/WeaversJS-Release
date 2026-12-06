// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

// Optional client_scripts companion for the cotton-cape repair and clay-ball core
// transition examples. Keep this text with the corresponding server recipe definitions.
// JEI's ordinary information category can explain input-sensitive payment without
// promising an exact result stack or asking JEI to choose a player's damaged equipment.
JEIEvents.information(event => {
    event.addItem('weaversparadise:cotton_cape', [
        'Cotton cape repair',
        'Place one damaged cotton cape in the center of a crafting table. Place one eligible cotton cloth in each of two other slots.',
        'One craft removes up to 17 damage and keeps the cape quality. The native garment checks the repair material.'
    ]);
    event.addItem('weaversparadise:dye_core', [
        'Lamp core transition',
        'Place one redstone dye core and two clay balls in three separate crafting slots.',
        'The result is a lamp core. Its light is calculated from the input light plus four within the supported range.'
    ]);
});
