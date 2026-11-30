package com.prehistorica.mixin;

import net.minecraft.world.inventory.Slot;

/**
 * Duck interface implemented by {@link CreativeModeInventoryScreenMixin} so
 * {@link AbstractContainerScreenMixin} can cleanly suppress hover highlights on
 * Prehistorica's in-grid Creative Tab section header rows.
 */
public interface PrehistoricaCreativeTabAccess {
    boolean prehistorica$isHeaderSlot(Slot slot);
}
