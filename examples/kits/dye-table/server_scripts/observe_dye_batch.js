// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

// Server script. Observe legal stacks after one verified table claim.
WeaversEvents.dyemakingCompleted(event => {
    const products = event.getDeliveredProducts();
    console.info(event.getActorUuid() + ' made ' + event.getQuantity() + ' bottles');
    products.forEach(product => console.info('Delivered ' + product.id + ' ×' + product.count));
    event.getConsumedItems().forEach(stack => console.info('Debited ' + stack.id + ' ×' + stack.count));
    event.getReturnedItems().forEach(stack => console.info('Returned ' + stack.id + ' ×' + stack.count));
});
