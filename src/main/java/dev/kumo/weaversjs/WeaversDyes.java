package dev.kumo.weaversjs;


import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import xox.labvorty.weaversparadise.init.WeaversParadiseItems;
import xox.labvorty.weaversparadise.items.clothing.defined.DoubleSidedClothingItem;
import xox.labvorty.weaversparadise.items.clothing.defined.SingleSidedClothingItem;

/**
 * Region-aware operations for a detached native garment or the native Blahaj decoration. The two RGB triplets within each
 * region travel with the effect name and light. The stencil is a separate choice of pattern.
 * All methods leave the caller's stacks and inventory alone, including on validation errors.
 */
public final class WeaversDyes {
    private static final String[] CHANNELS = {"Red", "Green", "Blue"};


    private WeaversDyes() {}

    /** Return detached, normalized field names for one complete stored region. */
    public static CompoundTag inspect(ItemStack garment, String region) {
        return read(garment.m_41783_(), suffix(garment, region, true), false);
    }

    /**
     * Restore only the selected region from this item's own fresh native template. Removing
     * keys would make several native integer getters read zero. Reading the concrete item's
     * template also respects defaults supplied by its subclass.
     */
    public static ItemStack resetRegion(ItemStack garment, String region) {
        String suffix = suffix(garment, region, true);
        read(garment.m_41783_(), suffix, false);
        var defaults = garment.m_41720_().m_7968_().m_41783_();
        return writeCopy(garment, suffix, read(defaults, suffix, false));
    }

    /**
     * Preview the two colors, effect and light of a native bottle on one selected region.
     * No charge or stencil is consumed. The author owns any later paid transaction.
     */
    public static ItemStack withBottle(ItemStack garment, String region, ItemStack bottle) {
        String suffix = suffix(garment, region, true);
        read(garment.m_41783_(), suffix, false);
        return copyBottleFields(garment, suffix, bottle);
    }

    /** A paid barrel may initialize the chosen region on a sparse native garment. Validate
     * the supplying bottle and preserve the literal representation of every untouched field. */
    static ItemStack applyPaidBottle(ItemStack garment,String region,ItemStack bottle) {
        // The barrel consumes wearable inputs. Sharing the metadata layout does not grant a
        // decorative item admission to a paid manufacturing transaction.
        return copyBottleFields(garment, suffix(garment, region, false), bottle);
    }

    private static ItemStack copyBottleFields(ItemStack garment, String suffix, ItemStack bottle) {
        if (!bottle.m_150930_(WeaversParadiseItems.BOTTLED_DYE.get()))
            throw new IllegalArgumentException("Expected a native bottled dye");
        var fields = read(bottle.m_41783_(), "", true);
        if (!DyeEffects.supports(fields.m_128461_("type")))
            throw new IllegalArgumentException("Unsupported bottle dye type");
        return writeCopy(garment, suffix, fields);
    }

    /** Resolve a public region name before generating any native key, including for malformed items. */
    private static String suffix(ItemStack stack, String region, boolean allowDecoration) {
        var item = stack.m_41720_();
        var id = ForgeRegistries.ITEMS.getKey(item);
        if (!stack.m_41619_() && id != null && id.m_135827_().equals("weaversparadise") && region != null) {
            if (item instanceof SingleSidedClothingItem) {
                if (region.equals("base")) return "One";
                if (region.equals("stencil")) return "Two";
            } else if (item instanceof DoubleSidedClothingItem ||
                    (allowDecoration && item == WeaversParadiseItems.BLAHAJ.get())) {
                // This exact decorative item has the four native regions and a fresh template.
                // Other block items have no implied rendering or storage contract.
                switch (region) {
                    case "left_base": return "LeftOne";
                    case "left_stencil": return "LeftTwo";
                    case "right_base": return "RightOne";
                    case "right_stencil": return "RightTwo";
                }
            }
        }
        throw new IllegalArgumentException("Unsupported garment or dye region: " + region);
    }

    /** Strict types prevent absent, fractional and out-of-range native fields becoming plausible black dye. */
    private static int integer(CompoundTag data, String key, int limit) {
        if (!data.m_128425_(key, 3)) throw new IllegalArgumentException("Expected integer " + key);
        int value = data.m_128451_(key);
        if (value < 0 || value > limit) throw new IllegalArgumentException("Out of range: " + key);
        return value;
    }

    /** Translate the bottle and clothing layouts to the same detached representation. */
    private static CompoundTag read(CompoundTag data, String suffix, boolean bottle) {
        String type = "dyeType" + suffix;
        if (data == null || !data.m_128425_(type, 8) || data.m_128461_(type).isBlank())
            throw new IllegalArgumentException("Missing or malformed " + type);
        var fields = new CompoundTag();
        fields.m_128359_("type", data.m_128461_(type));
        fields.m_128405_("light", integer(data, "lightValue" + suffix, 15));
        for (String channel : CHANNELS) {
            String primary = bottle ? "color" + channel + "One" : "colorPri" + channel + suffix;
            String secondary = bottle ? "color" + channel + "Two" : "colorSec" + channel + suffix;
            fields.m_128405_("primary" + channel, integer(data, primary, 255));
            fields.m_128405_("secondary" + channel, integer(data, secondary, 255));
        }
        return fields;
    }

    /** Use a full stack copy to retain damage, capabilities, custom names and every non-target field. */
    private static ItemStack writeCopy(ItemStack original, String suffix, CompoundTag fields) {
        var copy = original.m_41777_();
        var data = copy.m_41784_();
        data.m_128359_("dyeType" + suffix, fields.m_128461_("type"));
        data.m_128405_("lightValue" + suffix, fields.m_128451_("light"));
        for (String channel : CHANNELS) {
            data.m_128405_("colorPri" + channel + suffix, fields.m_128451_("primary" + channel));
            data.m_128405_("colorSec" + channel + suffix, fields.m_128451_("secondary" + channel));
        }
        return copy;
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
