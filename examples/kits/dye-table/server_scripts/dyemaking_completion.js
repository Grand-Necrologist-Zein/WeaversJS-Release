// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

// One verified settlement yields one observation, including a fresh batch.
// Use forEach on the runtime's Java list. Empty returns need no special indexing.
WeaversEvents.dyemakingCompleted(event => {
    console.info(`Dye-Making Table ${event.getPosition()} completed ${event.getOperation()} for ${event.getActorUuid()}`);
    event.getDeliveredProducts().forEach(stack => {
        console.info(`Delivered ${stack.count} × ${stack.id} to ${event.getDestination()}`);
    });
    event.getReturnedItems().forEach(stack => {
        console.info(`Returned ${stack.count} × ${stack.id}`);
    });
});
