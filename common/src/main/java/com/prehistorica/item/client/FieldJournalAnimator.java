package com.prehistorica.item.client;

import com.prehistorica.item.FieldJournalItem;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/**
 * Smoothly animates the 3D held Field Journal item between closed (0.0) and open (1.0)
 * by interpolating the float CustomModelData[0] consumed by {@code items/field_journal.json}'s
 * {@code minecraft:range_dispatch} model frames!
 */
public final class FieldJournalAnimator {
    private static float openProgress = 0.0f;
    private static boolean dirty = false;

    private FieldJournalAnimator() {
    }

    public static void triggerOpen() {
        openProgress = Math.max(openProgress, 0.14f);
        dirty = true;
    }

    public static void clientTick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            openProgress = 0.0f;
            dirty = false;
            return;
        }
        boolean screenOpen = mc.gui.screen() instanceof FieldJournalScreen;
        float target = screenOpen ? 1.0f : 0.0f;

        if (Math.abs(openProgress - target) > 0.001f) {
            float step = screenOpen ? 0.17f : 0.19f;
            if (openProgress < target) {
                openProgress = Math.min(target, openProgress + step);
            } else {
                openProgress = Math.max(target, openProgress - step);
            }
            dirty = true;
        }

        if (dirty) {
            // Smooth cubic ease-out curve for crisp yet weighty hardcover motion
            float eased = screenOpen
                    ? 1.0f - (1.0f - openProgress) * (1.0f - openProgress)
                    : openProgress * openProgress;
            float clamped = Math.clamp(eased, 0.0f, 1.0f);
            for (InteractionHand hand : InteractionHand.values()) {
                ItemStack held = mc.player.getItemInHand(hand);
                if (held.getItem() instanceof FieldJournalItem) {
                    FieldJournalItem.setOpenProgress(held, clamped);
                }
            }
            if (!screenOpen && openProgress <= 0.001f) {
                openProgress = 0.0f;
                dirty = false;
            } else if (screenOpen && openProgress >= 0.999f) {
                dirty = false;
            }
        }
    }
}
