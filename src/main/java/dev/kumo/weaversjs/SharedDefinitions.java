package dev.kumo.weaversjs;

import com.mojang.logging.LogUtils;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;

/**
 * Advertises the two immutable definition families through Forge's ordinary channel list.
 * Both sides use the same strict comparison for the list ping and login negotiation. These
 * channels have no messages. Separate names let a mismatch identify the responsible file
 * or startup builder without sending scripts, paths, textures or arbitrary strings.
 */
final class SharedDefinitions {
    private SharedDefinitions() {}

    /** Run on the common setup queue only after both registries have resolved. Forge captures
     * the supplier's value when the channel is registered, so an early empty value is unsafe. */
    static void register(String effects, String stencils) {
        requireMatch("dye_definitions", effects);
        requireMatch("stencil_definitions", stencils);
    }

    /** The contract revision covers the envelope; each canonical document also has its own
     * format header. A peer missing the channel must not interpret authored identities. */
    private static void requireMatch(String name, String digest) {
        String version = "1." + digest;
        NetworkRegistry.newSimpleChannel(new ResourceLocation("weaversjs", name),
            () -> version, version::equals, version::equals);
        LogUtils.getLogger().info("[WeaversJS] Required shared {} {}", name, version);
    }

    /** Stable UTF-8 canonical bytes are independent of platform encoding and JSON formatting. */
    static String digest(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("Java 17 requires SHA-256", impossible);
        }
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
