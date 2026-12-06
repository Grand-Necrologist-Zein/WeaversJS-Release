// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

StartupEvents.registry('item', event => {
    // Use a unique item ID in your pack namespace. Its identity is saved on garments.
    event.create('weavers_example:signal_stencil', 'weaversjs:stencil')
        .garment('weaversparadise:t_shirt',
            'weavers_example:textures/stencils/shirt_base.png',
            'weavers_example:textures/stencils/shirt_overlay.png')
        .garment('weaversparadise:hand_warmers_cotton',
            'weavers_example:textures/stencils/warmers_base.png',
            'weavers_example:textures/stencils/warmers_overlay.png')
        .texture('weavers_example:item/signal_stencil')
        .displayName('Signal Stencil');
});
