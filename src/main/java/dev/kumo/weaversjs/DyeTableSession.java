package dev.kumo.weaversjs;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Owns one restart-only policy for all native tables in a logical server. The legacy
 * notification has no menu session, so a per-view toggle could never safely retire it. */
public final class DyeTableSession {
    static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, "weaversjs");
    static final RegistryObject<MenuType<SettledDyeMenu>> MENU = MENUS.register("dyemaking",
        () -> IForgeMenuType.create(SettledDyeMenu::new));
    static final RegistryObject<MenuType<SettledBarrelMenu>> BARREL = MENUS.register("dyeing",
        () -> IForgeMenuType.create(SettledBarrelMenu::new));
    private static volatile MinecraftServer barrelOwner;
    private static final String VERSION = "3";
    private static final net.minecraftforge.network.simple.SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        ResourceLocation.fromNamespaceAndPath("weaversjs", "dye_table"), () -> VERSION, VERSION::equals, VERSION::equals);
    private static volatile MinecraftServer owner;

    private DyeTableSession() {}

    /** Fixed-size intentions carry the displayed quote identifier. Product, prices and coordinates
     * are resolved from the sender's active server menu. Forge enforces the play direction. */
    static void register() {
        MinecraftForge.EVENT_BUS.addListener(DyeTableSession::start);
        MinecraftForge.EVENT_BUS.addListener(DyeCosts::start);
        MinecraftForge.EVENT_BUS.addListener(DyeVessels::start);
        MinecraftForge.EVENT_BUS.addListener(DyeTableSession::stop);
        MinecraftForge.EVENT_BUS.addListener(DyeTableSession::reload);
        CHANNEL.messageBuilder(Intent.class, 0, NetworkDirection.PLAY_TO_SERVER)
            .encoder((v,b) -> { b.writeInt(v.menu); b.m_130077_(v.token); b.writeBoolean(v.inventory); })
            .decoder(Intent::decode).consumerMainThread((v,ctx) -> {
                ServerPlayer p = ctx.get().getSender();
                if (p != null && p.f_36096_ instanceof SettledDyeMenu m && m.f_38840_ == v.menu)
                    m.resolve(p, v.token, v.inventory);
                else if (p != null && p.f_36096_ instanceof SettledBarrelMenu m && m.f_38840_ == v.menu)
                    m.resolve(p, v.token, v.inventory);
            }).add();
    }

    private static void start(ServerAboutToStartEvent event) {
        owner = selected("weaversjs-dye-table.txt") ? event.getServer() : null;
        barrelOwner = selected("weaversjs-dye-barrel.txt") ? event.getServer() : null;
    }

    /** Independent restart-only settings keep stock stations available on the same installation. */
    private static boolean selected(String name) {
        var file = FMLPaths.CONFIGDIR.get().resolve(name);
        if (Files.notExists(file)) return false;
        try (var stream = Files.newInputStream(file)) {
            byte[] bytes = stream.readNBytes(65);
            if (bytes.length > 64) throw new IllegalArgumentException("Station option exceeds 64 bytes");
            String mode = new String(bytes, StandardCharsets.UTF_8).trim();
            if (mode.equals("native")) return false;
            if (!mode.equals("authoritative")) throw new IllegalArgumentException("Expected native or authoritative");
            return true;
        } catch (IOException ex) { throw new IllegalStateException("Cannot read " + name, ex); }
    }

    private static void stop(ServerStoppedEvent event) {
        owner = null;
        barrelOwner = null;
        DyeCosts.stop();
        DyeVessels.stop();
        BarrelSettlement.stop();
        DyeTableSettlement.invalidate();
    }

    /** Rejoining players do not change definitions. A server-wide datapack sync invalidates
     * outstanding quotes even if two generations happen to produce identical colors. */
    private static void reload(OnDatapackSyncEvent event) {
        if (event.getPlayer() == null) {
            DyeTableSettlement.invalidate();
            BarrelSettlement.invalidate();
        }
    }

    public static boolean enabled(MinecraftServer server) { return server != null && server == owner; }

    /** A native block can deserialize before it has a level. Slot zero holds only derived
     * preview data. This flag is used solely to discard that cached value on load. */
    public static boolean enabledDuringLoad() { return owner != null; }

    public static boolean barrelEnabled(MinecraftServer server) { return server != null && server == barrelOwner; }
    public static boolean barrelDuringLoad() { return barrelOwner != null; }

    /** Forge sends this bounded opening data to the client when using the native block.
     * The position remains first because the native menu constructor consumes it. */
    public static void writeTableMenu(net.minecraft.core.BlockPos position, FriendlyByteBuf data) {
        data.m_130064_(position);
        DyeVessels.writeAdmission(data,DyeVessels.Role.VESSEL);
        DyeVessels.writeAdmission(data,DyeVessels.Role.FRESH_SOURCE);
    }

    static void request(int menu, UUID token, boolean inventory) { CHANNEL.sendToServer(new Intent(menu, token, inventory)); }

    private record Intent(int menu, UUID token, boolean inventory) {
        static Intent decode(FriendlyByteBuf b) {
            if (b.readableBytes() != 21) throw new IllegalArgumentException("Invalid dye table intent size");
            return new Intent(b.readInt(), b.m_130259_(), b.readBoolean());
        }
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
