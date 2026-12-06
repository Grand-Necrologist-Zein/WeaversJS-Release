package dev.kumo.weaversjs;

import com.google.gson.JsonObject;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.latvian.mods.kubejs.item.OutputItem;
import dev.latvian.mods.kubejs.recipe.RecipeJS;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.ItemComponents;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentValue;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentWithParent;
import dev.latvian.mods.kubejs.recipe.component.StringComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.util.JsonIO;
import java.util.Map;
import net.minecraft.nbt.TagParser;

/**
 * Adapts a KubeJS output stack to the native stonecutter's separate result ID, count
 * and SNBT members. The game still constructs and executes the upstream recipe.
 */
public final class NativeStonecutting extends RecipeJS {
    private static final RecipeComponent<OutputItem> OUTPUT = new RecipeComponentWithParent<>() {
        @Override public RecipeComponent<OutputItem> parentComponent() {
            return ItemComponents.OUTPUT_ID_WITH_COUNT;
        }

        @Override public OutputItem read(RecipeJS recipe, Object input) {
            validateOutputObject(input);
            return parentComponent().read(recipe, input);
        }

        @Override public void readFromJson(RecipeJS recipe, RecipeComponentValue<OutputItem> value, JsonObject json) {
            if (json.has("count")) WholeNumber.require(json.get("count"), 1, "result count");
            parentComponent().readFromJson(recipe, value, json);
        }

        @Override public void readFromMap(RecipeJS recipe, RecipeComponentValue<OutputItem> value, Map<?, ?> args) {
            if (args.containsKey("count")) WholeNumber.require(args.get("count"), 1, "result count");
            validateOutputObject(args.get("result"));
            parentComponent().readFromMap(recipe, value, args);
        }

        @Override public void writeToJson(RecipeJS recipe, RecipeComponentValue<OutputItem> value, JsonObject json) {
            parentComponent().writeToJson(recipe, value, json);
        }
    };

    private static final RecipeKey<OutputItem> RESULT = OUTPUT.key("result");

    /** The native serializer reads SNBT from the recipe, independently of the result ID. */
    private static void validateOutputObject(Object input) {
        var raw = JsonIO.of(input);
        if (raw == null || !raw.isJsonObject()) return;
        var result = raw.getAsJsonObject();
        if (result.has("count")) WholeNumber.require(result.get("count"), 1, "result count");
        if (result.has("nbt")) throw new IllegalArgumentException("Pass stonecutter SNBT separately");
    }

    static RecipeSchema schema() {
        var nbt = new StringComponent("Expected a compound SNBT string", NativeStonecutting::validSnbt);
        return new RecipeSchema(NativeStonecutting.class, NativeStonecutting::new, RESULT,
            ItemComponents.INPUT.key("ingredient"), nbt.key("nbt").defaultOptional(),
            StringComponent.ANY.key("group").defaultOptional());
    }

    private static boolean validSnbt(String text) {
        try {
            TagParser.m_129359_(text);
            return true;
        } catch (CommandSyntaxException error) {
            return false;
        }
    }

    /**
     * Validate the final resolved stack after any KubeJS replacements. The native parser
     * accepts one ingredient object, including a tag or a single Forge ingredient.
     */
    @Override public void serialize() {
        var result = getValue(RESULT);
        if (result == null || result.isEmpty() || result.hasChance() || result.rolls != null
                || result.getCount() > result.item.m_41741_()) {
            throw new IllegalArgumentException("Expected a deterministic stonecutter output within item capacity");
        }
        super.serialize();
        if (!json.get("ingredient").isJsonObject()) {
            throw new IllegalArgumentException("Native stonecutting requires a single ingredient object");
        }
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
