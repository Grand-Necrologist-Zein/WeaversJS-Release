package dev.kumo.weaversjs.mixin;

import dev.kumo.weaversjs.ClientVisualOptions;
import dev.kumo.weaversjs.client.JeiInputDisplay;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import xox.labvorty.weaversparadise.compat.jei.ClothcraftingJEIRecipe;

/**
 * The native 1.6.4.1 Clothcrafting JEI category supplies an Ingredient to its first input slot.
 * Only this display call needs a quantity. The effective JEI recipe already carries the cost.
 * Constrain the injection to the typed overload so JEI's erased bridge stays untouched.
 */
@Mixin(targets = "xox.labvorty.weaversparadise.compat.jei.ClothcraftingJEICategory", remap = false)
abstract class ClothJeiDisplay {
    /** Preserve the native slot, cycling alternatives, catalyst and output. */
    @Redirect(method = "setRecipe(Lmezz/jei/api/gui/builder/IRecipeLayoutBuilder;Lxox/labvorty/weaversparadise/compat/jei/ClothcraftingJEIRecipe;Lmezz/jei/api/recipe/IFocusGroup;)V",
        at = @At(value = "INVOKE", ordinal = 0, target = "Lmezz/jei/api/gui/builder/IRecipeSlotBuilder;addIngredients(Lnet/minecraft/world/item/crafting/Ingredient;)Lmezz/jei/api/gui/builder/IIngredientAcceptor;"), require = 1)
    private IIngredientAcceptor<?> weaversjs$quantity(IRecipeSlotBuilder target, Ingredient ingredient,
            IRecipeLayoutBuilder layout, ClothcraftingJEIRecipe recipe, IFocusGroup focuses) {
        return JeiInputDisplay.add(target, ingredient, recipe.getInputCount());
    }

    /** Replace only the upstream infinity glyph with the effective inclusive maximum.
     * The native code keeps its own localization, geometry and lower-bound formatting.
     */
    @ModifyConstant(method = "draw(Lxox/labvorty/weaversparadise/compat/jei/ClothcraftingJEIRecipe;Lmezz/jei/api/gui/ingredient/IRecipeSlotsView;Lnet/minecraft/client/gui/GuiGraphics;DD)V",
        constant = @Constant(stringValue = "\u221e"), require = 1)
    private String weaversjs$upperBound(String original, ClothcraftingJEIRecipe recipe,
            IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        return ClientVisualOptions.enabled(ClientVisualOptions.JEI) ? Integer.toString(recipe.getMaxScore()) : original;
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
