package com.prehistorica.fabric;

import com.prehistorica.Prehistorica;
import com.prehistorica.platform.Platform;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Consumer;
import java.util.function.Supplier;

public final class FabricPlatform implements Platform {
    private static final Logger LOGGER = LoggerFactory.getLogger(Prehistorica.MOD_NAME);

    @Override
    public String name() {
        return "fabric";
    }

    @Override
    public void log(String message) {
        LOGGER.info("[Prehistorica/Fabric] {}", message);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <R, T extends R> Supplier<T> register(ResourceKey<? extends Registry<R>> registryKey, String path, Supplier<T> supplier) {
        Registry<R> registry = (Registry<R>) BuiltInRegistries.REGISTRY.getValue(registryKey.identifier());
        if (registry == null) {
            throw new IllegalStateException("Unknown BuiltInRegistry: " + registryKey);
        }
        T value = supplier.get();
        Registry.register(registry, Prehistorica.id(path), value);
        return () -> value;
    }

    @Override
    public <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(BlockEntityFactory<T> factory, Block... blocks) {
        return FabricBlockEntityTypeBuilder.create(factory::create, blocks).build();
    }

    @Override
    public <T extends AbstractContainerMenu> MenuType<T> createMenuType(MenuFactory<T> factory) {
        return new MenuType<>(factory::create, FeatureFlags.VANILLA_SET);
    }

    @Override
    public CreativeModeTab createCreativeTab(Component title, Supplier<ItemStack> icon, Consumer<Consumer<ItemStack>> itemPopulator) {
        return FabricCreativeModeTab.builder()
                .title(title)
                .icon(icon)
                .displayItems((params, output) -> itemPopulator.accept(output::accept))
                .build();
    }
}
