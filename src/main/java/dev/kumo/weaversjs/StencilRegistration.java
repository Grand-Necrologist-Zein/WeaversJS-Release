package dev.kumo.weaversjs;

import dev.kumo.weaversjs.StencilBuilder.AuthoredStencil;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ForgeRegistries;
import xox.labvorty.weaversparadise.data.texture.StencilRegistry;

/** Converts finished Forge items into native eligibility and supported renderer keys. */
public final class StencilRegistration {
    record Layout(String renderer, String material, int width, int height) {
        Layout(String renderer, String material, int size) { this(renderer, material, size, size); }
    }
    record Key(String renderer, String stencil, String material) {}
    record Masks(ResourceLocation base, ResourceLocation overlay, int width, int height) {}

    // Only these native 1.6.4.1 lookup keys are meaningful. The empty selector belongs
    // exclusively to the original three-argument builder for single-association garments.
    private static final Map<String,Map<String,Layout>> LAYOUTS = Map.ofEntries(
        Map.entry("weaversparadise:cap", Map.of("", new Layout("cap", "jeans", 64))),
        Map.entry("weaversparadise:choker", Map.of("primary", new Layout("choker", "pri", 32), "secondary", new Layout("choker", "sec", 32))),
        Map.entry("weaversparadise:cotton_cape", Map.of("", new Layout("cape", "cotton", 64, 32))),
        Map.entry("weaversparadise:cotton_crop_top_long_sleeved", Map.of("regular", new Layout("crop_top_long_sleeved", "cotton", 32), "sagging", new Layout("crop_top_long_sleeved_sag", "cotton", 32))),
        Map.entry("weaversparadise:cotton_hoodie", Map.of("regular", new Layout("hoodie", "cotton", 32), "sagging", new Layout("hoodie_sag", "cotton", 32))),
        Map.entry("weaversparadise:hand_warmers_cotton", Map.of("", new Layout("hand_warmers", "cotton", 16))),
        Map.entry("weaversparadise:hand_warmers_silk", Map.of("", new Layout("hand_warmers", "silk", 16))),
        Map.entry("weaversparadise:hand_warmers_wool", Map.of("", new Layout("hand_warmers", "wool", 16))),
        Map.entry("weaversparadise:long_sleeve_cotton", Map.of("", new Layout("pullover", "cotton", 32))),
        Map.entry("weaversparadise:overalls", Map.of("", new Layout("overalls", "cotton", 32))),
        Map.entry("weaversparadise:pants_cotton", Map.of("", new Layout("pants", "cotton", 32))),
        Map.entry("weaversparadise:pants_jeans", Map.of("", new Layout("pants", "jeans", 32))),
        Map.entry("weaversparadise:pants_silk", Map.of("", new Layout("pants", "silk", 32))),
        Map.entry("weaversparadise:pants_wool", Map.of("", new Layout("pants", "wool", 32))),
        Map.entry("weaversparadise:pompon_hat", Map.of("", new Layout("pompon_hat", "cotton", 64))),
        Map.entry("weaversparadise:poncho", Map.of("", new Layout("poncho", "cotton", 32))),
        Map.entry("weaversparadise:shirt_cotton", Map.of("closed", new Layout("shirt", "cotton", 32), "open", new Layout("shirt_open", "cotton", 32))),
        Map.entry("weaversparadise:shirt_silk", Map.of("closed", new Layout("shirt", "silk", 32), "open", new Layout("shirt_open", "silk", 32))),
        Map.entry("weaversparadise:silk_cape", Map.of("", new Layout("cape", "silk", 64, 32))),
        Map.entry("weaversparadise:sweater_wool", Map.of("", new Layout("pullover", "wool", 32))),
        Map.entry("weaversparadise:t_shirt", Map.of("", new Layout("tops", "cotton", 32))),
        Map.entry("weaversparadise:tank_top", Map.of("", new Layout("tops", "silk", 32))),
        Map.entry("weaversparadise:thigh_highs_cotton", Map.of("", new Layout("thigh_highs", "cotton", 16))),
        Map.entry("weaversparadise:thigh_highs_silk", Map.of("", new Layout("thigh_highs", "silk", 16))),
        Map.entry("weaversparadise:thigh_highs_wool", Map.of("", new Layout("thigh_highs", "wool", 16))),
        Map.entry("weaversparadise:ushanka", Map.of("primary", new Layout("ushanka", "pri", 64), "secondary", new Layout("ushanka", "sec", 64))),
        Map.entry("weaversparadise:wool_cape", Map.of("", new Layout("cape", "wool", 64, 32))),
        Map.entry("weaversparadise:wool_hoodie", Map.of("regular", new Layout("hoodie", "wool", 32), "sagging", new Layout("hoodie_sag", "wool", 32))),
        Map.entry("weaversparadise:wool_vest", Map.of("", new Layout("tops", "wool", 32)))
    );
    private static volatile Map<Key,Masks> textures = Map.of();

    private StencilRegistration() {}

    /** Runs on Forge's common setup work queue after the item registry is populated. */
    static String register() {
        var records = new java.util.TreeSet<String>();
        var entries = new HashMap<Key,Masks>();
        var eligibility = new HashMap<String,HashSet<Item>>();
        for (Item item : ForgeRegistries.ITEMS.getValues()) {
            if (!(item instanceof AuthoredStencil stencil)) continue;
            if (eligibility.size() >= 64 || eligibility.containsKey(stencil.key)
                    || !StencilRegistry.getStencilsForType(stencil.key).isEmpty())
                throw new IllegalArgumentException("Duplicate native stencil identity or 64-entry limit: " + stencil.key);
            var applicable = new HashSet<Item>();
            eligibility.put(stencil.key, applicable);
            var selected = new HashMap<String,HashSet<String>>();
            for (var target : stencil.targets) {
                var id = namespaced(target.garmentId());
                var variants = LAYOUTS.get(id.toString());
                Item garment = ForgeRegistries.ITEMS.getValue(id);
                if (variants == null || garment == null || !id.equals(ForgeRegistries.ITEMS.getKey(garment)))
                    throw new IllegalArgumentException("Unsupported stencil garment " + id + " for " + stencil.key);
                var layout = variants.get(target.variant());
                if (layout == null)
                    throw new IllegalArgumentException("Unsupported stencil variant for " + id + ": " + target.variant());
                if (!selected.computeIfAbsent(id.toString(), ignored -> new HashSet<>()).add(target.variant()))
                    throw new IllegalArgumentException("Duplicate stencil garment association for " + id + ": " + target.variant());
                applicable.add(garment);
                var key = new Key(layout.renderer(), stencil.key, layout.material());
                var masks = new Masks(png(target.base()), png(target.overlay()), layout.width(), layout.height());
                // The persistent stencil identity, native admission and renderer association
                // must agree. The bytes supplied by an optional texture pack remain local.
                records.add(String.join("\t", ForgeRegistries.ITEMS.getKey(item).toString(), stencil.key,
                    id.toString(), target.variant(), layout.renderer(), layout.material(),
                    Integer.toString(layout.width()), Integer.toString(layout.height()),
                    masks.base().toString(), masks.overlay().toString()));
                if (masks.base().equals(masks.overlay()) || entries.putIfAbsent(key, masks) != null)
                    throw new IllegalArgumentException("Expected two distinct masks and one renderer association for " + key);
            }
            // Eligibility is item-wide. A partial pair would admit a paid garment whose other
            // native shape or side has no author-defined presentation.
            selected.forEach((id, variants) -> {
                if (!variants.equals(LAYOUTS.get(id).keySet()))
                    throw new IllegalArgumentException("Incomplete stencil variants for " + id);
            });
        }
        // Validate the entire common collection before writing to the native append-only list.
        eligibility.forEach((id, items) -> items.stream()
            .sorted(java.util.Comparator.comparing(item -> ForgeRegistries.ITEMS.getKey(item).toString()))
            .forEach(item -> StencilRegistry.registerStencil(id, item)));
        textures = Map.copyOf(entries);
        var canonical = new StringBuilder("weaversjs-stencil-associations-v1\n");
        records.forEach(row -> canonical.append(row).append('\n'));
        return SharedDefinitions.digest(canonical.toString());
    }

    static Map<Key,Masks> textures() { return textures; }

    /** Count associations independently from the number of eligible items. */
    static int targetLimit() { return LAYOUTS.values().stream().mapToInt(Map::size).sum(); }

    /** Require canonical IDs so script spelling and saved identity cannot disagree. */
    private static ResourceLocation namespaced(String raw) {
        var id = raw == null ? null : ResourceLocation.m_135820_(raw);
        if (id == null || !id.toString().equals(raw) || id.m_135815_().isBlank())
            throw new IllegalArgumentException("Expected a namespaced resource location: " + raw);
        return id;
    }

    private static ResourceLocation png(String raw) {
        var id = namespaced(raw);
        if (!id.m_135815_().startsWith("textures/") || !id.m_135815_().endsWith(".png"))
            throw new IllegalArgumentException("Expected a textures/...png resource: " + raw);
        return id;
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
