package dev.kumo.weaversjs;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Validates the restart-only file and resolves Forge item tags to exact supported
 * IDs. No mutable ItemStack, config parser, or live tag search is retained.
 */
final class DurabilityRules {
    static final String FILE = "weaversjs-durability.json";
    static final int MAX_CAPACITY = 32767;
    // Protocol 2 sends slots in this exact order. Changing the membership or
    // order requires a new protocol version, even when the JSON format stays stable.
    static final List<ResourceLocation> SUPPORTED = List.of(
        "cap",
        "cotton_cape",
        "cotton_crop_top_long_sleeved",
        "cotton_hoodie",
        "hand_warmers_cotton",
        "hand_warmers_silk",
        "hand_warmers_wool",
        "long_sleeve_cotton",
        "overalls",
        "pants_cotton",
        "pants_jeans",
        "pants_silk",
        "pants_wool",
        "pompon_hat",
        "poncho",
        "shirt_cotton",
        "shirt_silk",
        "silk_cape",
        "sweater_wool",
        "t_shirt",
        "tank_top",
        "thigh_highs_cotton",
        "thigh_highs_silk",
        "thigh_highs_wool",
        "ushanka",
        "wool_cape",
        "wool_hoodie",
        "wool_vest").stream().map(path -> new ResourceLocation("weaversparadise", path)).toList();

    private DurabilityRules() {}

    /** Grade zero is a safe capacity baseline for absent, mistyped and out-of-range grades. */
    record Curve(int base, int perGrade) {
        Curve {
            if (base < 1 || perGrade < 0 || base + 10L * perGrade > MAX_CAPACITY) {
                throw new IllegalArgumentException("capacities at grades 0 through 10 must be in 1..32767");
            }
        }

        int capacity(ItemStack stack) {
            if (perGrade == 0) return base;
            Integer grade = WeaversQuality.read(stack);
            return grade == null || grade < 0 || grade > 10 ? base : base + grade * perGrade;
        }
    }

    /**
     * Read the file once after server tags are initialized and before players are
     * accepted. A missing file is the native baseline. Invalid files abort start
     * instead of running with an unexpected capacity or a partially applied policy.
     */
    static Map<ResourceLocation, Curve> load(Path file) throws IOException {
        if (Files.notExists(file)) return Map.of();
        try (var input = Files.newInputStream(file)) {
            byte[] bytes = input.readNBytes(65537);
            if (bytes.length > 65536) throw new IllegalArgumentException("file exceeds 64 KiB");
            JsonObject root = JsonParser.parseString(new String(bytes, StandardCharsets.UTF_8)).getAsJsonObject();
            if (!root.keySet().equals(Set.of("rules")) || !root.get("rules").isJsonArray()) {
                throw new IllegalArgumentException("expected a root object containing only a rules array");
            }
            var rows = root.getAsJsonArray("rules");
            if (rows.size() > 64) throw new IllegalArgumentException("at most 64 rules are accepted");
            var exact = new HashMap<ResourceLocation, Curve>();
            var tags = new HashMap<ResourceLocation, Curve>();
            for (JsonElement inputRow : rows) {
                JsonObject rule = inputRow.getAsJsonObject();
                boolean item = rule.has("item");
                String key = item ? "item" : "tag";
                if (!rule.has(key) || !rule.has("base") || !Set.of(key, "base", "per_grade").containsAll(rule.keySet())) {
                    throw new IllegalArgumentException("each rule requires one item or tag, base, and optional per_grade");
                }
                var selector = rule.get(key).getAsJsonPrimitive();
                if (!selector.isString() || !selector.getAsString().contains(":")) {
                    throw new IllegalArgumentException("selector IDs must include their namespace");
                }
                ResourceLocation id = new ResourceLocation(selector.getAsString());
                var curve = new Curve(WholeNumber.require(rule.get("base"), 1, "base"),
                    rule.has("per_grade") ? WholeNumber.require(rule.get("per_grade"), 0, "per_grade") : 0);
                if (item && !SUPPORTED.contains(id)) throw new IllegalArgumentException("unsupported garment " + id);
                if ((item ? exact : tags).putIfAbsent(id, curve) != null) {
                    throw new IllegalArgumentException("duplicate " + key + " rule " + id);
                }
            }
            return resolve(exact, tags);
        }
    }

    /**
     * Only method owners in the allowlist can match. Exact rules shadow all tags
     * for that item. Two unshadowed tag rules for one item are an authoring error
     * even when both curves happen to be equal.
     */
    private static Map<ResourceLocation, Curve> resolve(Map<ResourceLocation, Curve> exact,
                                                         Map<ResourceLocation, Curve> tags) {
        var resolved = new HashMap<>(exact);
        var manager = ForgeRegistries.ITEMS.tags();
        for (var entry : tags.entrySet()) {
            var tag = manager.getTag(manager.createTagKey(entry.getKey()));
            boolean supported = false;
            for (ResourceLocation itemId : SUPPORTED) {
                Item item = ForgeRegistries.ITEMS.getValue(itemId);
                if (item == null || !tag.contains(item)) continue;
                supported = true;
                if (!exact.containsKey(itemId) && resolved.putIfAbsent(itemId, entry.getValue()) != null) {
                    throw new IllegalArgumentException("overlapping tag rules for " + itemId);
                }
            }
            if (!supported) throw new IllegalArgumentException("tag selects no supported garments: " + entry.getKey());
        }
        return Map.copyOf(resolved);
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
