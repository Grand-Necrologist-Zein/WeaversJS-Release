package dev.kumo.weaversjs;

import java.math.BigDecimal;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.latvian.mods.kubejs.recipe.RecipeJS;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;

/** An exact integer boundary for JS numbers and Gson numeric tokens, before KubeJS coercion. */
record WholeNumber(int minimum) implements RecipeComponent<Integer> {
    /** Reject strings, fractional values, overflow and values below the field's lower bound. */
    static int require(Object input, int minimum, String field) {
        Object value = input instanceof JsonPrimitive p && p.isNumber() ? p.getAsNumber() : input;
        if (!(value instanceof Number number)) throw new IllegalArgumentException(field + " requires an integer");
        try {
            int result = new BigDecimal(number.toString()).intValueExact();
            if (result >= minimum) return result;
        } catch (ArithmeticException | NumberFormatException ex) {
            throw new IllegalArgumentException(field + " requires a finite 32-bit integer", ex);
        }
        throw new IllegalArgumentException(field + " must be at least " + minimum);
    }
    @Override public Class<?> componentClass() { return Integer.class; }
    @Override public Integer read(RecipeJS recipe, Object from) { return require(from, minimum, "Weavers integer"); }
    @Override public JsonElement write(RecipeJS recipe, Integer value) { return new JsonPrimitive(value); }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
