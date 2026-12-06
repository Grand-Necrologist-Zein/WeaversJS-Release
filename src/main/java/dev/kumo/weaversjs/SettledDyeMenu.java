package dev.kumo.weaversjs;

import java.util.UUID;
import java.util.Set;
import net.minecraft.world.item.Item;
import net.minecraftforge.items.SlotItemHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import xox.labvorty.weaversparadise.gui.menu.DyemakingMenu;
import xox.labvorty.weaversparadise.blocks.entities.DyemakingBlockEntity;

/** Uses the native input slots and screen layout. The first slot is a per-view projection
 * synchronized by the ordinary menu protocol. Its token never enters a paid product. */
public final class SettledDyeMenu extends DyemakingMenu {
    static final String MARK = "weaversjs:display_quote";
    private static final String QUANTITY = "weaversjs:display_quantity";
    final DyemakingBlockEntity table;
    private final SimpleContainer display = new SimpleContainer(1);
    private DyeTableSettlement.Quote shown;
    private UUID token;

    public SettledDyeMenu(int id, Inventory inv, FriendlyByteBuf data) {
        // Pass only position bytes. The native constructor interprets trailing bytes as hand/entity binding.
        super(id, inv, data == null ? null : new FriendlyByteBuf(data.readSlice(Long.BYTES)));
        table = world.m_7702_(new BlockPos(x,y,z)) instanceof DyemakingBlockEntity t ? t : null;
        Slot view = new Slot(display, 0, 146, 34) {
            @Override public boolean m_5857_(ItemStack stack) { return false; }
            @Override public boolean m_8010_(Player player) { return false; }
            @Override public ItemStack m_6201_(int count) { return ItemStack.f_41583_; }
        };
        view.f_40219_ = 0;
        f_38839_.set(0, view);
        get().put(0, view);
        if (world.f_46443_) {
            if (data!=null && data.isReadable()) {
                extendSlot(10,DyeVessels.readAdmission(data));
                extendSlot(11,DyeVessels.readAdmission(data));
            }
        } else {
            extendSlot(10,DyeVessels.admission(DyeVessels.Role.VESSEL));
            extendSlot(11,DyeVessels.admission(DyeVessels.Role.FRESH_SOURCE));
        }
        refresh();
    }

    /** Reuse the original handler, position and slot index. Forge still simulates insert
     * limits and the server applies the actual debit against physical inventory. */
    private void extendSlot(int index, Set<Item> extra) {
        if (extra.isEmpty()) return;
        var original=(SlotItemHandler)m_38853_(index);
        var expanded=new SlotItemHandler(original.getItemHandler(),original.getSlotIndex(),original.f_40220_,original.f_40221_) {
            @Override public boolean m_5857_(ItemStack stack) {
                return original.m_5857_(stack) || extra.contains(stack.m_41720_());
            }
        };
        expanded.f_40219_=index;
        f_38839_.set(index,expanded);
        get().put(index,expanded);
    }

    @Override public MenuType<?> m_6772_() { return DyeTableSession.MENU.get(); }

    /** Give each open menu a distinct token whenever its station's quote changes. */
    void refresh() {
        if (world.f_46443_) return;
        var next = DyeTableSettlement.current(table);
        if (shown == next) return;
        shown = next;
        token = next == null ? null : UUID.randomUUID();
        ItemStack item = next == null ? ItemStack.f_41583_ : next.productCopy();
        if (token != null) {
            item.m_41784_().m_128362_(MARK, token);
            if (next.quantity()>1) item.m_41784_().m_128405_(QUANTITY,next.quantity());
        }
        display.m_6836_(0, item);
    }

    /** A menu annotation carries the count. The visible bottle remains a legal stack of one. */
    int displayedQuantity() {
        var tag=display.m_8020_(0).m_41783_();
        if (tag==null || !tag.m_128403_(MARK)) return 0;
        return Math.max(1,tag.m_128451_(QUANTITY));
    }

    @Override public void m_38946_() { refresh(); super.m_38946_(); }

    /** Only client pickup and shift-click express an intention. Server vanilla result clicks
     * (including throw, hotbar swap, creative clone and drag) have no inventory effect. */
    @Override public void m_150399_(int slot, int button, ClickType mode, Player player) {
        if (slot != 0) { super.m_150399_(slot, button, mode, player); return; }
        if (world.f_46443_ && (mode == ClickType.PICKUP || mode == ClickType.QUICK_MOVE) && (button == 0 || button == 1)) {
            var tag = display.m_8020_(0).m_41783_();
            if (tag != null && tag.m_128403_(MARK)) DyeTableSession.request(f_38840_,tag.m_128342_(MARK),mode == ClickType.QUICK_MOVE);
        }
    }

    @Override public ItemStack m_7648_(Player player, int index) {
        return index == 0 ? ItemStack.f_41583_ : super.m_7648_(player, index);
    }

    @Override public boolean m_6875_(Player player) {
        return table != null && table.getClass() == DyemakingBlockEntity.class && player.m_9236_() == world
            && !table.m_58901_() && world.m_7702_(table.m_58899_()) == table && super.m_6875_(player);
    }

    /** Unconditionally resynchronize the current menu on completion or rejection. */
    void resolve(ServerPlayer player, UUID offered, boolean inventory) {
        if (player.f_36096_ != this || player != entity) return;
        if (offered.equals(token)) {
            var receipt = DyeTableSettlement.claim(this, player, shown, inventory);
            if (receipt != null) {
                ManufacturingEvents.dyemaking(player.m_20194_(), receipt);
                return; // The guarded claim already synchronized and verified this menu.
            }
        }
        refresh();
        m_182423_();
    }
}

/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
