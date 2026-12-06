package dev.kumo.weaversjs;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import org.apache.commons.lang3.tuple.Pair;

/**
 * Restart-only, exact native ability settings. Native code owns all admission and outcomes.
 * The login message carries only the two numerical settings that the native handlers can read
 * on both logical sides. Sound filtering is server-only and Vampirism retains its own file.
 */
public final class AbilityPolicy {
    private static final String FILE = "weaversjs-abilities.json";
    private static final String PROTOCOL = "1";
    private static final int MAX_GRACEFUL = 400, MAX_DEFLECTION = 600;
    private static final Settings NATIVE = new Settings(100, 100, true);
    private static volatile Session session;
    private static final AtomicReference<Remote> REMOTE = new AtomicReference<>();
    private static volatile Supplier<Connection> clientConnection = () -> null;

    private AbilityPolicy() {}

    private record Settings(int graceful, int deflection, boolean muffler) {}
    private record Session(MinecraftServer server, Settings settings) {}
    private record Remote(Connection connection, Settings settings) {}

    /** Forge declares the wire contract independently of earlier durability and dye channels. */
    static void register() {
        MinecraftForge.EVENT_BUS.addListener(AbilityPolicy::start);
        MinecraftForge.EVENT_BUS.addListener(AbilityPolicy::stop);
        var channel = NetworkRegistry.newSimpleChannel(new ResourceLocation("weaversjs", "abilities"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);
        channel.messageBuilder(Snapshot.class, 0, NetworkDirection.LOGIN_TO_CLIENT)
            .loginIndex(Snapshot::getAsInt, (message, index) -> message.index = index)
            .buildLoginPacketList(local -> {
                var running = session;
                return List.of(Pair.of("WeaversJS abilities",new Snapshot(running == null ? NATIVE : running.settings())));
            })
            .encoder(Snapshot::write).decoder(Snapshot::read).noResponse()
            .consumerNetworkThread((message, supplier) -> {
                var context = supplier.get();
                REMOTE.set(new Remote(context.getNetworkManager(), message.settings));
                context.setPacketHandled(true);
            }).add();
    }

    /** Store a client-only lookup without linking client classes on the dedicated server. */
    static void clientConnection(Supplier<Connection> supplier) { clientConnection = supplier; }

    /** Ignore delayed teardown from older connections. */
    static void clearRemote(Connection connection) {
        Remote remote = REMOTE.get();
        if (remote != null && remote.connection() == connection) REMOTE.compareAndSet(remote, null);
    }

    private static void start(ServerStartingEvent event) {
        try {
            session = new Session(event.getServer(), load(FMLPaths.CONFIGDIR.get().resolve(FILE)));
        } catch (IOException | RuntimeException error) {
            throw new IllegalStateException("Invalid " + FILE + ": " + error.getMessage(), error);
        }
    }

    private static void stop(ServerStoppedEvent event) {
        Session running = session;
        if (running != null && running.server() == event.getServer()) session = null;
    }

    /** A strict, bounded flat document distinguishes authored numbers from strings and duplicates. */
    private static Settings load(Path file) throws IOException {
        if (Files.notExists(file)) return NATIVE;
        try (var input = Files.newInputStream(file)) {
            byte[] bytes = input.readNBytes(513);
            if (bytes.length > 512) throw new IllegalArgumentException("Ability file exceeds 512 bytes");
            try (var json = new JsonReader(new StringReader(new String(bytes, StandardCharsets.UTF_8)))) {
                int graceful = 100, deflection = 100;
                boolean muffler = true;
                var keys = new HashSet<String>();
                json.beginObject();
                while (json.hasNext()) {
                    String key = json.nextName();
                    if (!keys.add(key)) throw new IllegalArgumentException("Repeated ability field " + key);
                    switch (key) {
                        case "gracefulPercent" -> graceful = percent(json, key, MAX_GRACEFUL);
                        case "toughAsNailsPercent" -> deflection = percent(json, key, MAX_DEFLECTION);
                        case "soundMuffler" -> muffler = json.nextBoolean();
                        default -> throw new IllegalArgumentException("Unknown ability field " + key);
                    }
                }
                json.endObject();
                if (json.peek() != JsonToken.END_DOCUMENT) throw new IllegalArgumentException("Trailing ability data");
                return new Settings(graceful, deflection, muffler);
            }
        }
    }

    private static int percent(JsonReader json, String key, int maximum) throws IOException {
        if (json.peek() == JsonToken.NUMBER) {
            String value = json.nextString();
            if (value.matches("0|[1-9][0-9]{0,2}")) {
                int number = Integer.parseInt(value);
                if (number <= maximum) return number;
            }
        }
        throw new IllegalArgumentException(key + " expects an integer from 0 to " + maximum);
    }

    /** The presenting client reads the same frozen settings as the logical server.
     * In an integrated game the server lookup also works before login has published its packet. */
    private static Settings settings(Player player) {
        Session running = session;
        if (running != null && player.m_20194_() == running.server()) return running.settings();
        if (!player.m_9236_().f_46443_) return NATIVE;
        Remote remote = REMOTE.get();
        return remote != null && remote.connection() == clientConnection.get() ? remote.settings() : NATIVE;
    }

    /** Scale only the constant in the native additive branch, retaining its exact default float. */
    public static float graceful(float coefficient, Player player) {
        int percent = settings(player).graceful();
        return percent == 100 ? coefficient : coefficient * (percent / 100.0F);
    }

    /**
     * Keep the native roll and inclusive comparison. With zero, the comparison needs a
     * threshold below every possible roll, including exact zero. Positive authored
     * probabilities are bounded to one before the native comparison.
     */
    public static float deflectionThreshold(float nativeChance, Player player) {
        int percent = settings(player).deflection();
        if (percent == 100) return nativeChance;
        return percent == 0 ? -1.0F : Math.min(1.0F, nativeChance * (percent / 100.0F));
    }

    /** Only narrow the existing global gate within the native sculk handler. */
    public static boolean sculkMuffler(boolean nativeEnabled, ServerLevel level) {
        Session running = session;
        return nativeEnabled && (running == null || level.m_7654_() != running.server() || running.settings().muffler());
    }

    /** Integer-only bounded snapshot. Clients have no corresponding serverbound packet. */
    private static final class Snapshot implements IntSupplier {
        private final Settings settings;
        private int index;

        Snapshot(Settings settings) { this.settings = settings; }
        @Override public int getAsInt() { return index; }

        void write(FriendlyByteBuf buffer) {
            buffer.m_130130_(settings.graceful());
            buffer.m_130130_(settings.deflection());
        }

        static Snapshot read(FriendlyByteBuf buffer) {
            int graceful = buffer.m_130242_(), deflection = buffer.m_130242_();
            if (graceful < 0 || graceful > MAX_GRACEFUL || deflection < 0 || deflection > MAX_DEFLECTION
                || buffer.isReadable()) throw new IllegalArgumentException("Invalid WeaversJS ability login data");
            return new Snapshot(new Settings(graceful, deflection, true));
        }
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
