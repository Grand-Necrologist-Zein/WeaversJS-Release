package dev.kumo.weaversjs;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.ForgeRegistries;
import xox.labvorty.weaversparadise.init.WeaversParadiseItems;

/** Resolves vessel policy once after Forge binds initial tags. The client receives only the
 * concrete admission sets. Quotes always use the server's immutable rules and physical stacks. */
final class DyeVessels {
    private static final String FILE = "weaversjs-dye-vessels.json";
    private static final int MAX_ITEMS_PER_ROLE = 64;
    private static final Policy NATIVE = new Policy(Map.of(),Map.of());
    private static Policy current = NATIVE;

    private DyeVessels() {}

    enum Role { VESSEL, FRESH_SOURCE }
    enum Destination { INPUT, INVENTORY }

    /** The return template is private to the policy and copied for each detached plan. */
    private record Return(ItemStack template, Destination destination) {}
    record Rule(int count, int batch, Return returned) {
        ItemStack returnCopy() { return returned == null ? ItemStack.f_41583_ : returned.template.m_41777_(); }
        Destination returnDestination() { return returned == null ? Destination.INPUT : returned.destination; }
    }

    private record Policy(Map<Item,Rule> vessels, Map<Item,Rule> freshSources) {
        Map<Item,Rule> rules(Role role) { return role == Role.VESSEL ? vessels : freshSources; }
    }
    private record Entry(DyeCosts.Selector selector, Set<Item> items, Rule rule) {}

    static void start(ServerStartingEvent event) {
        if (!DyeTableSession.enabled(event.getServer())) return;
        try {
            Path file = FMLPaths.CONFIGDIR.get().resolve(FILE);
            if (Files.exists(file)) current = load(file);
        } catch (IOException | RuntimeException problem) {
            throw new IllegalStateException("Invalid " + FILE, problem);
        }
    }

    static void stop() { current = NATIVE; }

    /** A secondary source must be a real dye bottle. Only the fresh branch admits substitutes. */
    static Rule resolve(Role role, ItemStack input) {
        if (input.m_41619_()) return null;
        Item item = input.m_41720_();
        Rule authored = current.rules(role).get(item);
        if (authored != null) return authored;
        if (role == Role.VESSEL) return item == Items.f_42590_ ? new Rule(1,1,null) : null;
        if (item == Items.f_42589_ || secondary(input))
            return new Rule(1,1,new Return(new ItemStack(Items.f_42590_),Destination.INPUT));
        return null;
    }

    static boolean secondary(ItemStack input) { return input.m_150930_(WeaversParadiseItems.BOTTLED_DYE.get()); }

    /** The two native comparisons receive detached sentinels. Native pigment and core reads,
     * physical inputs and the real existing dye bottle are never substituted. */
    static ItemStack sample(int slot, ItemStack input) {
        if (slot == 10 && current.vessels.containsKey(input.m_41720_())) return new ItemStack(Items.f_42590_);
        if (slot == 11 && current.freshSources.containsKey(input.m_41720_())) return new ItemStack(Items.f_42589_);
        return input;
    }

    static Set<Item> admission(Role role) { return current.rules(role).keySet(); }

    static void writeAdmission(FriendlyByteBuf data, Role role) {
        var names = admission(role).stream().map(ForgeRegistries.ITEMS::getKey).sorted().toList();
        data.writeInt(names.size());
        names.forEach(data::m_130085_);
    }

    static Set<Item> readAdmission(FriendlyByteBuf data) {
        int count = data.readInt();
        if (count < 0 || count > MAX_ITEMS_PER_ROLE) throw new IllegalArgumentException("Invalid vessel admission size");
        var items = new HashSet<Item>();
        for (int i=0; i<count; i++) {
            Item item = registered(data.m_130281_());
            if (!items.add(item)) throw new IllegalArgumentException("Duplicate synchronized vessel");
        }
        return Set.copyOf(items);
    }

    /** Stage both roles before publishing one immutable generation. The cap also bounds
     * the worst-case extra bytes sent with a Forge menu open. */
    private static Policy load(Path file) throws IOException {
        byte[] bytes;
        try (var in = Files.newInputStream(file)) { bytes = in.readNBytes(65537); }
        if (bytes.length > 65536) throw new IllegalArgumentException("Vessel file exceeds 64 KiB");
        var vessels = new ArrayList<Entry>();
        var sources = new ArrayList<Entry>();
        try (var json = new JsonReader(new StringReader(new String(bytes, StandardCharsets.UTF_8)))) {
            json.beginArray();
            while (json.hasNext()) {
                if (vessels.size()+sources.size() == 128) throw new IllegalArgumentException("At most 128 vessel rules");
                var row = DyeCosts.readRow(json);
                if (!Set.of("role","item","tag","count","batch","return_item","return_count","return_nbt","return_to").containsAll(row.keySet()))
                    throw new IllegalArgumentException("Unknown vessel rule field");
                var role = switch (string(row,"role")) {
                    case "vessel" -> Role.VESSEL;
                    case "fresh_source" -> Role.FRESH_SOURCE;
                    default -> throw new IllegalArgumentException("Unknown vessel role");
                };
                var selector = DyeCosts.selector(row,false);
                var members = DyeCosts.members(selector,DyeVessels::eligible);
                int count = DyeCosts.amount(row.get("count"),64);
                if (role == Role.VESSEL && row.containsKey("batch"))
                    throw new IllegalArgumentException("Only a fresh_source rule may select a batch");
                int batch = DyeCosts.amount(row.getOrDefault("batch",1),4);
                if (members.stream().anyMatch(item -> count*batch > Math.min(64,new ItemStack(item).m_41741_())))
                    throw new IllegalArgumentException("Vessel cost exceeds item stack capacity for " + selector);
                var returned = parseReturn(row);
                if (returned!=null && returned.destination==Destination.INPUT
                    && returned.template.m_41613_()*batch > Math.min(64,returned.template.m_41741_()))
                    throw new IllegalArgumentException("Batch return exceeds its origin cell");
                var entry = new Entry(selector,members,new Rule(count,batch,returned));
                (role == Role.VESSEL ? vessels : sources).add(entry);
            }
            json.endArray();
            if (json.peek()!=JsonToken.END_DOCUMENT) throw new IllegalArgumentException("Trailing vessel data");
        }
        return new Policy(resolve(vessels),resolve(sources));
    }

    private static Map<Item,Rule> resolve(List<Entry> entries) {
        var selectors = new HashSet<DyeCosts.Selector>();
        var exact = new HashMap<Item,Rule>();
        var result = new HashMap<Item,Rule>();
        for (var entry : entries) {
            if (!selectors.add(entry.selector)) throw new IllegalArgumentException("Duplicate vessel selector " + entry.selector);
            if (entry.selector.kind().equals("item")) exact.put(entry.items.iterator().next(),entry.rule);
        }
        result.putAll(exact);
        for (var entry : entries) {
            for (Item item : entry.items) {
                if (!exact.containsKey(item) && result.putIfAbsent(item,entry.rule)!=null)
                    throw new IllegalArgumentException("Overlapping vessel tags for " + ForgeRegistries.ITEMS.getKey(item));
            }
        }
        if (result.size()>MAX_ITEMS_PER_ROLE) throw new IllegalArgumentException("Too many resolved vessel items");
        return Map.copyOf(result);
    }

    private static Return parseReturn(Map<String,Object> row) {
        if (!row.containsKey("return_item")) {
            if (row.keySet().stream().anyMatch(name -> name.startsWith("return_")))
                throw new IllegalArgumentException("return_item is required with other return fields");
            return null;
        }
        String name = string(row,"return_item");
        var id = ResourceLocation.m_135820_(name);
        if (id==null || !name.equals(id.toString())) throw new IllegalArgumentException("Expected namespaced return item");
        Item item = registered(id);
        int count = DyeCosts.amount(row.get("return_count"),64);
        ItemStack stack = new ItemStack(item,count);
        if (row.containsKey("return_nbt")) {
            String tag = string(row,"return_nbt");
            if (tag.length()>2048) throw new IllegalArgumentException("Return SNBT exceeds 2048 characters");
            try { stack.m_41751_(TagParser.m_129359_(tag)); }
            catch (com.mojang.brigadier.exceptions.CommandSyntaxException invalid) {
                throw new IllegalArgumentException("Invalid return SNBT",invalid);
            }
        }
        if (count>stack.m_41741_()) throw new IllegalArgumentException("Authored return exceeds item stack capacity");
        var destination = switch (string(row,"return_to")) {
            case "input" -> Destination.INPUT;
            case "inventory" -> Destination.INVENTORY;
            default -> throw new IllegalArgumentException("Unknown return destination");
        };
        return new Return(stack,destination);
    }

    private static String string(Map<String,Object> row, String key) {
        if (row.get(key) instanceof String value && !value.isBlank()) return value;
        throw new IllegalArgumentException("Expected a string for " + key);
    }

    private static Item registered(ResourceLocation id) {
        Item item = ForgeRegistries.ITEMS.getValue(id);
        if (item==null || !id.equals(ForgeRegistries.ITEMS.getKey(item)) || !eligible(item))
            throw new IllegalArgumentException("Unsupported vessel item " + id);
        return item;
    }

    private static boolean eligible(Item item) {
        return item != Items.f_41852_ && item != WeaversParadiseItems.BOTTLED_DYE.get()
            && ForgeRegistries.ITEMS.getKey(item).toString().length() <= 128;
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
