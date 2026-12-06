package dev.kumo.weaversjs;

import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;

/** Binds one ordinary prediction to one server challenge on the same client player and
 * equipment image. Nothing is granted locally. Disconnects discard completed and pending intents. */
final class ClientArmorBox {
    private record Intent(Player player,InteractionHand hand,int slot,long expires,byte[] digest) {}
    private static Intent pending;
    static void register() {
        ArmorBoxNetwork.gesture=(p,h)->pending=new Intent(p,h,slot(p,h),p.m_9236_().m_46467_()+40,
            ArmorBoxOpening.fingerprint(p.m_21120_(h)));
        ArmorBoxNetwork.clientReceiver=offer->{
            var intent=pending;
            var player=Minecraft.m_91087_().f_91074_;
            if (intent==null || player!=intent.player || offer.hand()!=intent.hand || offer.slot()!=intent.slot
                || player.m_9236_().m_46467_()>=intent.expires || slot(player,intent.hand)!=intent.slot
                || !Arrays.equals(offer.digest(),intent.digest)
                || !Arrays.equals(intent.digest,ArmorBoxOpening.fingerprint(player.m_21120_(intent.hand)))) return;
            pending=null;
            ArmorBoxNetwork.acknowledge(offer.token());
        };
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(
            (net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut e)->pending=null);
    }
    private static int slot(Player p,InteractionHand hand) {
        return hand==InteractionHand.MAIN_HAND ? p.m_150109_().f_35977_ : 40;
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
