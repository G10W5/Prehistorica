package com.prehistorica.mixin;

import com.prehistorica.park.FenceWireRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Prevents placing solid blocks into spaces intersected by Prehistorica electric fence or utility wires.
 */
@Mixin(BlockItem.class)
public abstract class BlockItemMixin {
    @Inject(method = "canPlace", at = @At("RETURN"), cancellable = true)
    private void prehistorica$preventBlockInWire(
            BlockPlaceContext context,
            BlockState state,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!cir.getReturnValueZ() || context == null || state == null) {
            return;
        }
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (FenceWireRegistry.isBlockedByWire(level, pos, state)) {
            if (!level.isClientSide()) {
                Player player = context.getPlayer();
                if (player != null) {
                    player.sendOverlayMessage(Component.literal("A wire runs through this block! Shift-right-click a pole to clear.")
                            .withStyle(ChatFormatting.RED));
                }
            }
            cir.setReturnValue(false);
        }
    }
}
