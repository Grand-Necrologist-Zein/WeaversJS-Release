package dev.kumo.weaversjs.mixin;

import dev.kumo.weaversjs.client.JeiInputDisplay;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import xox.labvorty.weaversparadise.compat.jei.SpinningJennyJEIRecipe;

/**
 * The native 1.6.4.1 SpinningJenny JEI category supplies an Ingredient to its first input slot.
 * Only this display call needs a quantity. The effective JEI recipe already carries the cost.
 * Constrain the injection to the typed overload so JEI's erased bridge stays untouched.
 */
@Mixin(targets = "xox.labvorty.weaversparadise.compat.jei.SpinningJennyJEICategory", remap = false)
abstract class SpinnerJeiDisplay {
    /** Preserve the native slot, cycling alternatives, catalyst and output. */
    @Redirect(method = "setRecipe(Lmezz/jei/api/gui/builder/IRecipeLayoutBuilder;Lxox/labvorty/weaversparadise/compat/jei/SpinningJennyJEIRecipe;Lmezz/jei/api/recipe/IFocusGroup;)V",
        at = @At(value = "INVOKE", ordinal = 0, target = "Lmezz/jei/api/gui/builder/IRecipeSlotBuilder;addIngredients(Lnet/minecraft/world/item/crafting/Ingredient;)Lmezz/jei/api/gui/builder/IIngredientAcceptor;"), require = 1)
    private IIngredientAcceptor<?> weaversjs$quantity(IRecipeSlotBuilder target, Ingredient ingredient,
            IRecipeLayoutBuilder layout, SpinningJennyJEIRecipe recipe, IFocusGroup focuses) {
        return JeiInputDisplay.add(target, ingredient, recipe.getCountRequired());
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
