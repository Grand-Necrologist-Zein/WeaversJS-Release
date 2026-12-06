package dev.kumo.weaversjs.mixin;

import dev.kumo.weaversjs.DyeTableSession;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xox.labvorty.weaversparadise.blocks.DyeingBarrelBlock;
import xox.labvorty.weaversparadise.blocks.entities.DyeingBarrelBlockEntity;

/** Weavers Paradise 1.6.4.1 opens its own anonymous menu provider on block use. Route enabled
 * barrels through the same block-entity provider used by programmatic server menu opens. The
 * enabled menu derives its preview from the exact physical supplies. */
@Mixin(value=DyeingBarrelBlock.class,remap=false)
abstract class BarrelOwnership {
    @Inject(method="m_6227_",at=@At("HEAD"),cancellable=true,require=1)
    private void weaversjs$open(BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> ci) {
        if (player instanceof ServerPlayer p && DyeTableSession.barrelEnabled(p.m_20194_())
                && level.m_7702_(pos) instanceof DyeingBarrelBlockEntity barrel) {
            NetworkHooks.openScreen(p,barrel,pos);
            ci.setReturnValue(InteractionResult.SUCCESS);
        }
    }

    /** The native tick also ejects unused supplies. A virtual quote must never eject or debit.
     * Keep the scheduled heartbeat so switching back to native mode after restart works. */
    @Inject(method="m_213897_",at=@At("HEAD"),cancellable=true,require=1)
    private void weaversjs$maintenance(BlockState state, ServerLevel level, BlockPos pos,
            RandomSource random, CallbackInfo ci) {
        if (DyeTableSession.barrelEnabled(level.m_7654_())) {
            level.m_186460_(pos,state.m_60734_(),1);
            ci.cancel();
        }
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
