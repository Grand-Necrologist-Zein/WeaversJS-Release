package dev.kumo.weaversjs;

import dev.latvian.mods.kubejs.item.ItemBuilder;
import dev.latvian.mods.kubejs.registry.RegistryInfo;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import xox.labvorty.weaversparadise.items.stencil.Stencil;

/** Builds the actual native stencil subclass required by both barrel slot predicates. */
public final class StencilBuilder extends ItemBuilder {
    private static final String BUILDER_TYPE = "weaversjs:stencil";
    private final List<Target> targets = new ArrayList<>();

    static void register() {
        var current = RegistryInfo.ITEM.types.get(BUILDER_TYPE);
        if (current != null) throw new IllegalStateException("Occupied KubeJS builder type " + BUILDER_TYPE);
        RegistryInfo.ITEM.addType(BUILDER_TYPE, StencilBuilder.class, StencilBuilder::new);
    }

    /** Keep the stock stencil's one-item, reusable behavior and inherit ordinary KubeJS asset methods. */
    public StencilBuilder(ResourceLocation id) {
        super(id);
        unstackable();
    }

    /**
     * Queue an exact garment and a pair of complementary texture masks. Forge resolves the
     * target after item registration so validation does not depend on script file order.
     *
     * @param garmentId registered Weavers garment item
     * @param base base-region PNG location, including textures/ and .png
     * @param overlay stencil-region PNG location, including textures/ and .png
     * @return this builder for additional garments or ordinary KubeJS item properties
     */
    public StencilBuilder garment(String garmentId, String base, String overlay) {
        targets.add(new Target(garmentId, "", base, overlay));
        return this;
    }

    @Override
    public Item createObject() {
        String namespace = id.m_135827_();
        if (namespace.equals("minecraft") || namespace.equals("weaversparadise") || namespace.equals("weaversjs"))
            throw new IllegalArgumentException("Use a pack-owned item namespace for " + id);
        int targetLimit = StencilRegistration.targetLimit();
        if (maxStackSize != 1 || maxDamage > 0 || targets.isEmpty() || targets.size() > targetLimit)
            throw new IllegalArgumentException("A stencil requires 1–" + targetLimit
                + " associations, stack size one and no durability: " + id);
        // The native texture registry joins keys with ':'. Keep the full item identity
        // without adding that delimiter to the stored stencil string.
        return new AuthoredStencil(createItemProperties(), "weaversjs/" + namespace + "/" + id.m_135815_(),
            List.copyOf(targets));
    }

    /**
     * Bind one named native shape or region. Supply all variants belonging to the
     * garment before common setup, because barrel eligibility covers the entire item.
     * @param garmentId exact native item ID
     * @param variant native association selector from the layout catalogue
     * @param base base-region mask resource
     * @param overlay stencil-region mask resource
     * @return this builder for the remaining associations
     */
    public StencilBuilder garmentVariant(String garmentId, String variant, String base, String overlay) {
        if (variant == null || variant.isEmpty()) throw new IllegalArgumentException("Expected a named stencil variant");
        targets.add(new Target(garmentId, variant, base, overlay));
        return this;
    }

    record Target(String garmentId, String variant, String base, String overlay) {}

    /** Gives the native tooltip and barrel one persistent identity on each physical side. */
    static final class AuthoredStencil extends Stencil {
        final String key;
        final List<Target> targets;

        AuthoredStencil(Properties props, String key, List<Target> targets) {
            super(props);
            this.key = key;
            this.targets = targets;
        }

        @Override public String getType() { return key; }
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
