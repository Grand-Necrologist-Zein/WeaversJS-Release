// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

// Install in kubejs/server_scripts to observe native jobs without changing them.
WeaversEvents.spinningCompleted(event => {
    const product = event.getProduct();
    console.info(`Jenny ${event.getRecipeId()} committed ${event.getQuantity()} × ${product.id}`);
});

WeaversEvents.clothcraftingCompleted(event => {
    let count = 0;
    event.getReturnedItems().forEach(stack => { count += Number(stack.count); });
    console.info(`Loom ${event.getRecipeId()} committed ${event.getQuantity()} product and ${count} returned items`);
    console.info(`Resolver score ${event.getScore()} (${event.getScoreTrust()})`);
    if (event.getScoreTrust() === "integrity_verified") {
        console.info(`Paid round ${event.getTransactionId()} started by ${event.getActorUuid()} (${event.getRecoveryKind()})`);
    }
});
