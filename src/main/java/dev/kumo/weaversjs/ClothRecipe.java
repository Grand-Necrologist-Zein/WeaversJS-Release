package dev.kumo.weaversjs;

import dev.latvian.mods.kubejs.recipe.RecipeJS;

/** Checks a relationship between two fields after individual components have been serialized. */
public final class ClothRecipe extends RecipeJS {
    /**
     * The native return count defaults to six independently of the chosen item. Reject an
     * oversized byproduct before an authored recipe reaches the native serializer.
     */
    @Override
    public void serialize() {
        super.serialize();
        var returned = NativeStack.RETURN.read(this,json.get("spool_return"));
        int count = json.has("spool_return_count")
            ? WholeNumber.require(json.get("spool_return_count"),0,"spool_return_count") : 6;
        if (count > returned.item.m_41741_())
            throw new IllegalArgumentException("spool_return_count exceeds the returned item's stack capacity");
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
