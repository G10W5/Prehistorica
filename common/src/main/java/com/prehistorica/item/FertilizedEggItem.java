package com.prehistorica.item;

import com.prehistorica.genetic.DnaData;
import com.prehistorica.registry.ModDataComponents;
import com.prehistorica.registry.ModItems;
import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

public class FertilizedEggItem extends Item {
    public FertilizedEggItem(Properties properties) {
        super(properties);
    }

    public static ItemStack createStack(String speciesId, int quality) {
        ItemStack stack = new ItemStack(ModItems.FERTILIZED_EGG.get());
        stack.set(ModDataComponents.DNA_DATA.get(), new DnaData(speciesId, quality));
        return stack;
    }

    public static DnaData getDna(ItemStack stack) {
        return stack.get(ModDataComponents.DNA_DATA.get());
    }

    @Override
    public Component getName(ItemStack stack) {
        DnaData data = getDna(stack);
        if (data != null) {
            SpeciesDefinition def = SpeciesRegistry.byId(data.speciesId());
            String speciesName = def != null ? def.displayName() : data.speciesId();
            return Component.literal("Fertilized " + speciesName + " Egg");
        }
        return super.getName(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        DnaData data = getDna(stack);
        if (data == null) {
            tooltip.accept(Component.literal("Empty embryo").withStyle(ChatFormatting.GRAY));
            return;
        }
        SpeciesDefinition def = SpeciesRegistry.byId(data.speciesId());
        String speciesName = def != null ? def.displayName() : data.speciesId();
        tooltip.accept(Component.literal("Species: ").withStyle(ChatFormatting.GRAY)
                .append(Component.literal(speciesName).withStyle(ChatFormatting.AQUA)));
        tooltip.accept(Component.literal("DNA Purity: ").withStyle(ChatFormatting.GRAY)
                .append(Component.literal(data.quality() + "%").withStyle(ChatFormatting.GREEN)));
        tooltip.accept(Component.literal("Place in an Incubator with Biotech Fuel to hatch!").withStyle(ChatFormatting.YELLOW));
    }
}
