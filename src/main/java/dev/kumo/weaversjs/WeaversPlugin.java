package dev.kumo.weaversjs;

import com.mojang.logging.LogUtils;
import dev.latvian.mods.kubejs.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.component.ItemComponents;
import dev.latvian.mods.kubejs.recipe.component.StringComponent;
import dev.latvian.mods.kubejs.recipe.schema.JsonRecipeSchemaType;
import dev.latvian.mods.kubejs.recipe.schema.RecipeNamespace;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import dev.latvian.mods.kubejs.recipe.schema.RegisterRecipeSchemasEvent;
import dev.latvian.mods.kubejs.recipe.schema.minecraft.ShapedRecipeSchema;
import dev.latvian.mods.kubejs.recipe.schema.minecraft.ShapelessRecipeSchema;
import dev.latvian.mods.kubejs.script.BindingsEvent;

/** Exposes native recipe authoring, explicit quality policies and detached-stack helpers. */
public final class WeaversPlugin extends KubeJSPlugin {
    @Override public void init() { StencilBuilder.register(); }

    @Override public void registerEvents() { ManufacturingEvents.registerScripts();
        ArmorBoxOpening.scripts(); }

    @Override
    public void registerBindings(BindingsEvent event) {
        event.add("WeaversQuality", WeaversQuality.class);
        event.add("WeaversDyes", WeaversDyes.class);
    }

    /** KubeJS has already indexed native serializers. A missing or specialized entry has a different owner. */
    @Override
    public void registerRecipeSchemas(RegisterRecipeSchemasEvent event) {
        RecipeNamespace namespace = event.namespace("weaversparadise");
        var input = ItemComponents.INPUT;
        var positive = new WholeNumber(1);
        register(namespace, "spinning_jenny", new RecipeSchema(
            NativeStack.SINGLE_RESULT.key("result"), input.key("input"), input.key("catalyst"),
            positive.key("count_required"), positive.key("craft_time").defaultOptional()));
        register(namespace, "clothcrafting", new RecipeSchema(ClothRecipe.class, ClothRecipe::new,
            input.key("ingredient"), NativeStack.RETURN.key("spool_return"), positive.key("game_duration"),
            new Tiers().key("tiers"), positive.key("spool_cost").defaultOptional(),
            new WholeNumber(0).key("spool_return_count").defaultOptional()));
        register(namespace, "quality_crafting", shaped(false));
        register(namespace, "quality_shapeless_crafting", shapeless(false));
        register(namespace, "stonecutter_crafting", NativeStonecutting.schema());
        RecipeNamespace policies = event.namespace("weaversjs");
        register(policies, QualityCrafting.SHAPED, shaped(true));
        register(policies, QualityCrafting.SHAPELESS, shapeless(true));
        register(policies, QualityRepair.ID, QualityRepair.schema());
        register(policies, DyeCoreTransition.ID, DyeCoreTransition.schema());
    }

    /** Reuse KubeJS ingredient traversal and native keys without selecting a different serializer. */
    private static RecipeSchema shaped(boolean policy) {
        var result = QualityOutput.COMPONENT.key("result");
        var group = StringComponent.ANY.key("group").defaultOptional();
        var category = StringComponent.ANY.key("category").defaultOptional();
        var pattern = ShapedRecipeSchema.PATTERN;
        var key = ShapedRecipeSchema.KEY;
        return policy
            ? new RecipeSchema(result, pattern, key, QualityPolicy.COMPONENT.key("quality_policy"), group, category)
            : new RecipeSchema(result, pattern, key, group, category);
    }

    private static RecipeSchema shapeless(boolean policy) {
        var result = QualityOutput.COMPONENT.key("result");
        var group = StringComponent.ANY.key("group").defaultOptional();
        var category = StringComponent.ANY.key("category").defaultOptional();
        var ingredients = ShapelessRecipeSchema.INGREDIENTS;
        return policy
            ? new RecipeSchema(result, ingredients, QualityPolicy.COMPONENT.key("quality_policy"), group, category)
            : new RecipeSchema(result, ingredients, group, category);
    }

    /** Refine only the stock generic fallback, independently for each serializer. */
    private static void register(RecipeNamespace namespace, String id, RecipeSchema schema) {
        var current = namespace.get(id);
        if (current == null || current.getClass() != JsonRecipeSchemaType.class) {
            LogUtils.getLogger().warn("[WeaversJS] Skipped {}:{} ({})", namespace.name, id, current);
            return;
        }
        namespace.register(id, schema);
        LogUtils.getLogger().info("[WeaversJS] Registered {}:{}", namespace.name, id);
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
