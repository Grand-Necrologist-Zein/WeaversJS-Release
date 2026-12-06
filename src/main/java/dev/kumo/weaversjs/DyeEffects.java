package dev.kumo.weaversjs;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.ForgeRegistries;
import xox.labvorty.weaversparadise.init.WeaversParadiseItems;

/** Restart-only descriptors shared by JSON recipe loading, detached writes and the physical client. */
final class DyeEffects {
    static final int MAX_ID_LENGTH = 64;
    private static final Set<String> FIELDS =
        Set.of("id", "translation", "icon", "swatch_color", "garment_color", "render", "packed_light");
    private static final Set<String> RESERVED = Set.of("minecraft", "weaversparadise", "weaversjs");
    private static volatile Map<String,Definition> definitions = Map.of();

    private DyeEffects() {}

    enum Color {
        PRIMARY, SECONDARY, PING_PONG
    }

    record Definition(String id, String translation, ResourceLocation iconId, Item icon, Color swatch,
            Color garment, boolean storedLight, int periodTicks) {}

    /** Validate after Forge's item registry is populated, before any world recipe can use the definitions. */
    static String load() {
        Path file = FMLPaths.CONFIGDIR.get().resolve("weaversjs-dye-effects.json");
        try {
            var next = Files.notExists(file) ? new TreeMap<String,Definition>() : parse(file);
            // Static-only files keep the legacy v1 fingerprint, including the empty set.
            int version = next.values().stream().anyMatch(e -> e.periodTicks() != 0) ? 2 : 1;
            var digest = SharedDefinitions.digest(canonical(next, version));
            definitions = Map.copyOf(next);
            LogUtils.getLogger().info("[WeaversJS] Dye effect definitions v{} count {} sha256 {}", version, next.size(), digest);
            return digest;
        } catch (IOException | RuntimeException problem) {
            throw new IllegalStateException("Invalid weaversjs-dye-effects.json", problem);
        }
    }

    static boolean supports(String name) {
        return name != null && (NativeDyeTypes.supports(name) || definitions.containsKey(name));
    }

    static Map<String,Definition> definitions() { return definitions; }

    /** Strict streaming JSON keeps duplicate properties visible and caps file and row sizes. */
    private static TreeMap<String,Definition> parse(Path file) throws IOException {
        byte[] bytes;
        try (var in = Files.newInputStream(file)) { bytes = in.readNBytes(32769); }
        if (bytes.length > 32768) throw new IllegalArgumentException("Dye effect definitions exceed 32 KiB");
        var effects = new TreeMap<String,Definition>();
        try (var reader = new JsonReader(new StringReader(new String(bytes, StandardCharsets.UTF_8)))) {
            reader.beginArray();
            while (reader.hasNext()) {
                if (effects.size() == 64) throw new IllegalArgumentException("At most 64 dye effect definitions");
                var fields = new HashMap<String,String>();
                int periodTicks = 0;
                reader.beginObject();
                while (reader.hasNext()) {
                    String field = reader.nextName();
                    if (field.equals("period_ticks")) {
                        if (periodTicks != 0 || reader.peek() != JsonToken.NUMBER)
                            throw new IllegalArgumentException("Expected one integer period_ticks");
                        String raw = reader.nextString();
                        if (!raw.matches("[0-9]{2,5}"))
                            throw new IllegalArgumentException("Expected an even period_ticks from 20 through 24000");
                        periodTicks = Integer.parseInt(raw);
                        if (periodTicks < 20 || periodTicks > 24000 || periodTicks % 2 != 0)
                            throw new IllegalArgumentException("Expected an even period_ticks from 20 through 24000");
                        continue;
                    }
                    if (!FIELDS.contains(field) || fields.containsKey(field) || reader.peek() != JsonToken.STRING)
                        throw new IllegalArgumentException("Unknown, duplicate or nonstring dye effect field " + field);
                    fields.put(field, reader.nextString());
                }
                reader.endObject();
                if (!fields.keySet().equals(FIELDS)) throw new IllegalArgumentException("Incomplete dye effect definition");
                var effect = definition(fields, periodTicks);
                if (effects.putIfAbsent(effect.id(), effect) != null)
                    throw new IllegalArgumentException("Duplicate dye effect " + effect.id());
            }
            reader.endArray();
            if (reader.peek() != JsonToken.END_DOCUMENT) throw new IllegalArgumentException("Trailing dye effect data");
        }
        return effects;
    }

    /** Bind a canonical ID to a safe existing icon and finite rendering choices. */
    private static Definition definition(Map<String,String> fields, int periodTicks) {
        String name = fields.get("id");
        if (NativeDyeTypes.supports(name)) throw new IllegalArgumentException("Native dye effect " + name + " is reserved");
        var id = location(name);
        if (name.length() > MAX_ID_LENGTH || RESERVED.contains(id.m_135827_()))
            throw new IllegalArgumentException("Reserved namespace or dye effect ID longer than 64 characters: " + name);
        String translation = fields.get("translation");
        if (!translation.matches("[a-z0-9_][a-z0-9_.-]{2,95}"))
            throw new IllegalArgumentException("Invalid translation key for dye effect " + name);
        var iconId = location(fields.get("icon"));
        var icon = ForgeRegistries.ITEMS.getValue(iconId);
        // A bottle or core can invoke the effect icon during native Shift presentation.
        if (icon == null || icon == Items.f_41852_ || !iconId.equals(ForgeRegistries.ITEMS.getKey(icon))
                || icon == WeaversParadiseItems.BOTTLED_DYE.get() || icon == WeaversParadiseItems.DYE_CORE.get())
            throw new IllegalArgumentException("Unsupported dye effect icon " + iconId);
        if (!fields.get("render").equals("entity_translucent"))
            throw new IllegalArgumentException("Unsupported dye render primitive for " + name);
        boolean stored = switch (fields.get("packed_light")) {
            case "ambient" -> false;
            case "stored" -> true;
            default -> throw new IllegalArgumentException("Unsupported packed light for " + name);
        };
        var swatch = color(fields.get("swatch_color"));
        var garment = color(fields.get("garment_color"));
        if ((swatch == Color.PING_PONG || garment == Color.PING_PONG) != (periodTicks != 0))
            throw new IllegalArgumentException("period_ticks is required only for ping_pong selectors");
        return new Definition(name, translation, iconId, icon, swatch, garment, stored, periodTicks);
    }

    private static Color color(String value) {
        return switch (value) {
            case "primary" -> Color.PRIMARY;
            case "secondary" -> Color.SECONDARY;
            case "ping_pong" -> Color.PING_PONG;
            default -> throw new IllegalArgumentException("Unsupported dye color selector " + value);
        };
    }

    private static ResourceLocation location(String name) {
        ResourceLocation id = ResourceLocation.m_135820_(name);
        if (id == null || !name.equals(id.toString()) || id.m_135815_().isEmpty())
            throw new IllegalArgumentException("Expected a canonical namespaced location: " + name);
        return id;
    }

    /** Canonical tab-separated records make order and JSON whitespace immaterial to the compatibility pin. */
    private static String canonical(TreeMap<String,Definition> effects, int version) {
        var out = new StringBuilder("weaversjs-dye-effects-v").append(version).append('\n');
        for (var e : effects.values()) {
            out.append(String.join("\t", e.id(), e.translation(), e.iconId().toString(),
                e.swatch().name(), e.garment().name(), "entity_translucent", e.storedLight() ? "stored" : "ambient"));
            if (version == 2) out.append('\t').append(e.periodTicks());
            out.append('\n');
        }
        return out.toString();
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
