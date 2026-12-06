package dev.kumo.weaversjs;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.InterModComms;
import net.minecraftforge.fml.event.lifecycle.InterModEnqueueEvent;
import net.minecraftforge.server.ServerLifecycleHooks;

/** Optional Forge IMC subscription. Only a compatible provider evaluates the v1 supplier. */
final class IntegrityCompletion {
    private static volatile boolean negotiated;
    private IntegrityCompletion() {}

    static void subscribe(InterModEnqueueEvent event) {
        InterModComms.sendTo("weaving_integrity", "clothcrafting_committed_v1", () -> {
            negotiated = true;
            return (Consumer<CompoundTag>) IntegrityCompletion::receive;
        });
    }

    /** Select one provider for the entire server lifetime, including script reloads. */
    static boolean active() { return negotiated; }

    /** Decode only detached v1 fields. A missing or malformed authoritative batch is never upgraded or retried. */
    private static void receive(CompoundTag data) {
        var server = ServerLifecycleHooks.getCurrentServer();
        if (!negotiated || server == null || !server.m_18695_() || !ManufacturingEvents.hasClothListeners()) return;
        if (data.m_128451_("version") != 1 || !data.m_128403_("actor") || !data.m_128403_("round")
            || !data.m_128425_("score", 3) || data.m_128451_("score") < 0 || !data.m_128425_("position", 4)
            || !data.m_128425_("recipe", 8) || !data.m_128425_("dimension", 8)) return;
        String origin = data.m_128461_("origin");
        if (!origin.equals("live_start") && !origin.equals("preexisting_active")) return;
        var product = readStack(data, "product");
        if (product.m_41619_()) return;
        var returned = readStack(data, "returned");
        if ((data.m_128441_("returned") || data.m_128441_("returnedCount")) && returned.m_41619_()) return;
        var snapshot = new ManufacturingCompletedEvent("clothcrafting_station", new ResourceLocation(data.m_128461_("dimension")),
            BlockPos.m_122022_(data.m_128454_("position")), new ResourceLocation(data.m_128461_("recipe")),
            product, returned.m_41619_() ? List.of() : List.of(returned), data.m_128451_("score"),
            data.m_128342_("actor"), data.m_128342_("round"), origin);
        ManufacturingEvents.authoritative(server, snapshot);
    }

    private static ItemStack readStack(CompoundTag data, String role) {
        var stack = ItemStack.m_41712_(data.m_128469_(role));
        if (!data.m_128425_(role + "Count", 3)) return ItemStack.f_41583_;
        stack.m_41764_(data.m_128451_(role + "Count"));
        return stack;
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
