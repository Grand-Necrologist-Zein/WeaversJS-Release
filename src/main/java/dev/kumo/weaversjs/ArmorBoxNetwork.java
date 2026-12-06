package dev.kumo.weaversjs;

import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/** Protocol 1 challenges contain a nonce, hand, slot and 32-byte digest. Confirmations
 * contain only the nonce. The peer cannot supply a reward, price, destination or player. */
public final class ArmorBoxNetwork {
    private static final String VERSION="1";
    private static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation("weaversjs","armor_box"),
        () -> VERSION,VERSION::equals,VERSION::equals);
    static BiConsumer<Player,InteractionHand> gesture=(p,h)->{};
    static Consumer<Challenge> clientReceiver=c->{};

    static void register() {
        CHANNEL.messageBuilder(Challenge.class,0,NetworkDirection.PLAY_TO_CLIENT)
            .encoder(Challenge::write).decoder(Challenge::read)
            .consumerMainThread((m,s)->clientReceiver.accept(m)).add();
        CHANNEL.messageBuilder(Confirmation.class,1,NetworkDirection.PLAY_TO_SERVER)
            .encoder((m,b)->b.m_130077_(m.token)).decoder(b->new Confirmation(b.m_130259_()))
            .consumerMainThread((m,s)->{
                var actor=s.get().getSender();
                if (actor!=null) ArmorBoxOpening.confirm(actor,m.token);
            }).add();
    }

    public static void predict(Player player,InteractionHand hand) { gesture.accept(player,hand); }
    static void challenge(ServerPlayer player,UUID token,InteractionHand hand,int slot,byte[] digest) {
        CHANNEL.send(PacketDistributor.PLAYER.with(()->player),new Challenge(token,hand,slot,digest));
    }
    static void acknowledge(UUID token) { CHANNEL.sendToServer(new Confirmation(token)); }

    record Challenge(UUID token,InteractionHand hand,int slot,byte[] digest) {
        void write(FriendlyByteBuf b) {
            b.m_130077_(token); b.m_130068_(hand); b.writeByte(slot); b.writeBytes(digest);
        }
        static Challenge read(FriendlyByteBuf b) {
            var token=b.m_130259_(); var hand=b.m_130066_(InteractionHand.class); int slot=b.readUnsignedByte();
            byte[] digest=new byte[32]; b.readBytes(digest);
            if (b.isReadable() || (hand==InteractionHand.MAIN_HAND ? slot>8 : slot!=40))
                throw new IllegalArgumentException("Invalid armor box challenge");
            return new Challenge(token,hand,slot,digest);
        }
    }
    private record Confirmation(UUID token) {}
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
