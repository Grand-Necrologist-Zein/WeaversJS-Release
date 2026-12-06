package dev.kumo.weaversjs.mixin;

import dev.kumo.weaversjs.DyeTableSession;
import dev.kumo.weaversjs.DyeTableSettlement;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.items.wrapper.SidedInvWrapper;
import net.minecraftforge.network.NetworkHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xox.labvorty.weaversparadise.blocks.DyemakingBlock;
import xox.labvorty.weaversparadise.blocks.entities.DyemakingBlockEntity;

/** Weavers Paradise 1.6.4.1 opens its own anonymous menu provider on block use. Route enabled
 * tables through the same block-entity provider used by programmatic server menu opens. The
 * three scheduled writes cover fresh, secondary and invalid previews after native calculation. */
@Mixin(value=DyemakingBlock.class,remap=false)
abstract class DyeTablePreview {
    @Inject(method="m_6227_",at=@At("HEAD"),cancellable=true,require=1)
    private void weaversjs$open(BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> ci) {
        if (player instanceof ServerPlayer p && DyeTableSession.enabled(p.m_20194_())
                && level.m_7702_(pos) instanceof DyemakingBlockEntity table) {
            NetworkHooks.openScreen(p,table,buffer -> DyeTableSession.writeTableMenu(pos,buffer));
            ci.setReturnValue(InteractionResult.SUCCESS);
        }
    }

    @Inject(method="m_213897_",at=@At("HEAD"),require=1)
    private void weaversjs$capture(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (DyeTableSession.enabled(level.m_7654_()) && level.m_7702_(pos) instanceof DyemakingBlockEntity table)
            DyeTableSettlement.begin(table);
    }

    /** Four pinned native call sites read the pigments and three auxiliary cells. Only
     * the two vessel reads can use a detached sentinel, preserving the native product code. */
    @Redirect(method="m_213897_",at=@At(value="INVOKE",target="Lnet/minecraftforge/items/wrapper/SidedInvWrapper;getStackInSlot(I)Lnet/minecraft/world/item/ItemStack;"),require=4,allow=4)
    private ItemStack weaversjs$vesselReads(SidedInvWrapper storage, int slot, BlockState state,
            ServerLevel level, BlockPos pos, RandomSource random) {
        var input=storage.getStackInSlot(slot);
        return DyeTableSession.enabled(level.m_7654_()) ? DyeTableSettlement.nativeSample(slot,input) : input;
    }

    @Redirect(method="m_213897_",at=@At(value="INVOKE",target="Lnet/minecraftforge/items/wrapper/SidedInvWrapper;setStackInSlot(ILnet/minecraft/world/item/ItemStack;)V"),require=3,allow=3)
    private void weaversjs$virtual(SidedInvWrapper storage, int slot, ItemStack product, BlockState state,
            ServerLevel level, BlockPos pos, RandomSource random) {
        if (DyeTableSession.enabled(level.m_7654_())) {
            if (level.m_7702_(pos) instanceof DyemakingBlockEntity table && slot==0)
                DyeTableSettlement.publish(table,product);
        } else storage.setStackInSlot(slot,product);
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
