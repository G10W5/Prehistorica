package com.prehistorica.item;

import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class PrehistoricSaddleItem extends Item {
    public PrehistoricSaddleItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.prehistorica.prehistoric_saddle.line1").withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.translatable("tooltip.prehistorica.prehistoric_saddle.line2").withStyle(ChatFormatting.GOLD));
    }

    public static String rideableSummary() {
        StringBuilder sb = new StringBuilder();
        for (SpeciesDefinition def : SpeciesRegistry.all()) {
            if (def.isRideable()) {
                if (!sb.isEmpty()) {
                    sb.append(", ");
                }
                sb.append(def.displayName());
            }
        }
        return sb.toString();
    }
}
