package dev.kumo.weaversjs;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.fml.loading.FMLPaths;

/** Restart-only adjustment to an already approved native heal. The native owner still
 * chooses the equipment, enchantment level and final damage used for the calculation. */
public final class VampirismPolicy {
    private static final String FILE = "weaversjs-vampirism.txt";
    private static volatile Session current;

    private VampirismPolicy() {}

    private record Session(MinecraftServer server, int percent) {}

    /** The Forge game bus supplies the logical server's start and stop boundaries on both
     * dedicated and integrated runtimes. Clients need only the ordinary health update. */
    static void register() {
        MinecraftForge.EVENT_BUS.addListener(VampirismPolicy::start);
        MinecraftForge.EVENT_BUS.addListener(VampirismPolicy::stop);
    }

    private static void start(ServerStartingEvent event) {
        var path=FMLPaths.CONFIGDIR.get().resolve(FILE);
        if (Files.notExists(path)) return;
        try (var input=Files.newInputStream(path)) {
            byte[] bytes=input.readNBytes(17);
            if (bytes.length>16) throw new IllegalArgumentException("Vampirism option exceeds 16 bytes");
            String value=new String(bytes,StandardCharsets.UTF_8).trim();
            if (!value.matches("0|[1-9][0-9]{0,2}") || Integer.parseInt(value)>200)
                throw new IllegalArgumentException("Expected a Vampirism healing percentage from 0 to 200");
            current=new Session(event.getServer(),Integer.parseInt(value));
        } catch (IOException | RuntimeException problem) {
            throw new IllegalStateException("Invalid " + FILE,problem);
        }
    }

    private static void stop(ServerStoppedEvent event) {
        var policy=current;
        if (policy!=null && policy.server()==event.getServer()) current=null;
    }

    /** Keep the exact original float when no adjustment is active. Zero avoids submitting
     * a healing event at all. All positive requests use ordinary Forge health processing. */
    public static void heal(Player player, float nativeAmount) {
        var policy=current;
        if (policy==null || player.m_20194_()!=policy.server() || policy.percent()==100) {
            player.m_5634_(nativeAmount);
        } else if (policy.percent()>0) {
            player.m_5634_(nativeAmount * (policy.percent()/100.0F));
        }
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
