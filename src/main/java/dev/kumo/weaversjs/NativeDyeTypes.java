package dev.kumo.weaversjs;

import java.util.Set;

/**
 * Common-side identities of the default descriptor and named built-ins in Weavers Paradise
 * 1.6.4.1. Its actual render registry is initialized on the client. Keep names here so a
 * dedicated server can validate and synchronize recipes without referencing a renderer.
 * The fixture compares every entry with the native registry on a connected client.
 */
final class NativeDyeTypes {

    private static final Set<String> NAMES = Set.of(
        "default", "rainbow", "ender", "sculk", "biome", "glowstone", "redstone", "lamp", "speed",
        "height_bedrock", "height_sea", "pride", "asexual", "aromantic", "aroace", "agender",
        "bisexual", "demiboy", "demigender", "demigirl", "gay", "genderfluid", "genderqueer",
        "intersex", "lesbian", "nonbinary", "pansexual", "trans", "transfeminine", "transmasculine",
        "polychromatic", "invisible", "static", "crystal", "negative", "true_negative", "nebula",
        "colored_sculk", "hunger", "health", "day_time", "colored_day_time", "starfall",
        "chromatic_aberration", "boykisser", "forcefield", "hypnotic", "pride_tie_dye",
        "asexual_tie_dye", "aromantic_tie_dye", "aroace_tie_dye", "agender_tie_dye",
        "bisexual_tie_dye", "demiboy_tie_dye", "demigender_tie_dye", "demigirl_tie_dye", "gay_tie_dye",
        "genderfluid_tie_dye", "genderqueer_tie_dye", "intersex_tie_dye", "lesbian_tie_dye",
        "nonbinary_tie_dye", "pansexual_tie_dye", "trans_tie_dye", "transfeminine_tie_dye",
        "transmasculine_tie_dye"
    );

    private NativeDyeTypes() {}

    /** Both writing APIs accept the same pinned vocabulary. Stored names can still be inspected independently. */
    static boolean supports(String name) { return NAMES.contains(name); }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
