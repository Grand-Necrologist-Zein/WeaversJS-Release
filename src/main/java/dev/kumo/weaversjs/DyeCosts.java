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
import java.util.function.Predicate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.ForgeRegistries;
import xox.labvorty.weaversparadise.items.clothing.defined.DoubleSidedClothingItem;
import xox.labvorty.weaversparadise.items.clothing.defined.SingleSidedClothingItem;

/** Prices are resolved against the initial Forge item registry and tags. Runtime claims
 * only look up immutable tables. Live tag admission still belongs to the native menus. */
final class DyeCosts {
    private static final String FILE = "weaversjs-dye-costs.json";
    private static final Set<String> SECTIONS = Set.of("pigments", "charges", "garments");
    private static final List<String> SINGLE = List.of("base", "stencil");
    private static final List<String> DOUBLE = List.of("left_base", "left_stencil", "right_base", "right_stencil");
    private static final Snapshot NATIVE = new Snapshot(Map.of(), Map.of(), Map.of());
    private static Snapshot current = NATIVE;

    private DyeCosts() {}

    private record Snapshot(Map<Item,Integer> pigments, Map<ChargeKey,Integer> charges, Map<Item,Boolean> garments) {}
    private record ChargeKey(Item garment, String region, String dye) {}
    record Selector(String kind, ResourceLocation id) {
        int priority() { return kind.equals("item") ? 2 : kind.equals("tag") ? 1 : 0; }
    }
    private record ChargeRule(Selector selector, String dye, int cost) {
        int priority() { return 2 * selector.priority() + (dye.isEmpty() ? 0 : 1); }
    }

    /** ServerStarting follows initial tag binding. Read and resolve once for the selected modes. */
    static void start(ServerStartingEvent event) {
        boolean table = DyeTableSession.enabled(event.getServer());
        boolean barrel = DyeTableSession.barrelEnabled(event.getServer());
        if (!table && !barrel) return;
        try {
            Path file = FMLPaths.CONFIGDIR.get().resolve(FILE);
            if (Files.notExists(file)) return;
            var rows = read(file);
            current = new Snapshot(
                table ? itemRules(rows.getOrDefault("pigments", List.of()), "count", DyeCosts::admitsPigment, v -> amount(v, 64)) : Map.of(),
                barrel ? chargeRules(rows.getOrDefault("charges", List.of())) : Map.of(),
                barrel ? itemRules(rows.getOrDefault("garments", List.of()), "allow", DyeCosts::garment, DyeCosts::allow) : Map.of());
        } catch (IOException | RuntimeException problem) {
            throw new IllegalStateException("Invalid " + FILE, problem);
        }
    }

    static void stop() { current = NATIVE; }
    static int pigment(Item item) { return current.pigments.getOrDefault(item, 1); }
    static boolean allows(Item item) { return current.garments.getOrDefault(item, true); }

    /** A blank compiled dye key is the fallback for other registered effects. */
    static int charge(Item garment, String region, String dye) {
        Integer exact = current.charges.get(new ChargeKey(garment, region, dye));
        return exact != null ? exact : current.charges.getOrDefault(new ChargeKey(garment, region, ""), 1);
    }

    /** Preserve number/boolean token types and detect repeated fields before a JSON object
     * can discard them. This schema has only sections, arrays, flat records and scalars. */
    private static Map<String,List<Map<String,Object>>> read(Path file) throws IOException {
        byte[] bytes;
        try (var input = Files.newInputStream(file)) { bytes = input.readNBytes(65537); }
        if (bytes.length > 65536) throw new IllegalArgumentException("Cost file exceeds 64 KiB");
        var result = new HashMap<String,List<Map<String,Object>>>();
        try (var json = new JsonReader(new StringReader(new String(bytes, StandardCharsets.UTF_8)))) {
            json.beginObject();
            while (json.hasNext()) {
                String section = json.nextName();
                if (!SECTIONS.contains(section) || result.containsKey(section))
                    throw new IllegalArgumentException("Unknown or duplicate section " + section);
                var rows = new ArrayList<Map<String,Object>>();
                json.beginArray();
                while (json.hasNext()) {
                    if (rows.size() == 128) throw new IllegalArgumentException("At most 128 rules in " + section);
                    rows.add(readRow(json));
                }
                json.endArray();
                result.put(section, rows);
            }
            json.endObject();
            if (json.peek() != JsonToken.END_DOCUMENT) throw new IllegalArgumentException("Unexpected trailing pricing data");
        }
        return result;
    }

    /** Read one strict flat authored rule. Keeping the parser shared makes duplicate
     * properties and JSON scalar types behave the same across the economic policies. */
    static Map<String,Object> readRow(JsonReader json) throws IOException {
        var row = new HashMap<String,Object>();
        json.beginObject();
        while (json.hasNext()) {
            String name = json.nextName();
            Object value = switch (json.peek()) {
                case STRING -> json.nextString();
                case BOOLEAN -> json.nextBoolean();
                case NUMBER -> amountToken(json.nextString());
                default -> throw new IllegalArgumentException("Expected scalar for " + name);
            };
            if (row.putIfAbsent(name,value) != null) throw new IllegalArgumentException("Duplicate field " + name);
        }
        json.endObject();
        return row;
    }

    private static int amountToken(String raw) {
        if (!raw.matches("[1-9][0-9]{0,1}")) throw new IllegalArgumentException("Expected a positive integer price");
        return Integer.parseInt(raw);
    }
    static int amount(Object value, int max) {
        if (value instanceof Integer count && count <= max) return count;
        throw new IllegalArgumentException("Expected an integer cost from 1 to " + max);
    }
    private static boolean allow(Object value) {
        if (value instanceof Boolean flag) return flag;
        throw new IllegalArgumentException("Expected a boolean allow field");
    }

    static Selector selector(Map<String,Object> row, boolean optional) {
        boolean item = row.containsKey("item"), tag = row.containsKey("tag");
        if (item && tag || !optional && !item && !tag)
            throw new IllegalArgumentException("Choose one item or tag selector");
        if (!item && !tag) return new Selector("all", null);
        String kind = item ? "item" : "tag";
        Object raw = row.get(kind);
        if (!(raw instanceof String name)) throw new IllegalArgumentException("Expected a namespaced " + kind);
        var id = ResourceLocation.m_135820_(name);
        if (id == null || !name.equals(id.toString()) || id.m_135815_().isEmpty())
            throw new IllegalArgumentException("Expected a canonical namespaced selector: " + name);
        return new Selector(kind, id);
    }

    static Set<Item> members(Selector selector, Predicate<Item> admits) {
        var registry = ForgeRegistries.ITEMS;
        var result = new HashSet<Item>();
        switch (selector.kind) {
            case "item" -> {
                Item item = registry.getValue(selector.id);
                if (item != null && selector.id.equals(registry.getKey(item)) && admits.test(item)) result.add(item);
            }
            case "tag" -> {
                var tags = registry.tags();
                for (Item item : tags.getTag(tags.createTagKey(selector.id)))
                    if (admits.test(item)) result.add(item);
            }
            default -> registry.getValues().stream().filter(admits).forEach(result::add);
        }
        if (result.isEmpty()) throw new IllegalArgumentException("No supported members for " + selector);
        return result;
    }

    private static boolean admitsPigment(Item item) {
        var stack = new ItemStack(item);
        return stack.m_204117_(ItemTags.create(ResourceLocation.parse("weaversparadise:vanilla_dyes")))
            || stack.m_204117_(ItemTags.create(ResourceLocation.parse("weaversparadise:custom_dyes")));
    }

    private static boolean garment(Item item) {
        var id = ForgeRegistries.ITEMS.getKey(item);
        return id != null && id.m_135827_().equals("weaversparadise")
            && (item instanceof SingleSidedClothingItem || item instanceof DoubleSidedClothingItem);
    }

    /** Resolve exact items before tags so author ordering has no effect on overlap. */
    private static <T> Map<Item,T> itemRules(List<Map<String,Object>> rows, String field,
            Predicate<Item> admits, java.util.function.Function<Object,T> parse) {
        var exact = new HashMap<Item,T>();
        var tags = new HashMap<Selector,T>();
        for (var row : rows) {
            var selector = selector(row, false);
            if (!row.keySet().equals(Set.of(selector.kind,field)))
                throw new IllegalArgumentException("Expected selector and " + field);
            T value = parse.apply(row.get(field));
            if (selector.kind.equals("tag")) {
                if (tags.putIfAbsent(selector,value) != null) throw new IllegalArgumentException("Duplicate " + selector);
            } else {
                Item item = members(selector, admits).iterator().next();
                if (exact.putIfAbsent(item,value) != null) throw new IllegalArgumentException("Duplicate " + selector);
            }
        }
        var result = new HashMap<>(exact);
        for (var tag : tags.entrySet())
            for (Item item : members(tag.getKey(), admits))
                if (!exact.containsKey(item) && result.putIfAbsent(item,tag.getValue()) != null)
                    throw new IllegalArgumentException("Overlapping " + field + " tags for " + ForgeRegistries.ITEMS.getKey(item));
        return Map.copyOf(result);
    }

    /** Build each applicable garment/region once. Resolve named dyes and a fallback
     * separately. A conflict matters only if two rules tie for the actual winning rank. */
    private static Map<ChargeKey,Integer> chargeRules(List<Map<String,Object>> rows) {
        var groups = new HashMap<ChargeKey,List<ChargeRule>>();
        var selectors = new HashSet<List<Object>>();
        for (var row : rows) {
            var selector = selector(row,true);
            var region = row.get("region");
            if (!(region instanceof String name) || (!SINGLE.contains(name) && !DOUBLE.contains(name))
                || !Set.of("region","cost","dye","item","tag").containsAll(row.keySet()))
                throw new IllegalArgumentException("Expected a known region, charge cost and optional item/tag and dye");
            Object effect = row.getOrDefault("dye", "");
            if (!(effect instanceof String dye) || row.containsKey("dye") && !DyeEffects.supports(dye))
                throw new IllegalArgumentException("Unknown dye identity " + effect);
            if (!selectors.add(List.of(selector,name,dye))) throw new IllegalArgumentException("Duplicate charge selector");
            var items = members(selector, item -> garment(item) &&
                (item instanceof DoubleSidedClothingItem ? DOUBLE : SINGLE).contains(name));
            var rule = new ChargeRule(selector,dye,amount(row.get("cost"),10));
            for (Item item : items)
                groups.computeIfAbsent(new ChargeKey(item,name,""), key -> new ArrayList<>()).add(rule);
        }
        var result = new HashMap<ChargeKey,Integer>();
        for (var group : groups.entrySet()) {
            var dyes = new HashSet<String>();
            dyes.add("");
            for (var rule : group.getValue()) dyes.add(rule.dye);
            for (String dye : dyes) {
                ChargeRule winner = null;
                boolean tied = false;
                for (var rule : group.getValue()) {
                    if (!rule.dye.isEmpty() && !rule.dye.equals(dye)) continue;
                    if (winner == null || rule.priority() > winner.priority()) {
                        winner = rule;
                        tied = false;
                    } else if (rule.priority() == winner.priority()) tied = true;
                }
                var key = new ChargeKey(group.getKey().garment,group.getKey().region,dye);
                if (tied) throw new IllegalArgumentException("Overlapping charge rules for " + key);
                if (winner != null) result.put(key,winner.cost);
            }
        }
        return Map.copyOf(result);
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
