package dev.kumo.weaversjs;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.Deserializers;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Reads one private, context-free table per effective data-pack generation. A positive
 * grammar bounds the work before Minecraft compiles the table. Raw generation keeps
 * chest acquisition modifiers and table-replacement listeners outside internal selection.
 */
final class ArmorBoxTable {
    static final ResourceLocation RESOURCE = new ResourceLocation("weaversjs", "armor_lootbox/contents.json");
    private static ResourceManager generation;
    private static LootTable table;
    private static int reservedSlots;

    /** A failed definition stays disabled for this generation. An opted-in box can never
     * fall through to the native catalogue as a side effect of a missing or bad file. */
    static LootTable current(MinecraftServer server) {
        var resources = server.m_177941_();
        if (generation == resources) return table;
        generation = resources;
        table = null;
        try (var input = resources.m_213713_(RESOURCE).orElseThrow().m_215507_()) {
            var bytes = input.readNBytes(32769);
            require(bytes.length <= 32768, "table exceeds 32 KiB");
            var json = JsonParser.parseString(new String(bytes, StandardCharsets.UTF_8)).getAsJsonObject();
            table = parse(json);
            // A legal direct item entry emits at most one already-legal stack per roll.
            // Conditions can remove outputs. No admitted function creates another stack.
            reservedSlots = 0;
            for (var pool : json.getAsJsonArray("pools"))
                reservedSlots += pool.getAsJsonObject().get("rolls").getAsInt();
        } catch (Exception invalid) {
            LogUtils.getLogger().warn("[WeaversJS] Armor lootbox definition rejected at {}: {}", RESOURCE, invalid.toString());
        }
        return table;
    }

    static void clear() { generation = null; table = null; reservedSlots = 0; }

    /** Reserve one empty ordinary cell per possible draw before consulting the RNG.
     * Ignore partial merges and the held cell here. Real delivery may still merge. */
    static boolean hasRoom(LootTable definition, List<ItemStack> cells, int heldSlot) {
        if (definition != table || reservedSlots < 1 || cells.size() != 36) return false;
        int empty = 0;
        for (int i = 0; i < cells.size(); i++)
            if (i != heldSlot && cells.get(i).m_41619_()) empty++;
        return empty >= reservedSlots;
    }

    /** Validate costs as well as syntax. Recursive entries, reference functions, arbitrary
     * providers and context-dependent conditions would invalidate the work bound. */
    static LootTable parse(JsonObject root) {
        fields(root, "type", "pools");
        require("minecraft:empty".equals(string(root,"type")), "expected minecraft:empty context");
        for (var poolValue : array(root,"pools",1,4)) {
            var pool = poolValue.getAsJsonObject();
            fields(pool,"rolls","entries","conditions");
            integer(pool,"rolls",1,2);
            conditions(pool);
            for (var entryValue : array(pool,"entries",1,16)) {
                var entry = entryValue.getAsJsonObject();
                fields(entry,"type","name","weight","conditions","functions");
                require("minecraft:item".equals(string(entry,"type")), "expected direct item entry");
                var id = new ResourceLocation(string(entry,"name"));
                require(ForgeRegistries.ITEMS.containsKey(id) && ForgeRegistries.ITEMS.getValue(id) != Items.f_41852_, "unknown or empty item " + id);
                if (entry.has("weight")) integer(entry,"weight",1,10000);
                conditions(entry);
                if (entry.has("functions")) for (var value : array(entry,"functions",0,4)) function(value.getAsJsonObject());
            }
        }
        // Forge establishes a scoped parser context for pool names. The custom-data flag
        // also skips global table replacement events and freezes the validated result.
        return net.minecraftforge.common.ForgeHooks.loadLootTable(Deserializers.m_78800_().create(),RESOURCE,root,true);
    }

    private static void function(JsonObject f) {
        switch (string(f,"function")) {
            case "minecraft:set_count" -> { fields(f,"function","count"); integer(f,"count",1,64); }
            case "minecraft:set_nbt" -> {
                fields(f,"function","tag");
                String tag = string(f,"tag");
                require(tag.length() <= 2048, "metadata exceeds 2048 characters");
                try { net.minecraft.nbt.TagParser.m_129359_(tag); }
                catch (com.mojang.brigadier.exceptions.CommandSyntaxException error) { throw new IllegalArgumentException("invalid SNBT",error); }
            }
            case "minecraft:set_enchantments" -> {
                fields(f,"function","enchantments");
                var spells = f.getAsJsonObject("enchantments");
                require(spells.size() >= 1 && spells.size() <= 8, "expected 1..8 registered enchantments");
                for (String key : spells.keySet()) {
                    var effect = ForgeRegistries.ENCHANTMENTS.getValue(new ResourceLocation(key));
                    require(effect != null, "unknown enchantment " + key);
                    integer(spells,key,1,effect.m_6586_());
                }
            }
            default -> throw new IllegalArgumentException("unsupported reward function");
        }
    }

    private static void conditions(JsonObject owner) {
        if (!owner.has("conditions")) return;
        for (var value : array(owner,"conditions",0,2)) {
            var c = value.getAsJsonObject();
            fields(c,"condition","chance");
            require("minecraft:random_chance".equals(string(c,"condition")), "unsupported condition");
            var chance = c.getAsJsonPrimitive("chance");
            require(chance.isNumber() && chance.getAsDouble() >= 0 && chance.getAsDouble() <= 1,"chance outside 0..1");
        }
    }

    /** The raw consumer sees the original counts before vanilla stack splitting.
     * Check stack legality after functions, including stack-specific capacity. */
    static List<ItemStack> roll(LootTable definition, ServerLevel level) {
        var rewards = new ArrayList<ItemStack>();
        var params = new LootParams.Builder(level).m_287235_(definition.m_79122_());
        definition.m_287190_(params, stack -> {
            require(!stack.m_41619_() && stack.m_41613_() <= Math.min(64,stack.m_41741_()), "illegal reward stack");
            require(rewards.size() < 8,"too many reward stacks");
            rewards.add(stack.m_41777_());
        });
        require(rewards.stream().mapToInt(ItemStack::m_41613_).sum() <= 128,"reward exceeds 128 items");
        return List.copyOf(rewards);
    }

    private static void fields(JsonObject object,String... allowed) {
        require(Set.of(allowed).containsAll(object.keySet()), "unsupported field in " + object.keySet());
    }
    private static String string(JsonObject object,String name) {
        var v=object.getAsJsonPrimitive(name);
        require(v != null && v.isString(),"expected string " + name);
        return v.getAsString();
    }
    private static void integer(JsonObject object,String name,int min,int max) {
        require(WholeNumber.require(object.get(name),min,name) <= max,name + " exceeds " + max);
    }
    private static JsonArray array(JsonObject object,String name,int min,int max) {
        var a=object.getAsJsonArray(name);
        require(a != null && a.size() >= min && a.size() <= max,"invalid array length for " + name);
        return a;
    }
    private static void require(boolean valid,String message) {
        if (!valid) throw new IllegalArgumentException(message);
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
