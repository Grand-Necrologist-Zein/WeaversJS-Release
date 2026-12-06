package dev.kumo.weaversjs;

import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.recipe.component.ItemComponents;
import dev.latvian.mods.kubejs.recipe.component.StringComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;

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
import xox.labvorty.weaversparadise.init.WeaversParadiseItems;

/** A separate opt-in recipe for one existing core and one unit from each matching material slot. */
final class DyeCoreTransition extends CustomRecipe {
    static final String ID = "dye_core_transition";
    static final RecipeSerializer<DyeCoreTransition> SERIALIZER = new Serializer();

    private final Ingredient material;
    private final String fromType, toType;
    private final int delta, cost;

    private DyeCoreTransition(ResourceLocation id, Ingredient material, String from, String to, int delta, int cost) {
        super(id, CraftingBookCategory.MISC);
        if (!DyeEffects.supports(from) || !DyeEffects.supports(to) || delta < -15 || delta > 15 || cost < 1 || cost > 8
                || material.m_43947_() || (from.equals(to) && delta == 0)) {
            throw new IllegalArgumentException("Invalid dye core transition " + id);
        }
        this.material=material;
        this.fromType=from;
        this.toType=to;
        this.delta=delta;
        this.cost=cost;
    }

    /** Expose the paid material as an ingredient so KubeJS input replacement and tags work normally. */
    static RecipeSchema schema() {
        return new RecipeSchema(ItemComponents.INPUT.key("material"), StringComponent.ANY.key("from_type"),
            StringComponent.ANY.key("to_type"), new WholeNumber(-15).key("light_delta"),
            new WholeNumber(1).key("material_cost"));
    }

    @Override public boolean m_8004_(int width, int height) { return width * height >= cost + 1; }
    @Override public RecipeSerializer<?> m_7707_() { return SERIALIZER; }
    @Override public boolean m_5818_(CraftingContainer grid, Level level) { return !result(grid).m_41619_(); }
    @Override public ItemStack m_5874_(CraftingContainer grid, RegistryAccess registry) { return result(grid); }

    /** Match and assemble from the same snapshot rules. Reject a capped no-op before the menu can debit inputs. */
    private ItemStack result(CraftingContainer grid) {
        ItemStack core=ItemStack.f_41583_;
        int paid=0;
        for (int slot=0; slot<grid.m_6643_(); slot++) {
            var input=grid.m_8020_(slot);
            if (input.m_41619_()) continue;
            if (input.m_150930_(WeaversParadiseItems.DYE_CORE.get())) {
                if (!core.m_41619_() || input.m_41613_()!=1) return ItemStack.f_41583_;
                core=input;
            } else if (!material.test(input) || ++paid>cost) return ItemStack.f_41583_;
        }
        var data=core.m_41783_();
        if (paid!=cost || data==null || !fromType.equals(data.m_128461_("dyeType"))
                || !data.m_128425_("lightValue",3)) return ItemStack.f_41583_;
        int prior=data.m_128451_("lightValue");
        if (prior<0 || prior>15) return ItemStack.f_41583_;
        int next=Math.max(0,Math.min(15,prior+delta));
        if (next==prior && fromType.equals(toType)) return ItemStack.f_41583_;
        var result=core.m_41777_();
        result.m_41784_().m_128359_("dyeType",toType);
        result.m_41784_().m_128405_("lightValue",next);
        return result;
    }

    /** Both JSON and synchronized menu recipes enter the same validated constructor. */
    private static final class Serializer implements RecipeSerializer<DyeCoreTransition> {
        @Override public DyeCoreTransition m_6729_(ResourceLocation id, JsonObject json) {
            if (json.has("result") || json.has("count") || json.has("result_count"))
                throw new IllegalArgumentException("One paid unstackable dye core yields exactly one core");
            return new DyeCoreTransition(id,Ingredient.m_43917_(json.get("material")),json.get("from_type").getAsString(),
                json.get("to_type").getAsString(),WholeNumber.require(json.get("light_delta"),-15,"light_delta"),
                WholeNumber.require(json.get("material_cost"),1,"material_cost"));
        }
        @Override public DyeCoreTransition m_8005_(ResourceLocation id, FriendlyByteBuf buf) {
            return new DyeCoreTransition(id,Ingredient.m_43940_(buf),buf.m_130136_(DyeEffects.MAX_ID_LENGTH),
                buf.m_130136_(DyeEffects.MAX_ID_LENGTH),
                buf.readByte(),buf.readUnsignedByte());
        }
        @Override public void m_6178_(FriendlyByteBuf buf, DyeCoreTransition recipe) {
            recipe.material.m_43923_(buf);
            buf.m_130070_(recipe.fromType);
            buf.m_130070_(recipe.toType);
            buf.writeByte(recipe.delta);
            buf.writeByte(recipe.cost);
        }
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
