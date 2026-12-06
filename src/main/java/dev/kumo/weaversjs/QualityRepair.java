package dev.kumo.weaversjs;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.recipe.component.ItemComponents;
import dev.latvian.mods.kubejs.recipe.component.StringComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/**
 * A repair explicitly authored for a crafting table. The central equipment slot removes
 * assignment ambiguity when item and tag selectors overlap. The result slot owns the
 * transaction, just as for a vanilla recipe. Match and assembly only work on copies.
 */
final class QualityRepair extends CustomRecipe {
    static final String ID = "quality_repair";
    static final RecipeSerializer<QualityRepair> SERIALIZER = new Serializer();
    private static final int CENTER = 4;

    private final Ingredient target;
    private final Ingredient material;
    private final int cost;
    private final int amount;
    private final Requirement requirement;
    private final Integer outputGrade;

    /** Freeze the same bounded repair definition on the server and its synchronized clients. */
    private QualityRepair(ResourceLocation id, Ingredient target, Ingredient material,
                          int cost, int amount, Requirement requirement, Integer outputGrade) {
        super(id, CraftingBookCategory.EQUIPMENT);
        if (target.m_43947_() || material.m_43947_()) {
            throw new IllegalArgumentException("repair target and material must be nonempty ingredients");
        }
        this.target = target;
        this.material = material;
        this.cost = bounded(cost, 8, "material_cost");
        this.amount = bounded(amount, 32767, "repair_amount");
        this.requirement = requirement;
        this.outputGrade = outputGrade == null ? null : WeaversQuality.requireGrade(outputGrade);
    }

    /** KubeJS traverses the two selectors as normal input ingredients for filters and edits. */
    static RecipeSchema schema() {
        return new RecipeSchema(ItemComponents.INPUT.key("target"), ItemComponents.INPUT.key("material"),
            new WholeNumber(1).key("material_cost"), new WholeNumber(1).key("repair_amount"),
            StringComponent.ANY.key("quality_requirement"), new WholeNumber(0).key("output_grade").defaultOptional());
    }

    @Override public boolean m_8004_(int width, int height) { return width == 3 && height == 3; }
    @Override public RecipeSerializer<?> m_7707_() { return SERIALIZER; }
    @Override public boolean m_5818_(CraftingContainer grid, Level level) { return !result(grid).m_41619_(); }
    @Override public ItemStack m_5874_(CraftingContainer grid, RegistryAccess registries) { return result(grid); }

    /**
     * Validate the whole operation each time the recipe is matched or assembled.
     * A result is contingent on the actual target, grade, damage, and paid slots.
     * Vanilla removes one unit from every occupied slot when a result is claimed.
     */
    private ItemStack result(CraftingContainer grid) {
        if (!m_8004_(grid.m_39346_(), grid.m_39347_())) return ItemStack.f_41583_;
        ItemStack source = grid.m_8020_(CENTER);
        if (source.m_41619_() || source.m_41613_() != 1 || !target.test(source)) return ItemStack.f_41583_;
        ItemStack repaired = source.m_41777_();
        if (repaired.m_41741_() != 1 || !repaired.m_41763_() || !WeaversQuality.hasUsableGrade(repaired)
            || !WeaversQuality.hasUsableDamage(repaired)) return ItemStack.f_41583_;
        int damage = repaired.m_41773_();
        if (damage <= 0) return ItemStack.f_41583_;

        int paidSlots = 0;
        for (int slot = 0; slot < grid.m_6643_(); slot++) {
            if (slot == CENTER) continue;
            ItemStack input = grid.m_8020_(slot);
            if (input.m_41619_()) continue;
            // Exclude same-item ingredients so this operation cannot overlap vanilla pair repair.
            if (++paidSlots > cost || input.m_41720_() == source.m_41720_() || !material.test(input)
                || !requirement.allows(repaired, input)) return ItemStack.f_41583_;
        }
        if (paidSlots != cost) return ItemStack.f_41583_;

        // The price buys a fixed amount of raw damage removal, with no carry-over.
        // Evaluate the output grade before checking its capacity. This also allows
        // recovery of a previously over-capacity stack when the paid repair suffices.
        int resultDamage = Math.max(0, damage - amount);
        if (outputGrade != null) WeaversQuality.assign(repaired, outputGrade);
        if (repaired.m_41776_() <= resultDamage) return ItemStack.f_41583_;
        repaired.m_41721_(resultDamage);
        return repaired.m_41773_() == resultDamage && repaired.m_41776_() > resultDamage
            ? repaired : ItemStack.f_41583_;
    }

    /**
     * Only repair materials can produce item-defined remainders. The center stack is
     * represented by the repaired output and returning it again would duplicate it.
     */
    @Override public NonNullList<ItemStack> m_7457_(CraftingContainer grid) {
        var remainders = NonNullList.m_122780_(grid.m_6643_(), ItemStack.f_41583_);
        if (!m_8004_(grid.m_39346_(), grid.m_39347_())) return remainders;
        for (int slot = 0; slot < grid.m_6643_(); slot++) {
            if (slot == CENTER) continue;
            ItemStack input = grid.m_8020_(slot);
            if (input.m_41619_()) continue;
            ItemStack unit = input.m_41777_();
            unit.m_41764_(1);
            if (unit.hasCraftingRemainingItem()) remainders.set(slot, unit.getCraftingRemainingItem());
        }
        return remainders;
    }

    /** Apply the author's material-grade rule independently of the output grade request. */
    private enum Requirement {
        NATIVE, AT_LEAST_TARGET, ANY;

        static Requirement parse(JsonElement value) {
            if (value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
                switch (value.getAsString()) {
                    case "native": return NATIVE;
                    case "at_least_target": return AT_LEAST_TARGET;
                    case "any": return ANY;
                }
            }
            throw new IllegalArgumentException("quality_requirement must be native, at_least_target or any");
        }

        boolean allows(ItemStack equipment, ItemStack material) {
            return switch (this) {
                // The stack-aware Forge predicate sees private copies, including their tags.
                case NATIVE -> equipment.m_41720_().m_6832_(equipment.m_41777_(), material.m_41777_());
                case ANY -> true;
                case AT_LEAST_TARGET -> {
                    Integer needed = WeaversQuality.read(equipment);
                    Integer offered = WeaversQuality.read(material);
                    yield needed != null && offered != null && offered <= 10 && offered >= needed;
                }
            };
        }
    }

    /** Reject fractional, coerced or unbounded quantities in the two definition entry points. */
    private static int bounded(Object value, int max, String field) {
        int integer = WholeNumber.require(value, 1, field);
        if (integer > max) throw new IllegalArgumentException(field + " must be at most " + max);
        return integer;
    }

    /** Forge owns ingredient JSON and network behavior, including the current tag contents. */
    private static final class Serializer implements RecipeSerializer<QualityRepair> {
        @Override public QualityRepair m_6729_(ResourceLocation id, JsonObject json) {
            return new QualityRepair(id, Ingredient.m_43917_(json.get("target")),
                Ingredient.m_43917_(json.get("material")), bounded(json.get("material_cost"), 8, "material_cost"),
                bounded(json.get("repair_amount"), 32767, "repair_amount"),
                Requirement.parse(json.get("quality_requirement")),
                json.has("output_grade") ? WeaversQuality.requireGrade(json.get("output_grade")) : null);
        }

        @Override public QualityRepair m_8005_(ResourceLocation id, FriendlyByteBuf buffer) {
            return new QualityRepair(id, Ingredient.m_43940_(buffer), Ingredient.m_43940_(buffer),
                buffer.readUnsignedByte(), buffer.m_130242_(), buffer.m_130066_(Requirement.class),
                buffer.readBoolean() ? (int) buffer.readUnsignedByte() : null);
        }

        @Override public void m_6178_(FriendlyByteBuf buffer, QualityRepair recipe) {
            recipe.target.m_43923_(buffer);
            recipe.material.m_43923_(buffer);
            buffer.writeByte(recipe.cost);
            buffer.m_130130_(recipe.amount);
            buffer.m_130068_(recipe.requirement);
            buffer.writeBoolean(recipe.outputGrade != null);
            if (recipe.outputGrade != null) buffer.writeByte(recipe.outputGrade);
        }
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
