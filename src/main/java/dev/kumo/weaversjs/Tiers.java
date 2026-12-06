package dev.kumo.weaversjs;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.item.OutputItem;
import dev.latvian.mods.kubejs.recipe.OutputReplacement;
import dev.latvian.mods.kubejs.recipe.RecipeJS;
import dev.latvian.mods.kubejs.recipe.ReplacementMatch;
import dev.latvian.mods.kubejs.recipe.component.ComponentRole;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.util.JsonIO;

/** Ordered JSON terms with explicit output traversal. Copy-on-write makes nested edits visible to KubeJS. */
final class Tiers implements RecipeComponent<JsonArray> {
    @Override public ComponentRole role() { return ComponentRole.OUTPUT; }
    @Override public Class<?> componentClass() { return JsonArray.class; }
    @Override public JsonElement write(RecipeJS recipe, JsonArray terms) { return terms.deepCopy(); }

    /** Validate before the native parser can narrow a numeric token or overwrite an inner quantity. */
    @Override public JsonArray read(RecipeJS recipe, Object from) {
        JsonElement encoded = JsonIO.of(from);
        if (encoded == null || !encoded.isJsonArray() || encoded.getAsJsonArray().size() == 0)
            throw new IllegalArgumentException("tiers requires a nonempty ordered array");
        var terms = encoded.getAsJsonArray().deepCopy();
        int previous = -1;
        for (var value : terms) {
            if (!value.isJsonObject()) throw new IllegalArgumentException("Each tier requires an object");
            JsonObject tier = value.getAsJsonObject();
            int low = WholeNumber.require(tier.get("min_score"),0,"min_score");
            int high = WholeNumber.require(tier.get("max_score"),low,"max_score");
            if (low <= previous) throw new IllegalArgumentException("Score intervals overlap or are out of order");
            previous = high;
            var stack = result(recipe,tier);
            int count = tier.has("count") ? WholeNumber.require(tier.get("count"),1,"tier count") : 1;
            if (count > stack.item.m_41741_()) throw new IllegalArgumentException("Tier count exceeds item capacity");
            var raw = tier.get("result");
            if (raw.isJsonObject() && raw.getAsJsonObject().has("count")) {
                int nested = WholeNumber.require(raw.getAsJsonObject().get("count"),1,"result count");
                if (nested != 1 && nested != count) throw new IllegalArgumentException("Conflicting nested and tier counts");
            }
            // Native ShapedRecipe requires an object. Preserve original Forge stack fields in
            // existing objects, including structured NBT; expand string shorthands via KubeJS.
            if (!raw.isJsonObject()) tier.add("result", NativeStack.TIER_RESULT.write(recipe,stack));
        }
        return terms;
    }

    /** Read the nested result in the recipe's context so KubeJS applies the same item matching semantics. */
    private static OutputItem result(RecipeJS recipe, JsonObject tier) {
        if (!tier.has("result")) throw new IllegalArgumentException("Missing tier result");
        return NativeStack.TIER_RESULT.read(recipe,tier.get("result"));
    }

    @Override public boolean isOutput(RecipeJS recipe, JsonArray terms, ReplacementMatch match) {
        for (var tier : terms)
            if (NativeStack.TIER_RESULT.isOutput(recipe,result(recipe,tier.getAsJsonObject()),match)) return true;
        return false;
    }

    /** Return the original array on a miss. Copy a hit and revalidate the replacement stack's capacity. */
    @Override public JsonArray replaceOutput(RecipeJS recipe, JsonArray original, ReplacementMatch match, OutputReplacement with) {
        JsonArray edited = null;
        for (int i=0; i<original.size(); i++) {
            var item = result(recipe,original.get(i).getAsJsonObject());
            if (!NativeStack.TIER_RESULT.isOutput(recipe,item,match)) continue;
            if (edited == null) edited = original.deepCopy();
            var next = NativeStack.TIER_RESULT.replaceOutput(recipe,item,match,with);
            edited.get(i).getAsJsonObject().add("result",NativeStack.TIER_RESULT.write(recipe,next));
        }
        return edited == null ? original : read(recipe,edited);
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
