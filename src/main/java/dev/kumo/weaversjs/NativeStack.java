package dev.kumo.weaversjs;

import com.google.gson.JsonElement;
import dev.latvian.mods.kubejs.item.OutputItem;
import dev.latvian.mods.kubejs.recipe.RecipeJS;
import dev.latvian.mods.kubejs.recipe.ReplacementMatch;
import dev.latvian.mods.kubejs.recipe.component.ComponentRole;
import dev.latvian.mods.kubejs.recipe.component.ItemComponents;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;

/** KubeJS resolves item IDs and NBT. Weavers returns a byproduct separately from the fabric. */
enum NativeStack implements RecipeComponent<OutputItem> {
    RETURN, SINGLE_RESULT, TIER_RESULT;
    @Override public ComponentRole role() { return this == RETURN ? ComponentRole.OTHER : ComponentRole.OUTPUT; }
    @Override public Class<?> componentClass() { return OutputItem.class; }
    @Override public JsonElement write(RecipeJS recipe, OutputItem value) { return ItemComponents.OUTPUT.write(recipe,value); }

    /** The Jenny produces exactly one item. Tier counts are set by the outer native tier. */
    @Override public OutputItem read(RecipeJS recipe, Object from) {
        var result = ItemComponents.OUTPUT.read(recipe, from);
        if (result == null || result.isEmpty() || result.hasChance() || result.rolls != null)
            throw new IllegalArgumentException("Expected a registered deterministic item stack");
        if (this == SINGLE_RESULT && result.getCount() != 1)
            throw new IllegalArgumentException("Spinning Jenny manufacturing produces one item per catalyst");
        return result;
    }
    @Override public boolean isOutput(RecipeJS recipe, OutputItem value, ReplacementMatch match) {
        return this != RETURN && ItemComponents.OUTPUT.isOutput(recipe,value,match);
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
