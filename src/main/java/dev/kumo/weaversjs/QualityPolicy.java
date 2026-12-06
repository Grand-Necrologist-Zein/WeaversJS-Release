package dev.kumo.weaversjs;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.recipe.RecipeJS;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.util.JsonIO;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;

/** Data-only rule shared by KubeJS authoring, datapack parsing and the recipe sync packet. */
record QualityPolicy(Mode mode, int grade, QualityInheritance inheritance) {
    // These ordinals are part of the recipe packet. Append new encodings so the
    // three existing forms keep their wire representation and packet lengths.
    enum Mode { INHERIT, REMOVE, FIXED, CONFIGURED_INHERIT }

    /** The typed component rejects bad rules when the pack author submits a recipe. */
    static final RecipeComponent<JsonObject> COMPONENT = new RecipeComponent<>() {
        @Override public Class<?> componentClass() { return JsonObject.class; }
        @Override public JsonObject read(RecipeJS recipe, Object value) {
            return parse(JsonIO.of(value)).toJson();
        }
        @Override public JsonElement write(RecipeJS recipe, JsonObject value) {
            return value.deepCopy();
        }
    };

    /** Allow exactly the documented keys so a typo cannot turn into a different policy. */
    static QualityPolicy parse(JsonElement value) {
        if (value == null || !value.isJsonObject()) {
            throw new IllegalArgumentException("quality_policy requires an object with a mode");
        }
        var rule = value.getAsJsonObject();
        var kind = rule.get("mode");
        if (kind == null || !kind.isJsonPrimitive() || !kind.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException("quality_policy.mode requires a string");
        }
        return switch (kind.getAsString()) {
            case "inherit" -> {
                QualityInheritance inheritance = QualityInheritance.parse(rule);
                Mode encoding = inheritance.equals(QualityInheritance.DEFAULT) ? Mode.INHERIT : Mode.CONFIGURED_INHERIT;
                yield new QualityPolicy(encoding, 0, inheritance);
            }
            case "remove" -> {
                if (rule.size() != 1) throw new IllegalArgumentException("remove accepts only mode");
                yield new QualityPolicy(Mode.REMOVE, 0, QualityInheritance.DEFAULT);
            }
            case "fixed" -> {
                if (rule.size() != 2 || !rule.has("value")) {
                    throw new IllegalArgumentException("fixed quality requires exactly mode and value");
                }
                yield new QualityPolicy(Mode.FIXED, WeaversQuality.requireGrade(rule.get("value")),
                    QualityInheritance.DEFAULT);
            }
            default -> throw new IllegalArgumentException("quality_policy.mode must be inherit, remove or fixed");
        };
    }

    private JsonObject toJson() {
        var result = new JsonObject();
        switch (mode) {
            case INHERIT, CONFIGURED_INHERIT -> {
                result.addProperty("mode", "inherit");
                inheritance.addJsonFields(result);
            }
            case REMOVE -> result.addProperty("mode", "remove");
            case FIXED -> {
                result.addProperty("mode", "fixed");
                result.addProperty("value", grade);
            }
        }
        return result;
    }

    /** A bounded packet field ensures the same policy is available to client crafting and JEI. */
    void write(FriendlyByteBuf buffer) {
        buffer.m_130068_(mode);
        if (mode == Mode.FIXED) buffer.writeByte(grade);
        if (mode == Mode.CONFIGURED_INHERIT) inheritance.write(buffer);
    }

    static QualityPolicy read(FriendlyByteBuf buffer) {
        var mode = buffer.m_130066_(Mode.class);
        int grade = mode == Mode.FIXED ? WeaversQuality.requireGrade(buffer.readUnsignedByte()) : 0;
        QualityInheritance inheritance = mode == Mode.CONFIGURED_INHERIT
            ? QualityInheritance.read(buffer) : QualityInheritance.DEFAULT;
        return new QualityPolicy(mode, grade, inheritance);
    }

    /** Modify the freshly assembled or preview stack without changing ingredients. */
    ItemStack apply(ItemStack result, CraftingContainer grid) {
        switch (mode) {
            case FIXED -> WeaversQuality.assign(result, grade);
            case REMOVE -> WeaversQuality.remove(result);
            case INHERIT, CONFIGURED_INHERIT -> inheritance.apply(result, grid);
        }
        return result;
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
