package dev.kumo.weaversjs.mixin;

import dev.kumo.weaversjs.DyeTableSession;
import java.util.function.Supplier;
import net.minecraftforge.network.NetworkEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xox.labvorty.weaversparadise.data.network.DyemakingNetworkMessage;

/** The native payment notice has no originating menu generation. When the server opts in for
 * all tables, acknowledge and retire every such notice before any work is enqueued. This also
 * covers delayed notices after closure, station replacement and switching to another menu. */
@Mixin(value=DyemakingNetworkMessage.class,remap=false)
abstract class RetireTableNotice {
    @Inject(method="handler",at=@At("HEAD"),cancellable=true,require=1)
    private static void weaversjs$retire(DyemakingNetworkMessage message,
            Supplier<NetworkEvent.Context> source, CallbackInfo ci) {
        var context=source.get();
        var player=context.getSender();
        if (player!=null && DyeTableSession.enabled(player.m_20194_())) {
            context.setPacketHandled(true);
            ci.cancel();
        }
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
