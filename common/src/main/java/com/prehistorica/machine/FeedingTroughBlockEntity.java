package com.prehistorica.machine;

import com.prehistorica.entity.DinoEntity;
import com.prehistorica.registry.ModBlockEntities;
import com.prehistorica.species.Diet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class FeedingTroughBlockEntity extends BlockEntity {
    public static final int MAX_PER_TYPE = 128;

    private int plantFood = 0;
    private int meatFood = 0;
    private int feedTick = 0;

    public FeedingTroughBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FEEDING_TROUGH.get(), pos, state);
    }

    public int getPlantFood() {
        return plantFood;
    }

    public int getMeatFood() {
        return meatFood;
    }

    public int addPlants(int amount) {
        int space = MAX_PER_TYPE - plantFood;
        int added = Math.min(space, Math.max(0, amount));
        if (added > 0) {
            plantFood += added;
            syncState();
        }
        return added;
    }

    public int addMeat(int amount) {
        int space = MAX_PER_TYPE - meatFood;
        int added = Math.min(space, Math.max(0, amount));
        if (added > 0) {
            meatFood += added;
            syncState();
        }
        return added;
    }

    public boolean hasFoodFor(Diet diet) {
        if (diet == Diet.PLANTS) {
            return plantFood > 0;
        }
        if (diet == Diet.MEAT || diet == Diet.FISH) {
            return meatFood > 0;
        }
        return plantFood > 0 || meatFood > 0;
    }

    public boolean consumeFor(Diet diet) {
        if (diet == Diet.PLANTS) {
            if (plantFood > 0) {
                plantFood--;
                syncState();
                return true;
            }
            return false;
        }
        if (diet == Diet.MEAT || diet == Diet.FISH) {
            if (meatFood > 0) {
                meatFood--;
                syncState();
                return true;
            }
            return false;
        }
        if (plantFood >= meatFood && plantFood > 0) {
            plantFood--;
            syncState();
            return true;
        }
        if (meatFood > 0) {
            meatFood--;
            syncState();
            return true;
        }
        return false;
    }

    public String statusSummary() {
        return "Plants: " + plantFood + "/" + MAX_PER_TYPE + " | Meat/Fish: " + meatFood + "/" + MAX_PER_TYPE;
    }

    public Component statusMessage() {
        return Component.translatable("message.prehistorica.feeding_trough.status",
                plantFood, MAX_PER_TYPE, meatFood, MAX_PER_TYPE);
    }

    private FeedingTroughBlock.TroughContent computeContentState() {
        boolean hasP = plantFood > 0;
        boolean hasM = meatFood > 0;
        if (!hasP && !hasM) {
            return FeedingTroughBlock.TroughContent.EMPTY;
        }
        if (hasP && hasM) {
            return (plantFood + meatFood >= 64)
                    ? FeedingTroughBlock.TroughContent.MIXED_FULL
                    : FeedingTroughBlock.TroughContent.MIXED_LOW;
        }
        if (hasP) {
            return plantFood >= 48
                    ? FeedingTroughBlock.TroughContent.PLANTS_FULL
                    : FeedingTroughBlock.TroughContent.PLANTS_LOW;
        }
        return meatFood >= 48
                ? FeedingTroughBlock.TroughContent.MEAT_FULL
                : FeedingTroughBlock.TroughContent.MEAT_LOW;
    }

    private void syncState() {
        setChanged();
        if (level != null && !level.isClientSide()) {
            BlockState current = level.getBlockState(worldPosition);
            if (current.getBlock() instanceof FeedingTroughBlock) {
                FeedingTroughBlock.TroughContent desired = computeContentState();
                if (current.getValue(FeedingTroughBlock.CONTENT) != desired) {
                    level.setBlock(worldPosition, current.setValue(FeedingTroughBlock.CONTENT, desired), 3);
                }
                if (current.getValue(FeedingTroughBlock.PART) == FeedingTroughBlock.TroughPart.LEFT) {
                    BlockPos partnerPos = worldPosition.relative(current.getValue(FeedingTroughBlock.FACING).getClockWise());
                    BlockState partnerState = level.getBlockState(partnerPos);
                    if (partnerState.getBlock() instanceof FeedingTroughBlock
                            && partnerState.getValue(FeedingTroughBlock.PART) == FeedingTroughBlock.TroughPart.RIGHT
                            && partnerState.getValue(FeedingTroughBlock.CONTENT) != desired) {
                        level.setBlock(partnerPos, partnerState.setValue(FeedingTroughBlock.CONTENT, desired), 3);
                    }
                }
            }
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FeedingTroughBlockEntity trough) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        trough.feedTick++;
        if (trough.feedTick < 40) {
            return;
        }
        trough.feedTick = 0;
        if (trough.plantFood <= 0 && trough.meatFood <= 0) {
            return;
        }

        // Feed hungry dinosaurs within 7.5 blocks centered on the 2-block trough!
        AABB box;
        if (state.hasProperty(FeedingTroughBlock.PART) && state.getValue(FeedingTroughBlock.PART) == FeedingTroughBlock.TroughPart.LEFT) {
            BlockPos rightPos = pos.relative(state.getValue(FeedingTroughBlock.FACING).getClockWise());
            box = new AABB(pos).minmax(new AABB(rightPos)).inflate(7.5);
        } else {
            box = new AABB(pos).inflate(7.5);
        }
        List<DinoEntity> dinos = serverLevel.getEntitiesOfClass(DinoEntity.class, box,
                d -> d.isAlive() && (d.getHunger() < 85 || d.getHealth() < d.getMaxHealth()));
        for (DinoEntity dino : dinos) {
            Diet diet = dino.species().diet();
            if (trough.consumeFor(diet)) {
                dino.restoreHunger(32);
                dino.heal(4.0f);
                serverLevel.playSound(null, pos, SoundEvents.GENERIC_EAT.value(), SoundSource.NEUTRAL, 0.85f, 0.95f + serverLevel.getRandom().nextFloat() * 0.2f);
                serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        dino.getX(), dino.getY() + dino.getBbHeight() * 0.7, dino.getZ(),
                        5, 0.35, 0.35, 0.35, 0.02);
                break; // Feed one bite per cycle so food drains naturally
            }
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("PlantFood", plantFood);
        output.putInt("MeatFood", meatFood);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        plantFood = Math.clamp(input.getIntOr("PlantFood", 0), 0, MAX_PER_TYPE);
        meatFood = Math.clamp(input.getIntOr("MeatFood", 0), 0, MAX_PER_TYPE);
    }
}
