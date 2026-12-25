package com.prehistorica.item;

import com.prehistorica.entity.DinoEntity;
import com.prehistorica.registry.ModEntities;
import com.prehistorica.species.GrowthStage;
import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class DinoSpawnEggItem extends Item {
    private final String speciesId;

    public DinoSpawnEggItem(String speciesId, Properties properties) {
        super(properties);
        this.speciesId = speciesId;
    }

    public String speciesId() {
        return this.speciesId;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        BlockPos pos = context.getClickedPos();
        Direction face = context.getClickedFace();
        BlockPos spawnPos = level.getBlockState(pos).getCollisionShape(level, pos).isEmpty() ? pos : pos.relative(face);
        return spawnAt(serverLevel, spawnPos, context.getPlayer(), context.getItemInHand());
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResult.PASS;
        }
        BlockPos pos = hit.getBlockPos();
        if (!(level.getBlockState(pos).getBlock() instanceof LiquidBlock)) {
            return InteractionResult.PASS;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        return spawnAt(serverLevel, pos, player, stack);
    }

    private InteractionResult spawnAt(ServerLevel serverLevel, BlockPos spawnPos, Player player, ItemStack stack) {
        Supplier<EntityType<DinoEntity>> typeSupplier = ModEntities.bySpecies(speciesId);
        if (typeSupplier == null) {
            return InteractionResult.FAIL;
        }
        DinoEntity dino = typeSupplier.get().create(serverLevel, EntitySpawnReason.SPAWN_ITEM_USE);
        if (dino == null) {
            return InteractionResult.FAIL;
        }
        dino.setPos(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5);
        boolean spawnBaby = player != null && player.isShiftKeyDown();
        dino.initializeSpawnedDino(spawnBaby ? GrowthStage.HATCHLING : GrowthStage.ADULT, 80);
        serverLevel.addFreshEntity(dino);

        if (player == null || !player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        SpeciesDefinition def = SpeciesRegistry.byId(speciesId);
        if (def != null) {
            tooltip.accept(Component.literal("Right-click: Spawn Adult " + def.displayName()).withStyle(ChatFormatting.GRAY));
            tooltip.accept(Component.literal("Shift + Right-click: Spawn Hatchling").withStyle(ChatFormatting.AQUA));
        }
    }
}
