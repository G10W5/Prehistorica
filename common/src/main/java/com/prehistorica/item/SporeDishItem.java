package com.prehistorica.item;

import com.prehistorica.flora.PrehistoricFlora;
import com.prehistorica.registry.ModDataComponents;
import com.prehistorica.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class SporeDishItem extends Item {
    public SporeDishItem(Properties properties) {
        super(properties);
    }

    public static ItemStack createStack(String plantId) {
        ItemStack stack = new ItemStack(ModItems.SPORE_DISH.get());
        stack.set(ModDataComponents.PLANT_SPECIES.get(), plantId);
        return stack;
    }

    public static String getPlantId(ItemStack stack) {
        return stack.get(ModDataComponents.PLANT_SPECIES.get());
    }

    @Override
    public Component getName(ItemStack stack) {
        String id = getPlantId(stack);
        PrehistoricFlora flora = PrehistoricFlora.byId(id);
        if (flora != null) {
            return Component.literal(flora.displayName() + " Spore Dish");
        }
        return super.getName(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        String id = getPlantId(stack);
        PrehistoricFlora flora = PrehistoricFlora.byId(id);
        if (flora == null) {
            tooltip.accept(Component.literal("Unidentified prehistoric spore sample").withStyle(ChatFormatting.GRAY));
            return;
        }
        tooltip.accept(Component.literal("Flora: ").withStyle(ChatFormatting.GRAY)
                .append(Component.literal(flora.displayName()).withStyle(ChatFormatting.GREEN)));
        tooltip.accept(Component.literal("Place in a Botanical Cultivator to grow!").withStyle(ChatFormatting.YELLOW));
    }
}
