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
        return createStack(new DnaData(speciesId, quality, -1));
    }

    public static ItemStack createStack(DnaData data) {
        ItemStack stack = new ItemStack(ModItems.FERTILIZED_EGG.get());
        stack.set(ModDataComponents.DNA_DATA.get(), data);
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
            return Component.translatable("item.prehistorica.fertilized_egg.named", speciesName);
        }
        return super.getName(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        DnaData data = getDna(stack);
        if (data == null) {
            tooltip.accept(Component.translatable("tooltip.prehistorica.fertilized_egg.empty").withStyle(ChatFormatting.GRAY));
            return;
        }
        SpeciesDefinition def = SpeciesRegistry.byId(data.speciesId());
        String speciesName = def != null ? def.displayName() : data.speciesId();
        tooltip.accept(Component.translatable("tooltip.prehistorica.species").withStyle(ChatFormatting.GRAY)
                .append(Component.literal(speciesName).withStyle(ChatFormatting.AQUA)));
        tooltip.accept(Component.translatable("tooltip.prehistorica.dna_purity").withStyle(ChatFormatting.GRAY)
                .append(Component.literal(data.quality() + "%").withStyle(ChatFormatting.GREEN)));
        if (data.hasMorph()) {
            tooltip.accept(Component.translatable("tooltip.prehistorica.morph").withStyle(ChatFormatting.GRAY)
                    .append(Component.translatable("morph.prehistorica." + data.speciesId() + "." + data.morphVariant())
                            .withStyle(ChatFormatting.LIGHT_PURPLE)));
        }
        tooltip.accept(Component.translatable("tooltip.prehistorica.fertilized_egg.hint").withStyle(ChatFormatting.YELLOW));
    }
}
