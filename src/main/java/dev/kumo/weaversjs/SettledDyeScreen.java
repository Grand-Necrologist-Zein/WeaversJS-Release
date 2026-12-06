package dev.kumo.weaversjs;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import xox.labvorty.weaversparadise.gui.screen.DyemakingScreen;

/** Client-only presentation for the version 3 table. The native background, controls and
 * tooltip stay in use. A quantity hint is drawn in the native label layer above the result. */
final class SettledDyeScreen extends DyemakingScreen {
    private final SettledDyeMenu settled;

    SettledDyeScreen(xox.labvorty.weaversparadise.gui.menu.DyemakingMenu menu, Inventory inventory, Component title) {
        super(menu,inventory,title);
        this.settled=(SettledDyeMenu)menu;
    }

    @Override protected void m_280003_(GuiGraphics graphics, int mouseX, int mouseY) {
        super.m_280003_(graphics,mouseX,mouseY);
        int quantity=settled.displayedQuantity();
        if (quantity>1) graphics.m_280430_(f_96547_,
            Component.m_237110_("gui.weaversjs.dye_batch",quantity),92,20,0xFFFFFF);
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
