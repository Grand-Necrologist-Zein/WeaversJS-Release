package dev.kumo.weaversjs;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashSet;
import java.util.Set;
import net.minecraftforge.fml.loading.FMLPaths;

/** Restart-only opt-ins for independent, pinned native presentation corrections. */
public final class ClientVisualOptions {
    public static final String SHIRTS = "shirt_shapes";
    public static final String CROP = "crop_top_barrel_preview";
    public static final String JEI = "jei_recipe_terms";
    private static Set<String> enabled = Set.of();

    private ClientVisualOptions() {}

    /**
     * The physical client reads one small UTF-8 file during setup. A spelling error fails
     * setup visibly, since silently falling back can make matched packs look different.
     */
    static void load() {
        var path = FMLPaths.CONFIGDIR.get().resolve("weaversjs-visual-fixes.txt");
        if (Files.notExists(path)) return;
        try (var input = Files.newInputStream(path)) {
            byte[] bytes = input.readNBytes(257);
            if (bytes.length > 256) throw new IllegalArgumentException("Visual options exceed 256 bytes");
            var next = new HashSet<String>();
            for (String line : new String(bytes, StandardCharsets.UTF_8).lines().toList()) {
                String key = line.strip();
                if (key.isEmpty()) continue;
                if ((!key.equals(SHIRTS) && !key.equals(CROP) && !key.equals(JEI)) || !next.add(key))
                    throw new IllegalArgumentException("Unknown or repeated visual option " + key);
            }
            enabled = Set.copyOf(next);
        } catch (IOException | IllegalArgumentException problem) {
            throw new IllegalStateException("Invalid weaversjs-visual-fixes.txt", problem);
        }
    }

    /** At render time, check the immutable set without touching the filesystem. */
    public static boolean enabled(String option) { return enabled.contains(option); }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
