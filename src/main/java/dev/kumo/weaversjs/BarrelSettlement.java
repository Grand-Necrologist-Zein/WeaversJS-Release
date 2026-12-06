package dev.kumo.weaversjs;

import dev.kumo.weaversjs.mixin.BarrelCells;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import xox.labvorty.weaversparadise.blocks.entities.DyeingBarrelBlockEntity;
import xox.labvorty.weaversparadise.init.WeaversParadiseItems;
import xox.labvorty.weaversparadise.items.clothing.defined.DoubleSidedClothingItem;
import xox.labvorty.weaversparadise.items.clothing.defined.SingleSidedClothingItem;
import xox.labvorty.weaversparadise.items.stencil.Stencil;

/** One logical-server authority for an eight-cell native barrel. The quote owns copies of
 * all payment terms. A viewer owns only the right to request the exact quote it displayed.
 * No script or item-handler callback participates in committing those terms. */
final class BarrelSettlement {
    private static final Map<DyeingBarrelBlockEntity, Sample> SAMPLES = new WeakHashMap<>();
    private static final Set<DyeingBarrelBlockEntity> BUSY = Collections.newSetFromMap(new WeakHashMap<>());
    private static final String[] SINGLE = {"base", "stencil"};
    private static final String[] DOUBLE = {"left_base", "left_stencil", "right_base", "right_stencil"};

    private BarrelSettlement() {}
    static void invalidate() { SAMPLES.clear(); }
    static void stop() { invalidate(); BUSY.clear(); }

    private record Sample(List<ItemStack> before, Quote quote) {}
    private record Charge(String region, int cost, ItemStack bottle, ItemStack residual) {}
    record Receipt(UUID actor, ResourceLocation dimension, BlockPos position, String destination,
                   ItemStack original, ItemStack product, String operation, List<String> regions, List<Integer> costs, List<ItemStack> bottles,
                   List<ItemStack> residuals, List<ItemStack> consumed, List<ItemStack> returned) {}

    /** Empty glass occupies the same cell as its exhausted bottle. Stencils and unused
     * supplies keep their cells, so a full player inventory cannot strand a return. */
    static final class Quote {
        private final List<ItemStack> after;
        private final ItemStack product;
        private final List<Charge> charges;
        private final List<ItemStack> returned;
        private Quote(List<ItemStack> after, ItemStack product, List<Charge> charges, List<ItemStack> returned) {
            this.after=List.copyOf(after); this.product=product;
            this.charges=List.copyOf(charges); this.returned=List.copyOf(returned);
        }
        ItemStack productCopy() { return product.m_41777_(); }
    }

    private static NonNullList<ItemStack> cells(DyeingBarrelBlockEntity barrel) {
        return ((BarrelCells)barrel).weaversjs$cells();
    }
    private static DyeCommit.Location station(SettledBarrelMenu menu) {
        return new DyeCommit.Location("barrel",menu.world.m_46472_().m_135782_(),menu.barrel.m_58899_().m_7949_());
    }

    /** Cache both accepted and ineligible input snapshots. Reload and any observed input
     * revision retire the old quote, even when the garment would still look identical. */
    static Quote current(SettledBarrelMenu menu) {
        var barrel=menu.barrel;
        if (barrel==null || !menu.m_6875_(menu.entity) || DyeCommit.blocked(station(menu))) return null;
        var stock=cells(barrel);
        if (!DyeCommit.fixed(stock,8) || !stock.get(1).m_41619_()) return null;
        Sample cached=SAMPLES.get(barrel);
        if (cached!=null && DyeCommit.matches(stock,cached.before)) return cached.quote;
        var before=stock.stream().map(ItemStack::m_41777_).toList();
        Quote quote=calculate(menu,before);
        SAMPLES.put(barrel,new Sample(before,quote));
        return quote;
    }

    /** Use native slot admission for stencil associations and native side semantics. Only
     * the selected fields are projected onto a full garment copy. An inactive bottle is
     * never inspected or debited. A malformed applicable supply rejects the whole offer. */
    private static Quote calculate(SettledBarrelMenu menu, List<ItemStack> before) {
        ItemStack garment=before.get(0);
        if (garment.m_41613_()!=1 || !DyeCosts.allows(garment.m_41720_())) return null;
        boolean dual=garment.m_41720_() instanceof DoubleSidedClothingItem;
        if (!dual && !(garment.m_41720_() instanceof SingleSidedClothingItem)) return null;
        var product=garment.m_41777_();
        var after=new ArrayList<>(before);
        after.set(0,ItemStack.f_41583_);
        var charges=new ArrayList<Charge>();
        var returns=new ArrayList<ItemStack>();
        var regions=dual ? DOUBLE : SINGLE;
        for (int side=0; side<regions.length/2; side++) {
            int patternSlot=2+side;
            var pattern=before.get(patternSlot);
            boolean applies=pattern.m_41720_() instanceof Stencil && menu.m_38853_(patternSlot).m_5857_(pattern);
            if (!pattern.m_41619_() && !applies) return null;
            if (applies) {
                if (pattern.m_41613_()>pattern.m_41741_()) return null;
                String key=dual ? (side==0 ? "stensilTypeLeft" : "stensilTypeRight") : "stensilType";
                product.m_41784_().m_128359_(key,((Stencil)pattern.m_41720_()).getType());
                returns.add(pattern.m_255036_(1)); // One tool participates and stays in its original stack.
            }
            for (int layer=0; layer<(applies ? 2 : 1); layer++) {
                int region=side*2+layer, slot=4+region;
                var dye=before.get(slot);
                if (dye.m_41619_() || dye.m_150930_(Items.f_42590_)) continue;
                if (!dye.m_150930_(WeaversParadiseItems.BOTTLED_DYE.get()) || dye.m_41613_()!=1) return null;
                var data=dye.m_41783_();
                if (data==null || !data.m_128425_("amount",3) || data.m_128451_("amount")<1) return null;
                int cost=DyeCosts.charge(garment.m_41720_(),regions[region],data.m_128461_("dyeType"));
                if (data.m_128451_("amount")<cost) return null;
                try { product=WeaversDyes.applyPaidBottle(product,regions[region],dye); }
                catch (IllegalArgumentException invalidDye) { return null; }
                int remaining=data.m_128451_("amount")-cost;
                ItemStack residual;
                if (remaining==0) {
                    residual=new ItemStack(Items.f_42590_);
                    returns.add(residual.m_41777_());
                } else {
                    residual=dye.m_41777_();
                    residual.m_41784_().m_128405_("amount",remaining);
                }
                after.set(slot,residual);
                charges.add(new Charge(regions[region],cost,dye,residual));
            }
        }
        return new Quote(after,product,charges,returns);
    }

    /** A single unstackable garment reserves an empty destination. Keeping all seven supply
     * cells in the precondition rules out paying against a displaced return or changed price. */
    private record Destination(int index, ItemStack prior) {
        ItemStack read(SettledBarrelMenu menu, ServerPlayer player) {
            return index<0 ? menu.m_142621_() : player.m_150109_().f_35974_.get(index);
        }
    }
    private static Destination reserve(SettledBarrelMenu menu, ServerPlayer player, boolean inventory) {
        if (!inventory) return menu.m_142621_().m_41619_() ? new Destination(-1,ItemStack.f_41583_) : null;
        for (int i=menu.f_38839_.size()-1; i>=8; i--) {
            var slot=menu.m_38853_(i);
            if (slot.m_7993_().m_41619_()) {
                int index=slot.getSlotIndex();
                if (index>=0 && index<36) return new Destination(index,ItemStack.f_41583_);
            }
        }
        return null;
    }

    private static Receipt receipt(Quote quote, ItemStack garment, ServerPlayer player, DyeCommit.Location station, boolean inventory) {
        List<ItemStack> consumed=new ArrayList<>();
        consumed.add(garment.m_41777_());
        for (var change:quote.charges) if (change.residual.m_150930_(Items.f_42590_)) consumed.add(change.bottle.m_41777_());
        String operation = !quote.charges.isEmpty() ? "dye" : DyeCommit.same(garment,quote.product) ? "unchanged" : "stencil_only";
        return new Receipt(player.m_20148_(),station.dimension(),station.position(),inventory ? "inventory" : "cursor",
            garment.m_41777_(),quote.productCopy(),operation,quote.charges.stream().map(Charge::region).toList(),
            quote.charges.stream().map(Charge::cost).toList(),
            quote.charges.stream().map(Charge::bottle).toList(),quote.charges.stream().map(Charge::residual).toList(),
            List.copyOf(consumed),quote.returned);
    }

    /** Allocate every replacement before touching storage. Check backing-object identity and
     * expected contents again after notifications. Ambiguous writes quarantine the location until
     * explicit operator reconciliation, suppress the receipt and require manual reconciliation. */
    static Receipt claim(SettledBarrelMenu menu, ServerPlayer player, Quote offered, boolean inventory) {
        var server=player.m_20194_();
        if (!DyeTableSession.barrelEnabled(server) || !server.m_18695_() || offered==null
            || player.f_36096_!=menu || menu.entity!=player || player.m_5833_() || !player.m_6084_()
            || current(menu)!=offered || !BUSY.add(menu.barrel)) return null;
        var id=station(menu);
        boolean writing=false;
        try {
            var stock=cells(menu.barrel);
            var bag=player.m_150109_().f_35974_;
            if (!DyeCommit.fixed(bag,36)) return null;
            var target=reserve(menu,player,inventory);
            if (target==null) return null;
            var bagBefore = bag.stream().map(ItemStack::m_41777_).toList();
            var cursorBefore = menu.m_142621_().m_41777_();
            var bagAfter = new ArrayList<>(bagBefore);
            if (target.index >= 0) bagAfter.set(target.index, offered.product);
            var cursorAfter = target.index < 0 ? offered.product : cursorBefore;
            var result=receipt(offered,stock.get(0),player,id,inventory);
            var replacements=offered.after.stream().map(ItemStack::m_41777_).toList();
            var delivery=offered.productCopy();
            if (current(menu)!=offered || player.f_36096_!=menu || cells(menu.barrel)!=stock
                || player.m_150109_().f_35974_!=bag || !DyeCommit.matches(bag,bagBefore) || !DyeCommit.same(menu.m_142621_(),cursorBefore)
                || !DyeCommit.same(target.read(menu,player),target.prior)) return null;
            SAMPLES.remove(menu.barrel);
            if (!SettlementFaults.begin(SettlementFaults.station(id), player.m_20148_(), result.destination(), 1)) return null;
            writing=true;
            for (int i=0; i<8; i++) if (!DyeCommit.same(stock.get(i),replacements.get(i))) stock.set(i,replacements.get(i));
            if (target.index<0) menu.m_142503_(delivery); else bag.set(target.index,delivery);
            menu.barrel.m_6596_();
            player.m_150109_().m_6596_();
            menu.refresh();
            menu.m_182423_();
            if (cells(menu.barrel)!=stock || player.m_150109_().f_35974_!=bag || !menu.m_6875_(player)
                || player.f_36096_!=menu || !DyeCommit.matches(stock,offered.after) || !DyeCommit.matches(bag,bagAfter) || !DyeCommit.same(menu.m_142621_(),cursorAfter))
                throw new IllegalStateException("Committed barrel terms failed readback");
            return SettlementFaults.verified(SettlementFaults.station(id)) ? result : null;
        } catch (RuntimeException unexpected) {
            if (!writing) throw unexpected;
            SettlementFaults.uncertain(SettlementFaults.station(id),unexpected);
            return null;
        } finally { BUSY.remove(menu.barrel); }
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
