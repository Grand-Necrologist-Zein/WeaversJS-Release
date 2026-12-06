package dev.kumo.weaversjs.mixin;

import dev.kumo.weaversjs.ArmorBoxNetwork;
import dev.kumo.weaversjs.ArmorBoxOpening;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xox.labvorty.weaversparadise.items.armor.ArmorLootboxItem;

/** Only the pinned Weavers Paradise 1.6.4.1 armor box owns these two overrides. At HEAD
 * the native random selection and Forge inventory-or-drop call have not run. The fixture
 * compares both hands and the six-entry stock tooltip against this opt-in path. */
@Mixin(value=ArmorLootboxItem.class,remap=false)
abstract class ArmorBoxUse {
    @Inject(method="m_7203_",at=@At("HEAD"),cancellable=true,require=1,allow=1)
    private void weaversjs$open(Level level,Player actor,InteractionHand hand,CallbackInfoReturnable<InteractionResultHolder<ItemStack>> call) {
        var box=actor.m_21120_(hand);
        if (!ArmorBoxOpening.selected(box)) return;
        if (level.f_46443_) ArmorBoxNetwork.predict(actor,hand);
        else if (actor instanceof ServerPlayer serverPlayer) ArmorBoxOpening.offer(serverPlayer,hand);
        call.setReturnValue(InteractionResultHolder.m_19092_(box,level.f_46443_));
    }

    /** Native item super adds no lines in this version. Vanilla name, lore, enchantments
     * and other tooltip providers still run outside this one stock-catalogue method. */
    @Inject(method="m_7373_",at=@At("HEAD"),cancellable=true,require=1,allow=1)
    private void weaversjs$describe(ItemStack box,Level level,List<Component> lines,TooltipFlag flag,CallbackInfo call) {
        if (!ArmorBoxOpening.selected(box)) return;
        lines.add(Component.m_264568_("tooltip.weaversjs.armor_box","Pack-defined contents"));
        call.cancel();
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
