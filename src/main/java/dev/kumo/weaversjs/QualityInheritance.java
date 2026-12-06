package dev.kumo.weaversjs;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Locale;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;

/**
 * A bounded recipe-local reducer. The occupied ingredient slot is the unit of sampling because
 * the crafting grid may hold stacks for a later operation. Invalid NBT never becomes a grade.
 */
record QualityInheritance(Calculation calculation, Integer ungraded) {
    enum Calculation { AVERAGE, LOWEST, HIGHEST }

    static final QualityInheritance DEFAULT = new QualityInheritance(Calculation.AVERAGE, null);
    private static final int IGNORE_UNGRADED = 255;

    /** Accept only documented JSON members. A missing setting has the accepted Phase IV value. */
    static QualityInheritance parse(JsonObject rule) {
        for (String key : rule.keySet()) {
            if (!key.equals("mode") && !key.equals("calculation") && !key.equals("ungraded")) {
                throw new IllegalArgumentException("Unknown inheritance key: " + key);
            }
        }
        Calculation calculation = Calculation.AVERAGE;
        if (rule.has("calculation")) {
            JsonElement kind = rule.get("calculation");
            if (!isString(kind)) throw new IllegalArgumentException("calculation requires a string");
            calculation = switch (kind.getAsString()) {
                case "average" -> Calculation.AVERAGE;
                case "lowest" -> Calculation.LOWEST;
                case "highest" -> Calculation.HIGHEST;
                default -> throw new IllegalArgumentException("calculation must be average, lowest or highest");
            };
        }
        JsonElement missing = rule.get("ungraded");
        Integer ungraded = null;
        if (missing != null && !(isString(missing) && missing.getAsString().equals("ignore"))) {
            ungraded = WeaversQuality.requireGrade(missing);
        }
        return new QualityInheritance(calculation, ungraded);
    }

    private static boolean isString(JsonElement value) {
        return value.isJsonPrimitive() && value.getAsJsonPrimitive().isString();
    }

    /** Omit defaults so explicit legacy options serialize identically to the old policy. */
    void addJsonFields(JsonObject result) {
        if (calculation != Calculation.AVERAGE) {
            result.addProperty("calculation", calculation.name().toLowerCase(Locale.ROOT));
        }
        if (ungraded != null) result.addProperty("ungraded", ungraded);
    }

    void write(FriendlyByteBuf buffer) {
        buffer.m_130068_(calculation);
        buffer.writeByte(ungraded == null ? IGNORE_UNGRADED : ungraded);
    }

    static QualityInheritance read(FriendlyByteBuf buffer) {
        Calculation calculation = buffer.m_130066_(Calculation.class);
        int grade = buffer.readUnsignedByte();
        Integer ungraded = null;
        if (grade != IGNORE_UNGRADED) ungraded = WeaversQuality.requireGrade(grade);
        return new QualityInheritance(calculation, ungraded);
    }

    /**
     * Assign a grade to the freshly assembled output when at least one slot contributes.
     * A preview has no grid, and an empty sample leaves the configured output untouched.
     */
    void apply(ItemStack result, CraftingContainer grid) {
        if (grid == null) return;
        long total = 0;
        int lowest = Integer.MAX_VALUE;
        int highest = Integer.MIN_VALUE;
        int samples = 0;
        for (int slot = 0; slot < grid.m_6643_(); slot++) {
            ItemStack material = grid.m_8020_(slot);
            if (material.m_41619_()) continue;
            Integer grade = WeaversQuality.read(material);
            if (grade == null && ungraded != null && !WeaversQuality.hasQualityKey(material)) grade = ungraded;
            if (grade == null || grade < 0 || grade > 10) continue;
            total += grade;
            lowest = Math.min(lowest, grade);
            highest = Math.max(highest, grade);
            samples++;
        }
        if (samples == 0) return;
        int computed = switch (calculation) {
            case AVERAGE -> (int) (total / samples);
            case LOWEST -> lowest;
            case HIGHEST -> highest;
        };
        WeaversQuality.assign(result, computed);
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
