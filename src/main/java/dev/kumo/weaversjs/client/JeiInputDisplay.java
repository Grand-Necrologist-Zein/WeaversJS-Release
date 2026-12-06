package dev.kumo.weaversjs.client;

import dev.kumo.weaversjs.ClientVisualOptions;
import java.util.ArrayList;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/** Client-only JEI 15.56 adapter shared by the two pinned native ingredient slots. */
public final class JeiInputDisplay {
    private JeiInputDisplay() {}

    /** Copy each displayed alternative before applying the effective recipe cost.
     * Ingredient caches and recipe matching can share these stacks with other screens.
     * Opting out delegates to the same JEI method as the native category.
     */
    public static IIngredientAcceptor<?> add(IRecipeSlotBuilder slot, Ingredient ingredient, int count) {
        if (!ClientVisualOptions.enabled(ClientVisualOptions.JEI)) return slot.addIngredients(ingredient);
        var alternatives = new ArrayList<ItemStack>();
        for (ItemStack original : ingredient.m_43908_()) {
            ItemStack display = original.m_41777_();
            display.m_41764_(count);
            alternatives.add(display);
        }
        return slot.addItemStacks(alternatives);
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
