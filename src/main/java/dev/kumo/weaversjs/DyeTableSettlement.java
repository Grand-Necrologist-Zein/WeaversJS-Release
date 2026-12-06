package dev.kumo.weaversjs;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import xox.labvorty.weaversparadise.blocks.entities.DyemakingBlockEntity;
import xox.labvorty.weaversparadise.init.WeaversParadiseItems;

/** Logical-server owner of authoritative table trades. Quotes hold detached stack copies.
 * The native scheduled calculation supplies the actual result, including registered pigment
 * samples and marked-core properties. The service has no KubeJS dependency. */
public final class DyeTableSettlement {
    private static final Map<DyemakingBlockEntity, Quote> QUOTES = new WeakHashMap<>();
    private static final Map<DyemakingBlockEntity, List<ItemStack>> SAMPLING = new WeakHashMap<>();
    private static final Set<DyemakingBlockEntity> BUSY = Collections.newSetFromMap(new WeakHashMap<>());
    private static long generation;

    private DyeTableSettlement() {}

    static void invalidate() { generation++; QUOTES.clear(); SAMPLING.clear(); }

    private static DyeCommit.Location location(DyemakingBlockEntity table) {
        return new DyeCommit.Location("table",table.m_58904_().m_46472_().m_135782_(),table.m_58899_().m_7949_());
    }

    private static boolean matches(DyemakingBlockEntity table, List<ItemStack> stocks) {
        var cells = table.getInternalItems();
        return DyeCommit.fixed(cells,13) && cells.get(0).m_41619_()
            && DyeCommit.matches(cells.subList(1,13),stocks);
    }

    /** Snapshot before native sampling. Reuse the detached inputs when nothing changed. */
    public static void begin(DyemakingBlockEntity table) {
        if (DyeCommit.blocked(location(table)) || !DyeCommit.fixed(table.getInternalItems(),13)
                || table.m_8020_(10).m_41619_() || table.m_8020_(11).m_41619_()) {
            SAMPLING.remove(table); QUOTES.remove(table); return;
        }
        var quote = QUOTES.get(table);
        if (quote != null && matches(table, quote.inputs)) { SAMPLING.put(table, quote.inputs); return; }
        QUOTES.remove(table);
        SAMPLING.put(table, table.getInternalItems().subList(1,13).stream().map(ItemStack::m_41777_).toList());
    }

    /** Only the two vessel comparisons in the native scheduled sampler see a sentinel. */
    public static ItemStack nativeSample(int slot, ItemStack input) { return DyeVessels.sample(slot,input); }

    /** Publish in memory in place of writing the result into physical slot zero. A reference
     * change is the input revision. Equal products at different costs get different revisions. */
    public static void publish(DyemakingBlockEntity table, ItemStack result) {
        var inputs = SAMPLING.remove(table);
        if (inputs == null || !matches(table, inputs) || result.m_41613_()!=1 ||
                !result.m_150930_(WeaversParadiseItems.BOTTLED_DYE.get())) {
            QUOTES.remove(table); return;
        }
        var old = QUOTES.get(table);
        if (old != null && old.inputs == inputs && DyeCommit.same(old.product, result)) return;
        var vessel = DyeVessels.resolve(DyeVessels.Role.VESSEL,inputs.get(9));
        var source = DyeVessels.resolve(DyeVessels.Role.FRESH_SOURCE,inputs.get(10));
        if (vessel==null || source==null) {
            QUOTES.remove(table);
            return;
        }
        var costs = new ArrayList<Integer>(12);
        for (int i=0; i<12; i++) {
            ItemStack input=inputs.get(i);
            int cost=switch (i) {
                case 9 -> vessel.count();
                case 10 -> source.count();
                default -> input.m_41619_() ? 0 : i<9 ? DyeCosts.pigment(input.m_41720_()) : 1;
            };
            // Each bottle pays its material cost. The optional unstackable core is paid
            // once per fresh claim and supplies the native properties to every bottle.
            if (i<11) cost *= source.batch();
            if (input.m_41613_()<cost || input.m_41613_()>input.m_41741_()) {
                QUOTES.remove(table);
                return;
            }
            costs.add(cost);
        }
        QUOTES.put(table, new Quote(inputs,result.m_41777_(),List.copyOf(costs),vessel,source,generation));
    }

    static Quote current(DyemakingBlockEntity table) {
        var quote = table == null || table.m_58904_()==null || DyeCommit.blocked(location(table)) ? null : QUOTES.get(table);
        return quote != null && matches(table, quote.inputs) ? quote : null;
    }

    /** Constructor and storage are private to prevent callers from modifying a quoted stack. */
    static final class Quote {
        private final List<ItemStack> inputs;
        private final ItemStack product;
        private final List<Integer> costs;
        private final DyeVessels.Rule vessel;
        private final DyeVessels.Rule source;
        private final long generation;
        private Quote(List<ItemStack> inputs, ItemStack product, List<Integer> costs,
                      DyeVessels.Rule vessel, DyeVessels.Rule source, long generation) {
            this.inputs=inputs; this.product=product; this.costs=costs;
            this.vessel=vessel; this.source=source; this.generation=generation;
        }
        int quantity() { return source.batch(); }
        ItemStack productCopy() { return product.m_41777_(); }
    }

    /** Keeps preflight copies and expected readback separate from mutable game inventory. */
    private record Plan(DyeTableDelivery delivery, List<ItemStack> remaining, Receipt receipt) {}

    /** Detached receipt created only for a validated plan. Its contents never alias live storage. */
    record Receipt(java.util.UUID actor, BlockPos position, ResourceLocation dimension, String operation,
                   String destination, List<ItemStack> products, List<ItemStack> consumed, List<ItemStack> returned) {}

    private static Plan plan(SettledDyeMenu menu, ServerPlayer player, Quote quote, boolean inventory) {
        var after=new ArrayList<ItemStack>(12);
        var consumed=new ArrayList<ItemStack>();
        for (int i=0; i<quote.inputs.size(); i++) {
            var input=quote.inputs.get(i);
            int cost=quote.costs.get(i);
            if (cost != 0) {
                if (!menu.m_38853_(i+1).m_5857_(input)) return null;
                consumed.add(input.m_255036_(cost));
            }
            int residual=input.m_41613_()-cost;
            after.add(residual==0 ? ItemStack.f_41583_ : input.m_255036_(residual));
        }
        int quantity=quote.quantity();
        if (!inventory && quantity>1) return null;
        var delivery=new DyeTableDelivery(menu,player);
        var products=new ArrayList<ItemStack>(quantity);
        for (int i=0; i<quantity; i++) {
            var product=quote.productCopy();
            if (!delivery.product(product,inventory)) return null;
            products.add(product.m_41777_());
        }
        var returned=new ArrayList<ItemStack>(2);
        if (!reserveReturn(delivery,after,9,quote.vessel,quantity,returned)
            || !reserveReturn(delivery,after,10,quote.source,quantity,returned)) return null;
        var receipt=new Receipt(player.m_20148_(),menu.table.m_58899_().m_7949_(),
            menu.world.m_46472_().m_135782_(),DyeVessels.secondary(quote.inputs.get(10)) ? "secondary" : "fresh",
            inventory ? "inventory" : "cursor",List.copyOf(products),List.copyOf(consumed),List.copyOf(returned));
        return new Plan(delivery,List.copyOf(after),receipt);
    }

    /** Count return entries independently of the final destination stacks, which may merge. */
    private static boolean reserveReturn(DyeTableDelivery delivery, List<ItemStack> after, int slot,
                                         DyeVessels.Rule rule, int quantity, List<ItemStack> returned) {
        var stack=rule.returnCopy();
        if (stack.m_41619_()) return true;
        int remaining=stack.m_41613_()*quantity;
        int limit=Math.min(64,stack.m_41741_());
        while (remaining>0) {
            int count=Math.min(limit,remaining);
            var returnedStack=stack.m_255036_(count);
            if (!delivery.returned(after,slot,returnedStack,rule.returnDestination())) return false;
            returned.add(returnedStack);
            remaining-=count;
        }
        return true;
    }

    /** All validations and allocations precede writes. Direct existing NonNullList cells and the
     * vanilla carried field have no item-handler callbacks. Dirty notifications run after the final
     * write. The station guard also excludes a reentrant claim during those notifications. */
    static Receipt claim(SettledDyeMenu menu, ServerPlayer p, Quote q, boolean inventory) {
        var table=menu.table;
        if (table==null || q==null || !p.m_20194_().m_18695_() || !DyeTableSession.enabled(p.m_20194_())
                || p.m_5833_() || !p.m_6084_() || !menu.m_6875_(p) || current(table)!=q || !BUSY.add(table)) return null;
        var location = location(table);
        boolean writing = false;
        try {
            var cells = table.getInternalItems();
            var bag = p.m_150109_().f_35974_;
            if (!DyeCommit.fixed(cells,13) || !DyeCommit.fixed(bag,36)) return null;
            Plan plan=plan(menu,p,q,inventory);
            if (plan==null) return null;
            var residuals = plan.remaining.stream().map(ItemStack::m_41777_).toList();
            var deliveries = plan.delivery.after.stream().map(ItemStack::m_41777_).toList();
            var cursor = plan.delivery.cursorAfter().m_41777_();
            if (p.f_36096_!=menu || menu.entity!=p || !menu.m_6875_(p) || q.generation!=generation
                || current(table)!=q || table.getInternalItems()!=cells || p.m_150109_().f_35974_!=bag
                || !DyeCommit.matches(bag,plan.delivery.before)
                || !DyeCommit.same(menu.m_142621_(),plan.delivery.cursorBefore)) return null;
            // Retire before the writes. Repeated requests cannot reuse this successful plan.
            QUOTES.remove(table);
            if (!SettlementFaults.begin(SettlementFaults.station(location), p.m_20148_(), plan.receipt.destination(), plan.receipt.products().size())) return null;
            writing = true;
            for (int i=0; i<12; i++)
                if (!DyeCommit.same(cells.get(i+1), residuals.get(i))) cells.set(i+1,residuals.get(i));
            for (int i=0; i<36; i++)
                if (!DyeCommit.same(bag.get(i), deliveries.get(i))) bag.set(i,deliveries.get(i));
            if (!DyeCommit.same(menu.m_142621_(),cursor)) menu.m_142503_(cursor);
            table.m_6596_();
            p.m_150109_().m_6596_();
            menu.refresh();
            menu.m_182423_();
            if (table.getInternalItems()!=cells || p.m_150109_().f_35974_!=bag || p.f_36096_!=menu
                || !menu.m_6875_(p) || !DyeCommit.fixed(bag,36) || !DyeCommit.fixed(cells,13) || !cells.get(0).m_41619_()
                || !DyeCommit.matches(cells.subList(1,13),plan.remaining) || !DyeCommit.matches(bag,plan.delivery.after)
                || !DyeCommit.same(menu.m_142621_(),plan.delivery.cursorAfter()))
                throw new IllegalStateException("Committed table terms failed readback");
            return SettlementFaults.verified(SettlementFaults.station(location)) ? plan.receipt : null;
        } catch (RuntimeException problem) {
            if (!writing) throw problem;
            SettlementFaults.uncertain(SettlementFaults.station(location),problem);
            return null;
        } finally { BUSY.remove(table); }
    }

}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
