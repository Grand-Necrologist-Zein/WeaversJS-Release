package dev.kumo.weaversjs;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import oshi.util.tuples.Pair;
import xox.labvorty.weaversparadise.data.tooltip_components.DyeTypeRegistry;
import xox.labvorty.weaversparadise.data.tooltip_components.ItemDyeIcon;
import xox.labvorty.weaversparadise.data.tooltip_components.helper.DyeInstance;

/** Adapts validated common definitions to native client presentation, without retaining any script callbacks. */
public final class ClientDyeEffects {
    private record Entry(DyeEffects.Definition def, DyeInstance presentation) {}
    private static volatile Map<String,Entry> entries = Map.of();

    private ClientDyeEffects() {}

    static void register(IEventBus bus) {
        bus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(ClientDyeEffects::bind));
    }

    /** Native translatable components resolve the active language at display time, including after resource reload. */
    private static void bind() {
        var next = new HashMap<String,Entry>();
        DyeEffects.definitions().forEach((id, def) -> {
            var icon = new ItemDyeIcon(def.icon());
            var descriptor = new DyeInstance(icon, Component.m_237115_(def.translation()),
                data -> data.getComponent().m_6881_().m_130938_(style -> style.m_178520_(
                    color(def.swatch(), data.getColorOne(), data.getColorTwo(), def.periodTicks()) & 0xFFFFFF)),
                data -> data.layer() == 1 ? color(def.swatch(), data.colorOne(), data.colorTwo(), def.periodTicks()) : -1,
                render -> RenderType.m_110473_(render.resourceLocation()));
            next.put(id, new Entry(def, descriptor));
        });
        entries = Map.copyOf(next);
    }

    /**
     * Share the current client level day tick across tooltip, item and garment renderers.
     * A garment can render without a wearer. It still uses the same world clock as an item.
     * An unavailable world or missing RGB endpoint uses the native primary value.
     */
    private static int color(DyeEffects.Color selector, int primary, int secondary, int period) {
        if (selector == DyeEffects.Color.PRIMARY) return primary;
        if (selector == DyeEffects.Color.SECONDARY) return secondary;
        var level = Minecraft.m_91087_().f_91073_;
        if (level == null || !nativeRgb(primary) || !nativeRgb(secondary)) return primary;
        int half = period / 2;
        int phase = Math.floorMod(level.m_46468_(), period);
        int weight = Math.min(phase, period - phase);
        // Blend each channel with nearest-integer rounding. Bounded period keeps products in int range.
        return (primary & 0xFF000000) | (blend(primary >> 16, secondary >> 16, weight, half) << 16)
            | blend(primary >> 8, secondary >> 8, weight, half) << 8
            | blend(primary, secondary, weight, half);
    }

    /** Native bottle colors are opaque ARGB. Some native garment callers supply plain RGB. */
    private static boolean nativeRgb(int packed) {
        int alpha = packed >>> 24;
        return alpha == 0 || alpha == 255;
    }

    private static int blend(int primary, int secondary, int weight, int half) {
        return ((primary & 255) * (half - weight) + (secondary & 255) * weight + half / 2) / half;
    }

    /** Called only after the native lookup found its default. Exact native or third-party entries keep ownership. */
    public static DyeInstance descriptor(String name, DyeInstance fallback) {
        var entry = name == null ? null : entries.get(name);
        return entry == null ? fallback : entry.presentation();
    }

    /**
     * Resolve the same owner's garment tint and packed light. The native render type still
     * receives the original texture, model, context and glint. Invalid stored light uses ambient.
     */
    public static Pair<Integer,Integer> garment(String name, int primary, int secondary, int light, int ambient) {
        var entry = name == null ? null : entries.get(name);
        if (entry == null || DyeTypeRegistry.getDyeType(name) != entry.presentation()) return null;
        // These are the block and sky coordinates of the vanilla lightmap, each in 0–15.
        int packed = entry.def().storedLight() && light >= 0 && light <= 15 ? (light << 4) | (light << 20) : ambient;
        return new Pair<>(color(entry.def().garment(), primary, secondary, entry.def().periodTicks()), packed);
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
