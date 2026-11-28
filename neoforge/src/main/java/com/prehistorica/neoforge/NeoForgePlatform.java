package com.prehistorica.neoforge;

import com.prehistorica.Prehistorica;
import com.prehistorica.platform.Platform;
import net.minecraft.core.Registry;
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
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class NeoForgePlatform implements Platform {
    private static final Logger LOGGER = LoggerFactory.getLogger(Prehistorica.MOD_NAME);

    private final IEventBus modBus;
    private final Map<ResourceKey<? extends Registry<?>>, DeferredRegister<?>> registers = new HashMap<>();

    public NeoForgePlatform(IEventBus modBus) {
        this.modBus = modBus;
    }

    @Override
    public String name() {
        return "neoforge";
    }

    @Override
    public void log(String message) {
        LOGGER.info("[Prehistorica/NeoForge] {}", message);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <R, T extends R> Supplier<T> register(ResourceKey<? extends Registry<R>> registryKey, String path, Supplier<T> supplier) {
        DeferredRegister<R> register = (DeferredRegister<R>) registers.computeIfAbsent(registryKey, key -> {
            DeferredRegister<R> created = DeferredRegister.create((ResourceKey<Registry<R>>) key, Prehistorica.MOD_ID);
            created.register(modBus);
            return created;
        });
        return register.register(path, supplier);
    }

    @Override
    public <T extends BlockEntity> BlockEntityType<T> createBlockEntityType(BlockEntityFactory<T> factory, Block... blocks) {
        return new BlockEntityType<>(factory::create, blocks);
    }

    @Override
    public <T extends AbstractContainerMenu> MenuType<T> createMenuType(MenuFactory<T> factory) {
        return new MenuType<>(factory::create, FeatureFlags.VANILLA_SET);
    }

    @Override
    public CreativeModeTab createCreativeTab(Component title, Supplier<ItemStack> icon, Consumer<Consumer<ItemStack>> itemPopulator) {
        return CreativeModeTab.builder()
                .title(title)
                .icon(icon)
                .displayItems((params, output) -> itemPopulator.accept(output::accept))
                .build();
    }
}
