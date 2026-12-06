package dev.kumo.weaversjs;

import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.ForgeRegistries;
import xox.labvorty.weaversparadise.init.WeaversParadiseItems;
import xox.labvorty.weaversparadise.items.dye.PigmentItem;

/** A restart-only server palette. Vanilla tag synchronization already supplies the menu admission rule. */
public final class PigmentRules {
    private static final TagKey<Item> CUSTOM = ItemTags.create(ResourceLocation.parse("weaversparadise:custom_dyes"));
    private static final TagKey<Item> VANILLA = ItemTags.create(ResourceLocation.parse("weaversparadise:vanilla_dyes"));
    private static volatile Map<Item,Integer> colors = Map.of();
    private PigmentRules() {}

    static void register() {
        MinecraftForge.EVENT_BUS.addListener(PigmentRules::start);
        MinecraftForge.EVENT_BUS.addListener(PigmentRules::stop);
    }

    /** Publish a complete palette only after validating every entry against the loaded registry. */
    private static void start(ServerStartingEvent event) {
        try { colors = load(FMLPaths.CONFIGDIR.get().resolve("weaversjs-pigments.json")); }
        catch (IOException | RuntimeException error) {
            throw new IllegalStateException("Invalid weaversjs-pigments.json", error);
        }
    }

    private static void stop(ServerStoppedEvent event) { colors = Map.of(); }

    static Map<Item,Integer> load(Path file) throws IOException {
        if (Files.notExists(file)) return Map.of();
        try (var stream = Files.newInputStream(file)) {
            byte[] bytes = stream.readNBytes(65537);
            if (bytes.length > 65536) throw new IllegalArgumentException("Palette exceeds 64 KiB");
            var rows = JsonParser.parseString(new String(bytes, StandardCharsets.UTF_8)).getAsJsonArray();
            if (rows.size() > 256) throw new IllegalArgumentException("At most 256 pigment definitions");
            var exact = new HashMap<Item,Integer>();
            var tags = new java.util.TreeMap<ResourceLocation,Integer>();
            for (var entry : rows) {
                var row = entry.getAsJsonObject();
                String key = row.has("item") ? "item" : "tag";
                if (!row.keySet().equals(Set.of(key,"rgb"))
                        || !row.getAsJsonPrimitive(key).isString() || !row.getAsJsonPrimitive("rgb").isString())
                    throw new IllegalArgumentException("Expected one item or tag and a hex rgb string");
                String raw = row.get(key).getAsString();
                String rgb = row.get("rgb").getAsString();
                var id = ResourceLocation.parse(raw);
                if (!raw.equals(id.toString()) || id.m_135815_().isEmpty() || !rgb.matches("#[0-9a-fA-F]{6}"))
                    throw new IllegalArgumentException("Expected namespaced selector and #RRGGBB");
                int color = Integer.parseInt(rgb.substring(1),16);
                if (key.equals("tag")) {
                    if (tags.putIfAbsent(id,color) != null) throw new IllegalArgumentException("Duplicate pigment tag " + id);
                } else {
                    Item item = ForgeRegistries.ITEMS.getValue(id);
                    if (item == null || !eligible(item) || !id.equals(ForgeRegistries.ITEMS.getKey(item)))
                        throw new IllegalArgumentException("Unsupported pigment item " + id);
                    if (exact.putIfAbsent(item,color) != null) throw new IllegalArgumentException("Duplicate pigment item " + id);
                }
            }
            return resolve(exact,tags);
        }
    }

    /** Protected members of a mixed tag keep the native lookup or the native per-stack pigment color. */
    private static boolean eligible(Item item) {
        return item != Items.f_41852_ && !(item instanceof PigmentItem) && !new ItemStack(item).m_204117_(VANILLA);
    }

    /**
     * Resolve all item rules before expanding Forge's current item tags. An exact exception
     * shadows any number of tags. A second unshadowed match would make file order observable,
     * so reject the whole palette. Later reloads may change native admission but do not
     * rewrite this immutable startup snapshot.
     */
    private static Map<Item,Integer> resolve(Map<Item,Integer> exact, Map<ResourceLocation,Integer> tags) {
        var result = new HashMap<>(exact);
        var manager = ForgeRegistries.ITEMS.tags();
        for (var entry : tags.entrySet()) {
            boolean found = false;
            for (Item item : manager.getTag(manager.createTagKey(entry.getKey()))) {
                if (!eligible(item)) continue;
                found = true;
                if (!exact.containsKey(item) && result.putIfAbsent(item,entry.getValue()) != null)
                    throw new IllegalArgumentException("Overlapping pigment tags for " + ForgeRegistries.ITEMS.getKey(item));
            }
            if (!found) throw new IllegalArgumentException("Pigment tag has no eligible members: " + entry.getKey());
        }
        return Map.copyOf(result);
    }

    /** Substitute a detached native sample only inside the scheduled tick's temporary mixing list. */
    public static ItemStack sample(ItemStack input) {
        Integer rgb = colors.get(input.m_41720_());
        if (rgb == null || !input.m_204117_(CUSTOM) || input.m_204117_(VANILLA)) return input;
        var pigment = new ItemStack(WeaversParadiseItems.PIGMENT.get());
        if (!pigment.m_204117_(CUSTOM) || pigment.m_204117_(VANILLA)) return input;
        var tag = pigment.m_41784_();
        tag.m_128405_("red",rgb >>> 16);
        tag.m_128405_("green",(rgb >>> 8) & 255);
        tag.m_128405_("blue",rgb & 255);
        return pigment;
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
