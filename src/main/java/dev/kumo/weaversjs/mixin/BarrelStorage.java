package dev.kumo.weaversjs.mixin;

import dev.kumo.weaversjs.DyeTableSession;
import dev.kumo.weaversjs.SettledBarrelMenu;
import io.netty.buffer.Unpooled;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xox.labvorty.weaversparadise.blocks.entities.DyeingBarrelBlockEntity;

/** Select the authoritative menu at the pinned native factory. A historical native save may
 * contain an unpaid preview. Clear only that derived cell on load before automation can see it. */
@Mixin(value=DyeingBarrelBlockEntity.class,remap=false)
abstract class BarrelStorage {
    @Inject(method="m_6555_",at=@At("HEAD"),cancellable=true,require=1)
    private void weaversjs$menu(int id, Inventory inv, CallbackInfoReturnable<AbstractContainerMenu> ci) {
        if (!DyeTableSession.barrelEnabled(inv.f_35978_.m_20194_())) return;
        var barrel=(DyeingBarrelBlockEntity)(Object)this;
        var data=new FriendlyByteBuf(Unpooled.buffer());
        try { ci.setReturnValue(new SettledBarrelMenu(id,inv,data.m_130064_(barrel.m_58899_()))); }
        finally { data.release(); }
    }

    @Inject(method="m_142466_",at=@At("RETURN"),require=1)
    private void weaversjs$discardDerived(CompoundTag tag, CallbackInfo ci) {
        if (DyeTableSession.barrelDuringLoad())
            ((BarrelCells)this).weaversjs$cells().set(1,ItemStack.f_41583_);
    }

    /** Keep the native 13 indices sbarrel for the sampling wrapper while excluding the
     * virtual cell from sided transfers and generic container insertion. */
    @Inject(method={"m_7155_","m_7157_"},at=@At("HEAD"),cancellable=true,require=2)
    private void weaversjs$side(int index, ItemStack stack, net.minecraft.core.Direction side,
                                CallbackInfoReturnable<Boolean> ci) {
        if (index==1 && weaversjs$serverOwnsBarrel()) ci.setReturnValue(false);
    }

    @Inject(method="m_7013_",at=@At("HEAD"),cancellable=true,require=1)
    private void weaversjs$insert(int index, ItemStack stack, CallbackInfoReturnable<Boolean> ci) {
        if (index==1 && weaversjs$serverOwnsBarrel()) ci.setReturnValue(false);
    }

    @org.spongepowered.asm.mixin.Unique
    private boolean weaversjs$serverOwnsBarrel() {
        var level=((DyeingBarrelBlockEntity)(Object)this).m_58904_();
        return level!=null && DyeTableSession.barrelEnabled(level.m_7654_());
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
