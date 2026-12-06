package dev.kumo.weaversjs;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.item.OutputItem;
import dev.latvian.mods.kubejs.recipe.OutputReplacement;
import dev.latvian.mods.kubejs.recipe.RecipeJS;
import dev.latvian.mods.kubejs.recipe.ReplacementMatch;
import dev.latvian.mods.kubejs.recipe.component.ComponentRole;
import dev.latvian.mods.kubejs.recipe.component.ItemComponents;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.typings.desc.DescriptionContext;
import dev.latvian.mods.kubejs.typings.desc.TypeDescJS;
import dev.latvian.mods.kubejs.util.JsonIO;

/**
 * Keep native result JSON alongside KubeJS's stack view. Creating that view can initialize
 * clothing NBT as a side effect. Reusing the authored JSON prevents unrelated edits from
 * making implicit item defaults explicit or losing opaque Forge stack fields.
 */
record QualityOutput(OutputItem stack, JsonObject nativeJson) {
    static final RecipeComponent<QualityOutput> COMPONENT = new RecipeComponent<>() {
        @Override public ComponentRole role() { return ComponentRole.OUTPUT; }
        @Override public Class<?> componentClass() { return QualityOutput.class; }
        @Override public TypeDescJS constructorDescription(DescriptionContext context) {
            return ItemComponents.OUTPUT.constructorDescription(context);
        }

        @Override public QualityOutput read(RecipeJS recipe, Object from) {
            var raw = JsonIO.of(from);
            JsonObject result = raw != null && raw.isJsonObject() ? raw.getAsJsonObject() : null;
            if (result != null && result.has("count")) {
                WholeNumber.require(result.get("count"), 1, "result count");
            }
            var stack = ItemComponents.OUTPUT.read(recipe, from);
            validate(stack);
            // Keep explicit Forge result objects. Shorthand inputs and replacement stacks
            // still go through the supported KubeJS output encoder.
            var item = result == null ? null : result.get("item");
            var nativeForm = item != null && item.isJsonPrimitive() && item.getAsJsonPrimitive().isString()
                ? result.deepCopy() : null;
            return new QualityOutput(stack, nativeForm);
        }

        @Override public JsonElement write(RecipeJS recipe, QualityOutput result) {
            return result.nativeJson == null ? ItemComponents.OUTPUT.write(recipe, result.stack)
                : result.nativeJson.deepCopy();
        }

        @Override public boolean isOutput(RecipeJS recipe, QualityOutput result, ReplacementMatch match) {
            return ItemComponents.OUTPUT.isOutput(recipe, result.stack, match);
        }

        @Override public QualityOutput replaceOutput(RecipeJS recipe, QualityOutput result,
                ReplacementMatch match, OutputReplacement replacement) {
            var stack = ItemComponents.OUTPUT.replaceOutput(recipe, result.stack, match, replacement);
            if (stack == result.stack) return result;
            validate(stack);
            return new QualityOutput(stack, null);
        }
    };

    private static void validate(OutputItem stack) {
        if (stack == null || stack.isEmpty() || stack.hasChance() || stack.rolls != null) {
            throw new IllegalArgumentException("Expected a registered deterministic result stack");
        }
        if (stack.getCount() > stack.item.m_41741_()) {
            throw new IllegalArgumentException("Quality recipe result exceeds item capacity");
        }
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
