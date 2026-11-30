package com.prehistorica.registry;

import net.minecraft.world.inventory.Slot;

/**
 * Duck interface implemented by {@code CreativeModeInventoryScreenMixin} so
 * {@code AbstractContainerScreenMixin} can cleanly suppress hover highlights on
 * Prehistorica's in-grid Creative Tab section header rows.
 *
 * Intentionally located OUTSIDE {@code com.prehistorica.mixin} so Mixin's
 * classloader permits direct runtime loading!
 */
public interface PrehistoricaCreativeTabAccess {
    boolean prehistorica$isHeaderSlot(Slot slot);
}
