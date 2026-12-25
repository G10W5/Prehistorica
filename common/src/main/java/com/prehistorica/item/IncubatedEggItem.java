package com.prehistorica.item;

import com.prehistorica.entity.DinoEggEntity;
import com.prehistorica.genetic.DnaData;
import com.prehistorica.registry.ModDataComponents;
import com.prehistorica.registry.ModEntities;
import com.prehistorica.registry.ModItems;
import com.prehistorica.species.Locomotion;
import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;

public class IncubatedEggItem extends Item {
    public IncubatedEggItem(Properties properties) {
        super(properties);
    }

    public static ItemStack createStack(String speciesId, int quality) {
        return createStack(new DnaData(speciesId, quality, -1));
    }

    public static ItemStack createStack(DnaData data) {
        ItemStack stack = new ItemStack(ModItems.INCUBATED_EGG.get());
        stack.set(ModDataComponents.DNA_DATA.get(), data);
        return stack;
    }

    public static DnaData getDna(ItemStack stack) {
        return stack.get(ModDataComponents.DNA_DATA.get());
    }

    private static boolean isAquaticSpecies(DnaData dna) {
        SpeciesDefinition def = dna != null ? SpeciesRegistry.byId(dna.speciesId()) : null;
        return def != null && def.locomotion() == Locomotion.AQUATIC;
    }

    @Override
    public Component getName(ItemStack stack) {
        DnaData data = getDna(stack);
        if (data != null) {
            SpeciesDefinition def = SpeciesRegistry.byId(data.speciesId());
            String speciesName = def != null ? def.displayName() : data.speciesId();
            return Component.translatable("item.prehistorica.incubated_egg.named", speciesName);
        }
        return super.getName(stack);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        DnaData dna = getDna(stack);
        if (dna == null || ModEntities.bySpecies(dna.speciesId()) == null || !isAquaticSpecies(dna)) {
            return InteractionResult.PASS;
        }
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResult.PASS;
        }
        BlockPos waterPos = hit.getBlockPos();
        if (!level.getFluidState(waterPos).is(FluidTags.WATER)) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel serverLevel) {
            spawnEggEntity(serverLevel, player, stack, dna, waterPos.getX() + 0.5, waterPos.getY() + 0.25, waterPos.getZ() + 0.5);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        ItemStack stack = context.getItemInHand();
        DnaData dna = getDna(stack);
        if (dna == null || ModEntities.bySpecies(dna.speciesId()) == null) {
            return InteractionResult.FAIL;
        }

        BlockPos clicked = context.getClickedPos();
        Direction face = context.getClickedFace();
        Vec3 clickLoc = context.getClickLocation();
        boolean onNest = level.getBlockState(clicked).getBlock() instanceof com.prehistorica.park.StrawNestBlock;
        double spawnX = onNest ? clicked.getX() + 0.5 : (face == Direction.UP ? clickLoc.x : clicked.getX() + 0.5 + face.getStepX() * 0.65);
        double spawnY = onNest ? clicked.getY() + 0.16 : (face == Direction.UP ? clickLoc.y : clicked.getY() + (face == Direction.DOWN ? -0.75 : 0.05));
        double spawnZ = onNest ? clicked.getZ() + 0.5 : (face == Direction.UP ? clickLoc.z : clicked.getZ() + 0.5 + face.getStepZ() * 0.65);

        if (isAquaticSpecies(dna)) {
            BlockPos spawnPos = BlockPos.containing(spawnX, spawnY + 0.1, spawnZ);
            boolean hasWater = level.getFluidState(spawnPos).is(FluidTags.WATER)
                    || level.getFluidState(clicked.relative(face)).is(FluidTags.WATER)
                    || level.getFluidState(clicked).is(FluidTags.WATER);
            if (!hasWater) {
                Player player = context.getPlayer();
                if (!level.isClientSide() && player != null) {
                    player.sendOverlayMessage(Component.translatable("message.prehistorica.egg.water_only").withStyle(ChatFormatting.AQUA));
                }
                return InteractionResult.FAIL;
            }
        }

        if (level instanceof ServerLevel serverLevel) {
            spawnEggEntity(serverLevel, context.getPlayer(), stack, dna, spawnX, spawnY, spawnZ);
        }
        return InteractionResult.SUCCESS;
    }

    private void spawnEggEntity(ServerLevel serverLevel, Player player, ItemStack stack, DnaData dna, double spawnX, double spawnY, double spawnZ) {
        DinoEggEntity egg = ModEntities.DINO_EGG.get().create(serverLevel, EntitySpawnReason.SPAWN_ITEM_USE);
        if (egg != null) {
            float yRot = player != null ? player.getYRot() + 180.0f : 0.0f;
            egg.setPos(spawnX, spawnY, spawnZ);
            egg.setYRot(yRot);
            egg.configureEgg(dna.speciesId(), dna.quality(), dna.morphVariant(), player != null ? player.getUUID().toString() : "");
            serverLevel.addFreshEntity(egg);
            serverLevel.playSound(null, BlockPos.containing(spawnX, spawnY, spawnZ),
                    SoundEvents.SNIFFER_EGG_PLOP, SoundSource.BLOCKS, 1.0f, 1.05f);
            if (player == null || !player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        DnaData data = getDna(stack);
        if (data == null) {
            tooltip.accept(Component.translatable("tooltip.prehistorica.incubated_egg.empty").withStyle(ChatFormatting.GRAY));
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
        if (def != null && def.locomotion() == Locomotion.AQUATIC) {
            tooltip.accept(Component.translatable("tooltip.prehistorica.incubated_egg.water").withStyle(ChatFormatting.AQUA));
        } else {
            tooltip.accept(Component.translatable("tooltip.prehistorica.incubated_egg.land").withStyle(ChatFormatting.GOLD));
        }
    }
}
