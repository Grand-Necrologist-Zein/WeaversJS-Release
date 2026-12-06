// This Source Code Form is subject to the terms of the Mozilla Public
// License, v. 2.0. If a copy of the MPL was not distributed with this
// file, You can obtain one at https://mozilla.org/MPL/2.0/.

// Selected declaration surface from the matched 0.24.0-alpha ProbeJS dump.
declare const WeaversLootboxEvents: {
    opened(handler: (event: Internal.LootboxOpenedEvent) => void): void;
};
declare namespace Internal {
    class LootboxOpenedEvent extends EventJS {
        getActorUuid(): UUID;
        getOpeningHand(): string;
        getOriginalBox(): ItemStack;
        isCreative(): boolean;
        getConsumedBoxes(): number;
        getRewardCount(): number;
        getReward(index: number): ItemStack;
    }
}
