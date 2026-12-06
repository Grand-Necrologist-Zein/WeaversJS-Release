package dev.kumo.weaversjs;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;

/** Physical-client adapter. A disconnected or replaced listener never supplies old server rules. */
final class ClientDurability {
    private ClientDurability() {}

    static void register() {
        java.util.function.Supplier<net.minecraft.network.Connection> connection = () -> {
            var listener = Minecraft.m_91087_().m_91403_();
            return listener == null ? null : listener.m_104910_();
        };
        DurabilitySession.clientConnection(connection);
        AbilityPolicy.clientConnection(connection);
        MinecraftForge.EVENT_BUS.addListener(ClientDurability::logout);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, ClientDurability::showExhausted);
    }

    private static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        DurabilitySession.clearRemote(event.getConnection());
        AbilityPolicy.clearRemote(event.getConnection());
    }

    /**
     * The Forge tooltip event supplies display components after vanilla has
     * read the stack. Replace its durability line by translation key so the
     * result also works outside English. A normal tooltip has no such line,
     * so append the exhausted status there. Neither path writes stack state.
     */
    private static void showExhausted(ItemTooltipEvent event) {
        var stack = event.getItemStack();
        int capacity = DurabilitySession.capacity(stack.m_41720_(), stack);
        if (capacity <= 0 || stack.m_41773_() < capacity) return;
        var exhausted = Component.m_237110_("item.durability", 0, capacity)
            .m_7220_(Component.m_264568_("tooltip.weaversjs.exhausted", " (exhausted)"));
        var lines = event.getToolTip();
        for (int i = 0; i < lines.size(); i++) {
            var line = lines.get(i);
            if (line.m_214077_() instanceof TranslatableContents text && text.m_237508_().equals("item.durability")) {
                lines.set(i, exhausted.m_6270_(line.m_7383_()));
                return;
            }
        }
        lines.add(exhausted);
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
