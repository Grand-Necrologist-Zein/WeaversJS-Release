package dev.kumo.weaversjs;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;

/**
 * Server-thread ownership of bounded, per-world uncertainty markers. A marker reaches
 * the world directory before an opted-in service starts writing game inventory. It
 * contains an incident ID, subject, payer, destination and product-stack count. It cannot be used to replay rewards.
 *
 * The immutable expected file image also catches an operational mistake such as editing
 * a live world's markers. Each update forces the temporary file, atomically replaces the
 * snapshot and checks its bytes. These operations do not make Minecraft saves atomic.
 */
final class SettlementFaults {
    private static final int LIMIT = 128;
    private static final int MAX_BYTES = 65536;
    private static final String HEADER = "weaversjs-settlements-v1\n";
    private static SettlementFaults current;
    private final Path directory;
    private final Map<String, Incident> records = new LinkedHashMap<>();
    private final Set<UUID> active = new HashSet<>();
    private byte[] expected;
    private boolean unavailable;

    private record Incident(UUID id, String subject, String reason, String context) {}

    /** The world lock and logical server thread serialize all normal writers. Native
     * worlds without an enabled claim acquire no on-disk files from this service. */
    private SettlementFaults(MinecraftServer server) {
        directory = server.m_129843_(LevelResource.f_78182_).resolve("weaversjs-settlements");
        try {
            if (Files.notExists(directory, LinkOption.NOFOLLOW_LINKS)) return;
            requireDirectory();
            expected = read();
            decode(expected);
        } catch (IOException | RuntimeException e) {
            disable(e);
        }
    }

    static void register() {
        MinecraftForge.EVENT_BUS.addListener((ServerAboutToStartEvent e) -> current = new SettlementFaults(e.getServer()));
        MinecraftForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> current = null);
        MinecraftForge.EVENT_BUS.addListener(SettlementFaults::commands);
    }

    static String station(DyeCommit.Location site) {
        var p = site.position();
        return site.family() + " " + site.dimension() + " " + p.m_123341_() + " " + p.m_123342_() + " " + p.m_123343_();
    }

    static String box(UUID actor) { return "box " + actor; }

    static boolean blocked(String subject) {
        return current == null || current.unavailable || current.records.containsKey(subject);
    }

    /** Refuse payment when a prepared marker cannot be verified. One active operation
     * cannot resolve another's record, including during a reentrant operator callback. */
    static boolean begin(String subject, UUID payer, String destination, int products) {
        if (blocked(subject) || current.records.size() >= LIMIT) return false;
        var row = new Incident(UUID.randomUUID(), subject, "prepared", payer + " " + destination + " " + products);
        current.records.put(subject, row);
        if (!current.persist()) return false;
        current.active.add(row.id());
        return true;
    }

    /** Successful readback retired the in-memory ambiguity. A failed file update still
     * suppresses the receipt and disables custom claims until storage is reconciled. */
    static boolean verified(String subject) {
        var row = current.records.get(subject);
        if (row == null || !current.active.remove(row.id())) throw new IllegalStateException("Missing active settlement");
        current.records.remove(subject);
        return current.persist();
    }

    /** The prepared marker already protects the subject if publishing its diagnostic
     * update fails. Details of the exception stay in the server log. */
    static void uncertain(String subject, RuntimeException error) {
        var row = current.records.get(subject);
        if (row != null) {
            current.active.remove(row.id());
            current.records.put(subject, new Incident(row.id(), subject, "write-or-readback", row.context()));
            current.persist();
            LogUtils.getLogger().error("[WeaversJS] Reconcile settlement {} at {}", row.id(), subject, error);
        }
    }

    private Path snapshot() { return directory.resolve("faults.v1"); }
    private Path temporary() { return directory.resolve("faults.pending"); }

    private void requireDirectory() throws IOException {
        if (!Files.isDirectory(directory, LinkOption.NOFOLLOW_LINKS) || !Files.notExists(temporary(), LinkOption.NOFOLLOW_LINKS))
            throw new IOException("Unavailable directory or unfinished snapshot replacement");
    }

    private byte[] read() throws IOException {
        if (!Files.isRegularFile(snapshot(), LinkOption.NOFOLLOW_LINKS)) throw new IOException("Missing fault snapshot");
        try (var in = Files.newInputStream(snapshot())) {
            byte[] data = in.readNBytes(MAX_BYTES + 1);
            if (data.length > MAX_BYTES) throw new IOException("Oversized fault snapshot");
            return data;
        }
    }

    /** Allow only the format generated by this version. A truncated file, even one
     * ending exactly on a record boundary, must never look like an empty registry. */
    private void decode(byte[] data) throws IOException {
        String file = new String(data, StandardCharsets.UTF_8);
        int offset = file.indexOf('\n');
        if (offset != 64) throw new IOException("Invalid fault checksum header");
        String body = file.substring(offset + 1);
        if (!body.startsWith(HEADER) || !body.endsWith("\n") || !file.substring(0, offset).equals(hash(body)))
            throw new IOException("Invalid fault version or checksum");
        var ids = new HashSet<UUID>();
        for (String line : body.substring(HEADER.length()).lines().toList()) {
            String[] fields = line.split("\t", -1);
            if (fields.length != 4 || records.size() >= LIMIT) throw new IOException("Invalid incident fields or count");
            UUID id = UUID.fromString(fields[0]);
            if (!id.toString().equals(fields[0]) || !ids.add(id) || !validSubject(fields[1])
                || !(fields[2].equals("prepared") || fields[2].equals("write-or-readback"))
                || !validContext(fields[1], fields[3])
                || records.putIfAbsent(fields[1], new Incident(id, fields[1], fields[2], fields[3])) != null)
                throw new IOException("Invalid or duplicate settlement incident");
        }
    }

    private static boolean validSubject(String subject) {
        String[] parts = subject.split(" ", -1);
        if (parts.length == 2 && parts[0].equals("box"))
            return UUID.fromString(parts[1]).toString().equals(parts[1]);
        if (parts.length != 5 || !(parts[0].equals("table") || parts[0].equals("barrel"))
            || !parts[1].matches("[a-z0-9_.-]+:[a-z0-9_./-]+")) return false;
        for (int i = 2; i < 5; i++) if (!Integer.toString(Integer.parseInt(parts[i])).equals(parts[i])) return false;
        return true;
    }

    private static boolean validContext(String subject, String context) {
        String[] parts = context.split(" ", -1);
        if (parts.length != 3 || !UUID.fromString(parts[0]).toString().equals(parts[0])
            || !parts[2].matches("[1-8]")) return false;
        if (subject.startsWith("box "))
            return subject.equals("box " + parts[0]) && (parts[1].equals("main") || parts[1].equals("off"));
        return parts[1].equals("inventory") || parts[1].equals("cursor");
    }

    private static String hash(String body) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(body.getBytes(StandardCharsets.UTF_8))); }
        catch (NoSuchAlgorithmException impossible) { throw new AssertionError(impossible); }
    }

    private boolean persist() {
        if (unavailable) return false;
        try {
            if (expected == null) Files.createDirectory(directory);
            requireDirectory();
            if (expected != null && !Arrays.equals(read(), expected)) throw new IOException("Fault snapshot changed externally");
            var body = new StringBuilder(HEADER);
            for (var row : records.values())
                body.append(row.id()).append('\t').append(row.subject()).append('\t').append(row.reason()).append('\t').append(row.context()).append('\n');
            byte[] bytes = (hash(body.toString()) + "\n" + body).getBytes(StandardCharsets.UTF_8);
            if (bytes.length > MAX_BYTES) throw new IOException("Fault snapshot capacity exceeded");
            try (var out = FileChannel.open(temporary(), StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {
                var buffer = ByteBuffer.wrap(bytes);
                while (buffer.hasRemaining()) out.write(buffer);
                out.force(true);
            }
            Files.move(temporary(), snapshot(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            if (!Arrays.equals(read(), bytes)) throw new IOException("Fault snapshot failed readback");
            expected = bytes;
            return true;
        } catch (IOException | RuntimeException e) {
            disable(e);
            return false;
        }
    }

    private void disable(Exception error) {
        unavailable = true;
        LogUtils.getLogger().error("[WeaversJS] Authored settlements paused. Preserve and inspect {}", directory, error);
    }

    /** Only a permission-level-four operator may acknowledge one inactive incident.
     * Inspection and resolution have no inventory or reward side effects. */
    private static void commands(RegisterCommandsEvent event) {
        var root = Commands.m_82127_("weaversjs-settlement").requires(source -> source.m_6761_(4));
        root.then(Commands.m_82127_("list").executes(ctx -> {
            if (current == null || current.unavailable) {
                ctx.getSource().m_81352_(Component.m_237113_("Settlement storage unavailable. Inspect the stopped world and server log."));
                return 0;
            }
            ctx.getSource().m_288197_(() -> Component.m_237113_("Settlement incidents: " + current.records.size()), false);
            for (var row : current.records.values())
                ctx.getSource().m_288197_(() -> Component.m_237113_(row.id() + " " + row.subject() + " " + row.reason() + " " + row.context()), false);
            return current.records.size();
        }));
        root.then(Commands.m_82127_("resolve").then(Commands.m_82129_("incident", StringArgumentType.word()).executes(ctx -> {
            String id = StringArgumentType.getString(ctx, "incident");
            if (current == null || current.unavailable) return 0;
            var found = current.records.values().stream().filter(row -> row.id().toString().equals(id)).findFirst();
            if (found.isEmpty() || current.active.contains(found.get().id())) return 0;
            current.records.remove(found.get().subject());
            if (!current.persist()) return 0;
            LogUtils.getLogger().info("[WeaversJS] Operator reconciled settlement {}", id);
            ctx.getSource().m_288197_(() -> Component.m_237113_("Settlement incident resolved: " + id), true);
            return 1;
        })));
        event.getDispatcher().register(root);
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
