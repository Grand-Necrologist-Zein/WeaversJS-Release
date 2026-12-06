package dev.kumo.weaversjs;

import com.mojang.logging.LogUtils;
import dev.latvian.mods.kubejs.event.EventGroup;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;

/** Coordinates one optional opening on the logical server. A vanilla interaction grants
 * a short-lived challenge bound to the actual hand object. Only the matching client's
 * confirmation may roll. No inventory code runs on a network thread. */
public final class ArmorBoxOpening {
    private static final TagKey<Item> ENABLED = TagKey.m_203882_(Registries.f_256913_,new ResourceLocation("weaversjs","custom_armor_lootbox"));
    private static final EventGroup EVENTS = EventGroup.of("WeaversLootboxEvents");
    private static final dev.latvian.mods.kubejs.event.EventHandler OPENED = EVENTS.server("opened", () -> LootboxOpenedEvent.class);
    private static final Map<UUID,Claim> PENDING = new HashMap<>();
    private static final Set<UUID> BUSY = new HashSet<>();

    static void scripts() { EVENTS.register(); }
    static void register() {
        ArmorBoxNetwork.register();
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> PENDING.remove(e.getEntity().m_20148_()));
        MinecraftForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> {
            PENDING.clear(); BUSY.clear(); ArmorBoxTable.clear();
        });
    }

    /** The native item mixin is the sole entry point. Additional tag members acquire no behavior. */
    public static boolean selected(ItemStack box) { return box.m_150930_(xox.labvorty.weaversparadise.init.WeaversParadiseItems.ARMOR_LOOTBOX.get()) && box.m_204117_(ENABLED); }

    /** Snapshot the original game-owned object, including metadata and count. Equal replacements
     * after the challenge still invalidate it. No roll or item debit occurs here. */
    public static void offer(ServerPlayer actor,InteractionHand hand) {
        UUID id=actor.m_20148_();
        var level=actor.m_284548_();
        var box=actor.m_21120_(hand);
        if (SettlementFaults.blocked(SettlementFaults.box(id))) { message(actor,"Opening disabled pending inventory reconciliation"); return; }
        if (BUSY.contains(id) || !eligible(actor,box)) return;
        var table=ArmorBoxTable.current(level.m_7654_());
        if (table==null) { message(actor,"Armor lootbox contents unavailable"); return; }
        long tick=level.m_46467_();
        var old=PENDING.get(id);
        if (old!=null && old.matches(actor) && old.hand==hand && tick<old.expires) return;
        var claim=new Claim(UUID.randomUUID(),actor,hand,selectedSlot(actor,hand),box,box.m_41777_(),table,
            actor.m_150110_().f_35937_,tick+40,level);
        PENDING.put(id,claim);
        ArmorBoxNetwork.challenge(actor,claim.token,hand,claim.slot,fingerprint(box));
    }

    static byte[] fingerprint(ItemStack stack) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(stack.serializeNBT().toString().getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException impossible) { throw new AssertionError(impossible); }
    }

    private static int selectedSlot(ServerPlayer p,InteractionHand hand) {
        return hand==InteractionHand.MAIN_HAND ? p.m_150109_().f_35977_ : 40;
    }
    private static boolean eligible(ServerPlayer p,ItemStack box) {
        return p.m_6084_() && !p.m_5833_() && !box.m_41619_() && selected(box)
            && p.f_36096_==p.f_36095_ && !p.m_36335_().m_41519_(box.m_41720_());
    }

    /** Remove the challenge before rolling. Replays, including a retry after insufficient
     * room, cannot roll this claim again. A new player gesture can obtain a new challenge. */
    static void confirm(ServerPlayer actor,UUID token) {
        var id=actor.m_20148_();
        var c=PENDING.get(id);
        if (c==null || !c.token.equals(token)) return;
        PENDING.remove(id);
        if (SettlementFaults.blocked(SettlementFaults.box(id)) || !c.matches(actor) || !BUSY.add(id)) return;
        boolean writing=false;
        try {
            var inventory = actor.m_150109_();
            var cells = inventory.f_35974_;
            var menu = actor.f_36096_;
            var cursor = menu.m_142621_().m_41777_();
            var offhand = actor.m_21120_(InteractionHand.OFF_HAND).m_41777_();
            if (!DyeCommit.fixed(cells,36) || !ArmorBoxTable.hasRoom(c.table,cells,c.slot)) {
                message(actor,"Insufficient guaranteed reward space. Box retained."); return;
            }
            var before=cells.stream().map(ItemStack::m_41777_).toList();
            List<ItemStack> rewards=ArmorBoxTable.roll(c.table,c.level);
            if (rewards.isEmpty()) { message(actor,"Empty roll. Box retained."); return; }
            var after=new ArrayList<>(before);
            for (var reward:rewards) if (!reserve(after,c.slot,reward)) {
                message(actor,"Insufficient inventory space. Box retained."); return;
            }
            if (!c.matches(actor) || actor.m_150109_()!=inventory || inventory.f_35974_!=cells || actor.f_36096_!=menu
                || !DyeCommit.same(menu.m_142621_(),cursor) || !DyeCommit.same(actor.m_21120_(InteractionHand.OFF_HAND),offhand)
                || !DyeCommit.matches(cells,before)) return;
            var residual=c.original.m_41777_();
            if (!c.creative) residual.m_41774_(1);
            if (c.slot<36) after.set(c.slot,residual);
            if (!SettlementFaults.begin(SettlementFaults.box(id), id, c.hand==InteractionHand.MAIN_HAND ? "main" : "off", rewards.size())) return;
            writing=true;
            if (!c.creative) actor.m_21008_(c.hand,residual.m_41777_());
            for (int i=0;i<before.size();i++) {
                if (i==c.slot || ItemStack.m_41728_(before.get(i),after.get(i))) continue;
                check(ItemStack.m_41728_(cells.get(i),before.get(i)));
                actor.m_150109_().m_6836_(i,after.get(i).m_41777_());
            }
            check(DyeCommit.matches(cells,after) && ItemStack.m_41728_(actor.m_21120_(c.hand),residual));
            actor.m_150109_().m_6596_();
            actor.f_36096_.m_38946_();
            check(actor.m_150109_()==inventory && inventory.f_35974_==cells && actor.f_36096_==menu
                && actor.m_284548_()==c.level && selectedSlot(actor,c.hand)==c.slot
                && DyeCommit.matches(cells,after) && DyeCommit.same(actor.m_21120_(c.hand),residual)
                && DyeCommit.same(actor.m_21120_(InteractionHand.OFF_HAND),c.hand==InteractionHand.OFF_HAND ? residual : offhand)
                && DyeCommit.same(menu.m_142621_(),cursor));
            if (!SettlementFaults.verified(SettlementFaults.box(id))) return;
            writing=false;
            if (OPENED.hasListeners()) {
                try { OPENED.post(new LootboxOpenedEvent(id,c.hand,c.original,rewards,c.creative)); }
                catch (RuntimeException observer) { LogUtils.getLogger().warn("[WeaversJS] Lootbox listener failed after verified delivery",observer); }
            }
        } catch (RuntimeException error) {
            if (writing) {
                SettlementFaults.uncertain(SettlementFaults.box(id),error);
            } else LogUtils.getLogger().warn("[WeaversJS] Armor lootbox claim rejected before settlement",error);
        } finally { BUSY.remove(id); }
    }

    /** Reserve ordinary inventory slots only. Even a survival debit of the last main-hand box
     * keeps its slot out of capacity calculations. The offhand and cursor never receive rewards. */
    private static boolean reserve(List<ItemStack> cells,int heldSlot,ItemStack reward) {
        int left=reward.m_41613_();
        for (boolean merge:new boolean[]{true,false}) {
            for (int i=0;i<cells.size() && left>0;i++) {
                if (i==heldSlot) continue;
                var existing=cells.get(i);
                if (merge ? existing.m_41619_() || !ItemStack.m_150942_(existing,reward) : !existing.m_41619_()) continue;
                int add=Math.min(left,Math.min(64,reward.m_41741_())-existing.m_41613_());
                if (add<=0) continue;
                cells.set(i,reward.m_255036_(existing.m_41613_()+add));
                left-=add;
            }
        }
        return left==0;
    }
    private static void message(ServerPlayer p,String text) { p.m_5661_(net.minecraft.network.chat.Component.m_237113_(text),true); }
    private static void check(boolean verified) {
        if (!verified) throw new IllegalStateException("Physical inventory differs from reserved result");
    }
    private record Claim(UUID token,ServerPlayer actor,InteractionHand hand,int slot,ItemStack owned,
        ItemStack original,LootTable table,boolean creative,long expires,net.minecraft.server.level.ServerLevel level) {
        boolean matches(ServerPlayer p) {
            return p==actor && p.m_284548_()==level && level.m_46467_()<expires && eligible(p,p.m_21120_(hand))
                && selectedSlot(p,hand)==slot && p.m_21120_(hand)==owned && ItemStack.m_41728_(owned,original)
                && p.m_150110_().f_35937_==creative && ArmorBoxTable.current(level.m_7654_())==table;
        }
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
