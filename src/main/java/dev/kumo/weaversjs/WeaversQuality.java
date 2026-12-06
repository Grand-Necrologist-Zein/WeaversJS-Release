package dev.kumo.weaversjs;

import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

/**
 * Script helpers for detached stacks. The integer quality key belongs to Weavers Paradise.
 * Calling a helper neither changes the input stack nor attaches a rule to its registered item.
 */
public final class WeaversQuality {
    private static final String KEY = "quality";

    private WeaversQuality() {}

    /** Return the stored integer grade, or null for an absent or differently typed value. */
    public static Integer read(ItemStack stack) {
        var tag = stack.m_41783_();
        return tag != null && tag.m_128425_(KEY, Tag.f_178196_) ? tag.m_128451_(KEY) : null;
    }

    /** Distinguish a missing grade from a present key with a malformed NBT type. */
    static boolean hasQualityKey(ItemStack stack) {
        var tag = stack.m_41783_();
        return tag != null && tag.m_128441_(KEY);
    }

    /** Copy a nonempty stack and assign a grade in the native cloth range, 0 to 10. */
    public static ItemStack withQuality(ItemStack stack, Object grade) {
        int value = requireGrade(grade);
        ItemStack result = copyNonempty(stack);
        assign(result, value);
        return result;
    }

    /**
     * Copy a nonempty stack and erase just the quality key. Later Weavers Paradise item
     * initialization and other recipes may create a grade again.
     */
    public static ItemStack withoutQuality(ItemStack stack) {
        ItemStack result = copyNonempty(stack);
        remove(result);
        return result;
    }

    /**
     * Apply a grade or remove it on a detached copy after checking stack-specific durability.
     * A null grade requests removal. Both modes reject an unusable resulting capacity.
     *
     * @param stack source stack, including its current damage and other metadata
     * @param grade an integer from 0 to 10 or null
     * @param wearMode "preserve_raw" keeps damage or "preserve_ratio" rounds scaled damage up
     * @return independent stack with the requested grade and wear
     * @throws IllegalArgumentException if the inputs or resulting wear cannot be represented safely
     */
    public static ItemStack transition(ItemStack stack, Object grade, String wearMode) {
        boolean proportional = proportional(wearMode);
        Integer value = grade == null ? null : requireGrade(grade);
        ItemStack result = copyNonempty(stack);
        if (!hasUsableGrade(result)) throw new IllegalArgumentException("source has malformed quality");
        int oldCapacity = result.m_41776_();
        int oldDamage = result.m_41773_();
        if (value == null) remove(result);
        else assign(result, value);
        int newCapacity = result.m_41776_();
        // Quality tags can be useful on cloth and other items with no durability.
        if (oldCapacity == 0 && newCapacity == 0) return result;
        return resizeWear(result, oldDamage, oldCapacity, newCapacity, proportional);
    }

    /**
     * Prepare one detached stack for a known durability-rule change. The current
     * stack-aware method supplies the destination capacity. No inventory, world
     * state or historical configuration is read or modified by this helper.
     *
     * @param stack one stack copied while the destination rules are active
     * @param previousCapacity positive integer maximum from the exact former rules and stack
     * @param wearMode "preserve_raw" keeps damage or "preserve_ratio" rounds scaled damage up
     * @return an independent candidate stack with the same quality and unrelated tags
     * @throws IllegalArgumentException if the historical value, stack or outcome is unusable
     */
    public static ItemStack migrateWear(ItemStack stack, Object previousCapacity, String wearMode) {
        boolean proportional = proportional(wearMode);
        int oldCapacity = WholeNumber.require(previousCapacity, 1, "previous capacity");
        ItemStack result = copyNonempty(stack);
        return resizeWear(result, result.m_41773_(), oldCapacity, result.m_41776_(), proportional);
    }

    /** An explicit mode keeps capacity changes from silently turning into repairs. */
    private static boolean proportional(String wearMode) {
        return switch (wearMode == null ? "" : wearMode) {
            case "preserve_raw" -> false;
            case "preserve_ratio" -> true;
            default -> throw new IllegalArgumentException("wear mode must be preserve_raw or preserve_ratio");
        };
    }

    /** Apply validated wear only to a detached result. Both callers use the same safety boundary. */
    private static ItemStack resizeWear(ItemStack result, int oldDamage, int oldCapacity, int newCapacity,
                                       boolean proportional) {
        if (oldCapacity <= 0 || newCapacity <= 0 || !hasUsableDamage(result)) {
            throw new IllegalArgumentException("wear change requires valid damage and positive capacities");
        }
        if (proportional && oldDamage >= oldCapacity) {
            throw new IllegalArgumentException("source damage is already at or beyond capacity");
        }
        // The product of two nonnegative Java ints fits in a long. Round up so a
        // fraction never grants wear back. Check the long before narrowing it.
        long damage = proportional
            ? ((long) oldDamage * newCapacity + oldCapacity - 1) / oldCapacity : oldDamage;
        if (damage < 0 || damage >= newCapacity) {
            throw new IllegalArgumentException("result damage would be at or beyond capacity");
        }
        if (result.m_41773_() != damage) result.m_41721_((int) damage);
        if (result.m_41773_() != damage || result.m_41776_() <= damage) {
            throw new IllegalArgumentException("item could not retain the requested wear");
        }
        return result;
    }

    /** A missing grade is supported. A present native grade must be an integer in range. */
    static boolean hasUsableGrade(ItemStack stack) {
        if (!hasQualityKey(stack)) return true;
        Integer stored = read(stack);
        return stored != null && stored >= 0 && stored <= 10;
    }

    /** Check the raw native tag because the ordinary getter can hide a negative or mistyped value. */
    static boolean hasUsableDamage(ItemStack stack) {
        var tag = stack.m_41783_();
        return stack.m_41773_() >= 0 && (tag == null || !tag.m_128441_("Damage")
            || (tag.m_128425_("Damage", Tag.f_178196_) && tag.m_128451_("Damage") >= 0));
    }

    /** Validate before Rhino or Gson can coerce a string or round a number. */
    static int requireGrade(Object grade) {
        int value = WholeNumber.require(grade, 0, "quality");
        if (value > 10) throw new IllegalArgumentException("quality must be at most 10");
        return value;
    }

    static void assign(ItemStack stack, int grade) {
        stack.m_41784_().m_128405_(KEY, grade);
    }

    /** Removing the final key also clears the empty compound so plain stacks can combine. */
    static void remove(ItemStack stack) {
        var tag = stack.m_41783_();
        if (tag == null || !tag.m_128441_(KEY)) return;
        tag.m_128473_(KEY);
        if (tag.m_128456_()) stack.m_41751_(null);
    }

    private static ItemStack copyNonempty(ItemStack stack) {
        if (stack == null || stack.m_41619_()) throw new IllegalArgumentException("Expected a nonempty item stack");
        return stack.m_41777_();
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
