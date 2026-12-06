package dev.kumo.weaversjs;

import java.util.UUID;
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
import xox.labvorty.weaversparadise.gui.menu.DyeingMenu;
import xox.labvorty.weaversparadise.blocks.entities.DyeingBarrelBlockEntity;

/** Uses the native input slots and screen layout. The result slot is a per-view projection
 * synchronized by the ordinary menu protocol. Its token never enters a paid product. */
public final class SettledBarrelMenu extends DyeingMenu {
    static final String MARK = "weaversjs:display_quote";
    final DyeingBarrelBlockEntity barrel;
    private final SimpleContainer display = new SimpleContainer(1);
    private BarrelSettlement.Quote shown;
    private UUID token;

    public SettledBarrelMenu(int id, Inventory inv, FriendlyByteBuf data) {
        super(id, inv, data);
        barrel = world.m_7702_(new BlockPos(x,y,z)) instanceof DyeingBarrelBlockEntity t ? t : null;
        Slot view = new Slot(display, 0, 102, 103) {
            @Override public boolean m_5857_(ItemStack stack) { return false; }
            @Override public boolean m_8010_(Player player) { return false; }
            @Override public ItemStack m_6201_(int count) { return ItemStack.f_41583_; }
        };
        view.f_40219_ = 1;
        f_38839_.set(1, view);
        get().put(1, view);
        refresh();
    }

    @Override public MenuType<?> m_6772_() { return DyeTableSession.BARREL.get(); }

    /** Give each open menu a distinct token whenever its station's quote changes. */
    void refresh() {
        if (world.f_46443_) return;
        var next = BarrelSettlement.current(this);
        if (shown == next) return;
        shown = next;
        token = next == null ? null : UUID.randomUUID();
        ItemStack item = next == null ? ItemStack.f_41583_ : next.productCopy();
        if (token != null) item.m_41784_().m_128362_(MARK, token);
        display.m_6836_(0, item);
    }

    @Override public void m_38946_() { refresh(); super.m_38946_(); }

    /** Only client pickup and shift-click express an intention. Server vanilla result clicks
     * (including throw, hotbar swap, creative clone and drag) have no inventory effect. */
    @Override public void m_150399_(int slot, int button, ClickType mode, Player player) {
        if (slot != 1) { super.m_150399_(slot, button, mode, player); return; }
        if (world.f_46443_ && (mode == ClickType.PICKUP || mode == ClickType.QUICK_MOVE) && (button == 0 || button == 1)) {
            var tag = display.m_8020_(0).m_41783_();
            if (tag != null && tag.m_128403_(MARK)) DyeTableSession.request(f_38840_,tag.m_128342_(MARK),mode == ClickType.QUICK_MOVE);
        }
    }

    @Override public ItemStack m_7648_(Player player, int index) {
        return index == 1 ? ItemStack.f_41583_ : super.m_7648_(player, index);
    }

    @Override public boolean m_6875_(Player player) {
        return barrel != null && barrel.getClass() == DyeingBarrelBlockEntity.class && player.m_9236_() == world
            && !barrel.m_58901_() && world.m_7702_(barrel.m_58899_()) == barrel && super.m_6875_(player);
    }

    /** Unconditionally resynchronize the current menu on completion or rejection. */
    void resolve(ServerPlayer player, UUID offered, boolean inventory) {
        if (player.f_36096_ != this || player != entity) return;
        if (offered.equals(token)) {
            var receipt = BarrelSettlement.claim(this, player, shown, inventory);
            if (receipt != null) {
                ManufacturingEvents.dyeing(player.m_20194_(), receipt);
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
