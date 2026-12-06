// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

// Optional client_scripts companion for example:quality/clipped_paper in quality.js.
// An information page explains the result for any supplied grades without selecting one.
JEIEvents.information(event => {
    event.addItem('minecraft:paper', [
        'Clipped paper quality',
        'Place an iron nugget and a gold nugget side by side. The recipe makes three paper.',
        'It averages valid integer grades from the occupied slots and rounds down. Ungraded slots are skipped.'
    ]);
});
