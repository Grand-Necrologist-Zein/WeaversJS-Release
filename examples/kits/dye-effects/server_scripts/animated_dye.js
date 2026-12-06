// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

// Install weaversjs-animated-dye-effects.json as the active dye-effect config.
// Make a default native core first. This recipe pays one clay ball and the core
// to select the effect. Dye-Making Table recipes still choose the bottle's colors.
ServerEvents.recipes(event => {
    event.recipes.weaversjs.dye_core_transition('minecraft:clay_ball', 'default',
        'weavers_example:tidal', 1, 1).id('weavers_example:tidal_core');
});
