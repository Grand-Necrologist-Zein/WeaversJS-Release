package dev.kumo.weaversjs;

import com.google.gson.JsonObject;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Opt-in crafting serializers. The vanilla Forge crafting classes retain ingredient
 * matching, recipe-book behavior and item-defined crafting remainders. Only the
 * assembled stack is customized, and the native Weavers Paradise serializers stay owned upstream.
 */
final class QualityCrafting {
    static final String SHAPED = "quality_shaped";
    static final String SHAPELESS = "quality_shapeless";
    static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
        DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, "weaversjs");

    private static final Serializer<ShapedRecipe> SHAPED_SERIALIZER =
        new Serializer<>(RecipeSerializer.f_44076_, Shaped::new, recipe -> ((Shaped) recipe).policy);
    private static final Serializer<ShapelessRecipe> SHAPELESS_SERIALIZER =
        new Serializer<>(RecipeSerializer.f_44077_, Shapeless::new, recipe -> ((Shapeless) recipe).policy);

    static {
        SERIALIZERS.register(SHAPED, () -> SHAPED_SERIALIZER);
        SERIALIZERS.register(SHAPELESS, () -> SHAPELESS_SERIALIZER);
        SERIALIZERS.register(QualityRepair.ID, () -> QualityRepair.SERIALIZER);
        SERIALIZERS.register(DyeCoreTransition.ID, () -> DyeCoreTransition.SERIALIZER);
    }

    private QualityCrafting() {}

    private static final class Shaped extends ShapedRecipe {
        private final QualityPolicy policy;

        Shaped(ShapedRecipe template, QualityPolicy policy) {
            super(template.m_6423_(), template.m_6076_(), template.m_245232_(), template.getRecipeWidth(),
                template.getRecipeHeight(), template.m_7527_(), template.m_8043_(RegistryAccess.f_243945_),
                template.m_271738_());
            this.policy = policy;
        }

        @Override public RecipeSerializer<?> m_7707_() { return SHAPED_SERIALIZER; }
        @Override public ItemStack m_5874_(CraftingContainer grid, RegistryAccess registries) {
            return policy.apply(super.m_5874_(grid, registries), grid);
        }
        @Override public ItemStack m_8043_(RegistryAccess registries) {
            return policy.apply(super.m_8043_(registries).m_41777_(), null);
        }
    }

    private static final class Shapeless extends ShapelessRecipe {
        private final QualityPolicy policy;

        Shapeless(ShapelessRecipe template, QualityPolicy policy) {
            super(template.m_6423_(), template.m_6076_(), template.m_245232_(),
                template.m_8043_(RegistryAccess.f_243945_), template.m_7527_());
            this.policy = policy;
        }

        @Override public RecipeSerializer<?> m_7707_() { return SHAPELESS_SERIALIZER; }
        @Override public ItemStack m_5874_(CraftingContainer grid, RegistryAccess registries) {
            return policy.apply(super.m_5874_(grid, registries), grid);
        }
        @Override public ItemStack m_8043_(RegistryAccess registries) {
            return policy.apply(super.m_8043_(registries).m_41777_(), null);
        }
    }

    /** Reuse Forge's JSON and packet codecs for everything except the extra quality rule. */
    private record Serializer<R extends CraftingRecipe>(
        RecipeSerializer<R> vanilla, BiFunction<R, QualityPolicy, R> wrap, Function<R, QualityPolicy> policy
    ) implements RecipeSerializer<R> {
        @Override public R m_6729_(ResourceLocation id, JsonObject json) {
            var rule = QualityPolicy.parse(json.get("quality_policy"));
            var raw = json.getAsJsonObject("result");
            if (raw != null && raw.has("count")) WholeNumber.require(raw.get("count"), 1, "result count");
            R template = vanilla.m_6729_(id, json);
            ItemStack result = template.m_8043_(RegistryAccess.f_243945_);
            if (result.m_41619_() || result.m_41613_() > result.m_41741_()) {
                throw new IllegalArgumentException("result must be a nonempty stack within item capacity");
            }
            return wrap.apply(template, rule);
        }
        @Override public R m_8005_(ResourceLocation id, FriendlyByteBuf buffer) {
            R template = vanilla.m_8005_(id, buffer);
            return wrap.apply(template, QualityPolicy.read(buffer));
        }
        @Override public void m_6178_(FriendlyByteBuf buffer, R recipe) {
            vanilla.m_6178_(buffer, recipe);
            policy.apply(recipe).write(buffer);
        }
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
