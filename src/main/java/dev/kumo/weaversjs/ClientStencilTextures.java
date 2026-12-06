package dev.kumo.weaversjs;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import xox.labvorty.weaversparadise.data.texture.ItemTexture;

/** Physical-client asset validation, paired with the native garment texture lookup hook. */
public final class ClientStencilTextures {
    private static volatile Map<StencilRegistration.Key,ItemTexture> available = Map.of();

    private ClientStencilTextures() {}

    static void register(IEventBus bus) {
        bus.addListener(ClientStencilTextures::registerReloadListener);
    }

    private static void registerReloadListener(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) ClientStencilTextures::reload);
    }

    /**
     * A resource reload can change bytes or remove files. Publish both validated masks together
     * so frames never combine a custom base with the stock overlay or the missing-texture sprite.
     */
    private static void reload(ResourceManager resources) {
        var next = new HashMap<StencilRegistration.Key,ItemTexture>();
        StencilRegistration.textures().forEach((key, masks) -> {
            if (!available(resources, masks.base(), masks.width(), masks.height()) || !available(resources, masks.overlay(), masks.width(), masks.height())) {
                LogUtils.getLogger().warn("[WeaversJS] Missing or invalid stencil masks for {}. Using native default.", key);
                return;
            }
            next.put(key, new ItemTexture(key.renderer(), key.stencil(), key.material(),
                masks.base(), masks.overlay(), true));
        });
        available = Map.copyOf(next);
    }

    private static boolean available(ResourceManager resources, ResourceLocation path, int width, int height) {
        try (var stream = resources.m_215595_(path); var image = NativeImage.m_85058_(stream)) {
            return image.m_84982_() == width && image.m_85084_() == height;
        } catch (IOException | IllegalArgumentException error) {
            return false;
        }
    }

    /** The pinned native lookup has already resolved any exact association owned by another add-on. */
    public static ItemTexture resolve(String renderer, String stencil, String material, ItemTexture nativeResult) {
        if (stencil == null || !stencil.startsWith("weaversjs/") || nativeResult == null
                || !nativeResult.getStencil().equals("default"))
            return nativeResult;
        return available.getOrDefault(new StencilRegistration.Key(renderer, stencil, material), nativeResult);
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
