package dev.kumo.weaversjs;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.registries.ForgeRegistries;
import org.apache.commons.lang3.tuple.Pair;

/**
 * Owns one immutable table per server lifetime. The integrated JVM shares that
 * table across its logical sides. A standalone client gets the resolved table
 * from its server during Forge login, before inventory packets are processed.
 */
public final class DurabilitySession {
    // Revision 1 carried three slots; revision 2 identifies the expanded ordered table.
    private static final String PROTOCOL = "2";
    private static volatile Map<ResourceLocation, DurabilityRules.Curve> serverRules;
    private static final AtomicReference<RemoteRules> REMOTE = new AtomicReference<>();
    private static volatile Supplier<Connection> currentClientConnection = () -> null;

    private DurabilitySession() {}

    /** Register the lifecycle listeners and the versioned server-to-client login message. */
    static void register() {
        var bus = MinecraftForge.EVENT_BUS;
        bus.addListener(DurabilitySession::start);
        bus.addListener(DurabilitySession::stop);
        var channel = NetworkRegistry.newSimpleChannel(new ResourceLocation("weaversjs", "durability"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
        channel.messageBuilder(Snapshot.class, 0, NetworkDirection.LOGIN_TO_CLIENT)
            .loginIndex(Snapshot::getAsInt, (message, index) -> message.index = index)
            .buildLoginPacketList(local -> {
                var rules = serverRules;
                return List.of(Pair.of("WeaversJS durability", new Snapshot(rules == null ? Map.of() : rules)));
            })
            .encoder(Snapshot::write).decoder(Snapshot::read).noResponse()
            .consumerNetworkThread((message, supplier) -> {
                var context = supplier.get();
                // The network thread publishes immutable data only. It does not look up
                // game state, change inventory, or accept configuration back from clients.
                REMOTE.set(new RemoteRules(context.getNetworkManager(), message.rules));
                context.setPacketHandled(true);
                LogUtils.getLogger().info("[WeaversJS] Received durability login table for {} garments",
                    message.rules.size());
            }).add();
    }

    /** Install the physical-client supplier without linking Minecraft client classes on a server. */
    static void clientConnection(Supplier<Connection> supplier) { currentClientConnection = supplier; }

    /** Discard the table only for the connection which ended, even during a failed join. */
    static void clearRemote(Connection ended) {
        RemoteRules value = REMOTE.get();
        if (value != null && value.connection == ended) REMOTE.compareAndSet(value, null);
    }

    private static void start(ServerStartingEvent event) {
        try {
            serverRules = DurabilityRules.load(FMLPaths.CONFIGDIR.get().resolve(DurabilityRules.FILE));
            LogUtils.getLogger().info("[WeaversJS] Frozen durability rules for {} garments", serverRules.size());
        } catch (IOException | RuntimeException exception) {
            throw new IllegalStateException("Invalid WeaversJS durability configuration: " + exception.getMessage(),
                exception);
        }
    }

    private static void stop(ServerStoppedEvent event) { serverRules = null; }

    /**
     * Entry point for the selected native methods. Zero means the caller must
     * keep the original native result. The item identity check also preserves
     * direct item calls that pass someone else's ItemStack.
     */
    public static int capacity(Item owner, ItemStack stack) {
        if (stack.m_41720_() != owner) return 0;
        var rules = serverRules;
        if (rules == null) {
            var snapshot = REMOTE.get();
            if (snapshot == null || snapshot.rules.isEmpty()
                || snapshot.connection != currentClientConnection.get()) return 0;
            rules = snapshot.rules;
        }
        if (rules.isEmpty()) return 0;
        var curve = rules.get(ForgeRegistries.ITEMS.getKey(owner));
        return curve == null ? 0 : curve.capacity(stack);
    }

    private record RemoteRules(Connection connection, Map<ResourceLocation, DurabilityRules.Curve> rules) {}

    /**
     * Login carries a single fixed slot for each method owner. Clients validate
     * the curve again without parsing arbitrary resource IDs or querying tags.
     */
    private static final class Snapshot implements IntSupplier {
        private final Map<ResourceLocation, DurabilityRules.Curve> rules;
        private int index;

        Snapshot(Map<ResourceLocation, DurabilityRules.Curve> rules) { this.rules = rules; }

        @Override public int getAsInt() { return index; }

        void write(FriendlyByteBuf buffer) {
            for (var id : DurabilityRules.SUPPORTED) {
                var curve = rules.get(id);
                buffer.writeBoolean(curve != null);
                if (curve != null) {
                    buffer.m_130130_(curve.base());
                    buffer.m_130130_(curve.perGrade());
                }
            }
        }

        static Snapshot read(FriendlyByteBuf buffer) {
            var decoded = new HashMap<ResourceLocation, DurabilityRules.Curve>();
            for (var id : DurabilityRules.SUPPORTED) {
                if (buffer.readBoolean()) decoded.put(id,
                    new DurabilityRules.Curve(buffer.m_130242_(), buffer.m_130242_()));
            }
            if (buffer.isReadable()) throw new IllegalArgumentException("trailing durability login data");
            return new Snapshot(Map.copyOf(decoded));
        }
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
