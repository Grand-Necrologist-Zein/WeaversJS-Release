package dev.kumo.weaversjs;

import com.mojang.logging.LogUtils;
import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventHandler;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import org.slf4j.Logger;

/** Bridges proven native writes to the KubeJS server event bus after the workstation tick. */
public final class ManufacturingEvents {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final EventGroup GROUP = EventGroup.of("WeaversEvents");
    private static final EventHandler DYEING = GROUP.server("dyeingCompleted", () -> DyeingCompletedEvent.class);
    private static final EventHandler DYEMAKING = GROUP.server("dyemakingCompleted", () -> DyemakingCompletedEvent.class);
    private static final EventHandler SPINNING = GROUP.server("spinningCompleted", () -> ManufacturingCompletedEvent.class);
    private static final EventHandler CLOTH = GROUP.server("clothcraftingCompleted", () -> ManufacturingCompletedEvent.class);

    // Each deque belongs to its server thread. The map allows independent
    // integrated lifetimes to be removed cleanly without sharing their events.
    private static final Map<MinecraftServer, ArrayDeque<Dispatch>> PENDING = new ConcurrentHashMap<>();

    private ManufacturingEvents() {}

    static void registerScripts() { GROUP.register(); }

    /** Forge posts END after the logical server's level work, including native hopper delivery. */
    static void registerForge() {
        MinecraftForge.EVENT_BUS.addListener(ManufacturingEvents::dispatch);
        MinecraftForge.EVENT_BUS.addListener(ManufacturingEvents::stopped);
    }

    public static boolean observesCloth() { return !IntegrityCompletion.active() && hasClothListeners(); }

    static boolean hasClothListeners() { return CLOTH.hasListeners(); }

    /** The companion already proved the physical commit and retired its journal before this call. */
    static void authoritative(MinecraftServer server, ManufacturingCompletedEvent snapshot) {
        PENDING.computeIfAbsent(server, key -> new ArrayDeque<>()).addLast(new Dispatch(CLOTH, snapshot));
    }

    /** Check the actual selected spool slot after its write. Other ticks never call this entry point. */
    public static void spinning(ServerLevel level, BlockPos pos, ResourceLocation recipe,
                                ItemStack written, ItemStack stored) {
        if (!SPINNING.hasListeners()) return;
        if (written.m_41619_() || stored.m_41619_() || written.m_41613_() != 1
            || stored.m_41613_() != 1 || !ItemStack.m_150942_(written, stored)) return;
        enqueue(level, SPINNING, new ManufacturingCompletedEvent("spinning_jenny",
            level.m_46472_().m_135782_(), pos, recipe, stored, List.of(), null));
    }

    /** The caller verified the committed queue before it could be drained by automation. */
    static void cloth(ServerLevel level, BlockPos pos, ResourceLocation recipe, ItemStack product,
                      ItemStack returned, int score) {
        enqueue(level, CLOTH, new ManufacturingCompletedEvent("clothcrafting_station",
            level.m_46472_().m_135782_(), pos, recipe, product,
            returned.m_41619_() ? List.of() : List.of(returned), score));
    }

    /** The settlement service has already verified every physical residual and delivery. */
    static void dyeing(MinecraftServer server, BarrelSettlement.Receipt receipt) {
        if (DYEING.hasListeners()) PENDING.computeIfAbsent(server, key -> new ArrayDeque<>())
            .addLast(new Dispatch(DYEING, new DyeingCompletedEvent(receipt)));
    }

    static void dyemaking(MinecraftServer server, DyeTableSettlement.Receipt receipt) {
        if (DYEMAKING.hasListeners()) PENDING.computeIfAbsent(server, key -> new ArrayDeque<>())
            .addLast(new Dispatch(DYEMAKING, new DyemakingCompletedEvent(receipt)));
    }

    private static void enqueue(ServerLevel level, EventHandler handler, ManufacturingCompletedEvent event) {
        PENDING.computeIfAbsent(level.m_7654_(), server -> new ArrayDeque<>()).addLast(new Dispatch(handler, event));
    }

    private static void dispatch(TickEvent.ServerTickEvent tick) {
        if (tick.phase != TickEvent.Phase.END) return;
        var batch = PENDING.remove(tick.getServer());
        if (batch == null) return;
        // Remove the batch before calling scripts. A failure is never retried,
        // and an unrelated later notification can still run.
        for (var entry : batch) {
            try {
                if (entry.handler.hasListeners()) entry.handler.post(entry.event);
            } catch (RuntimeException exception) {
                LOGGER.warn("[WeaversJS] Manufacturing observer failed after commit for {}", entry.handler, exception);
            }
        }
    }

    private static void stopped(ServerStoppedEvent event) { PENDING.remove(event.getServer()); }

    /** A failed observation is skipped; it must never interrupt the original workstation. */
    public static void observationFailed(RuntimeException exception) {
        LOGGER.warn("[WeaversJS] Could not verify a native manufacturing observation", exception);
    }

    private record Dispatch(EventHandler handler, dev.latvian.mods.kubejs.event.EventJS event) {}
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
