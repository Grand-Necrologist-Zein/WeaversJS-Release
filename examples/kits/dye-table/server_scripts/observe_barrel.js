// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

// Server script. Enable the companion restart-only barrel option to observe paid claims.
WeaversEvents.dyeingCompleted(event => {
    const regions = [];
    const costs = [];
    const bottles = [];
    event.getAffectedRegions().forEach(region => regions.push(region));
    event.getRegionChargeCosts().forEach(cost => costs.push(cost));
    event.getBottlesAfter().forEach(bottle => bottles.push(bottle));
    regions.forEach((region, i) => {
        console.info('Applied ' + region + ' for ' + costs[i] + ' charges, remaining vessel ' + bottles[i].id);
    });
    console.info(event.getActorUuid() + ' completed ' + event.getOperation() + ' and received ' + event.getProduct().id +
        ' on ' + event.getDestination() + ' for ' + event.getChargesConsumed() + ' charges');
});
