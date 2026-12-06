package dev.kumo.weaversjs.mixin;

import dev.kumo.weaversjs.ClientVisualOptions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xox.labvorty.weaversparadise.gui.menu.DyeingMenu;
import xox.labvorty.weaversparadise.gui.screen.DyeingScreen;
import xox.labvorty.weaversparadise.items.clothing.CottonCropTopLongSleevedItem;
import xox.labvorty.weaversparadise.model.UpperWearModel;
import xox.labvorty.weaversparadise.renderers.helpers.SingleSidedClothingRenderingData;
import xox.labvorty.weaversparadise.renderers.models.UpperwearModelRenderer;

/**
 * Weavers Paradise 1.6.4.1 omits the crop top in the central preview's type dispatch.
 * Add its native model to the existing buffer immediately before the screen flushes it.
 * The screen's result stack, rotation and position come from the same values used by
 * its other upperwear previews. The menu continues to own preview and paid delivery.
 */
@Mixin(value = DyeingScreen.class, remap = false)
abstract class CropBarrelPreview extends AbstractContainerScreen<DyeingMenu> {
    @Shadow @Final private static UpperWearModel<?> upperWearModel;
    @Shadow @Final private Player player;
    @Shadow private ItemStack itemStack;
    @Shadow private float modelYaw;

    protected CropBarrelPreview(DyeingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Inject(method = "m_88315_", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;m_109911_()V"), require = 1)
    private void weaversjs$cropTop(GuiGraphics gui, int mouseX, int mouseY, float partialTick, CallbackInfo callback) {
        if (!ClientVisualOptions.enabled(ClientVisualOptions.CROP)
                || !(itemStack.m_41720_() instanceof CottonCropTopLongSleevedItem crop)) return;
        var data = new SingleSidedClothingRenderingData(crop.getFlag(itemStack),
            crop.getItemMainColor(itemStack, 1), crop.getItemSecondaryColor(itemStack, 1),
            crop.getItemMainColor(itemStack, 2), crop.getItemSecondaryColor(itemStack, 2),
            crop.getItemDyeType(itemStack, 1), crop.getItemDyeType(itemStack, 2), crop.getStensilType(itemStack),
            crop.getItemLightValue(itemStack, 1), crop.getItemLightValue(itemStack, 2), "cotton",
            itemStack.m_41793_(), crop.getGlintColor(itemStack), crop.getAdditionalData(itemStack));
        var buffers = Minecraft.m_91087_().m_91269_().m_110104_();
        UpperwearModelRenderer.renderModel(buffers, upperWearModel, data, player, -36, 36, 36,
            0, 0, 0, getGuiLeft() + 88, getGuiTop() + 30, 50, 0, -modelYaw, 0,
            gui.m_280168_(), 15728880, UpperwearModelRenderer.Type.CROP_TOP_LONG_SLEEVED);
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
