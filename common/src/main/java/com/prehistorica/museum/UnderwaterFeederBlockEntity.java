package com.prehistorica.museum;

import com.prehistorica.entity.DinoEntity;
import com.prehistorica.registry.ModBlockEntities;
import com.prehistorica.species.Diet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * Waterlogged marine feeder block entity for aquatic and semi-aquatic exhibits.
 * Exposes {@link #hasFoodFor(Diet)} and {@link #tryFeed(DinoEntity)} for DinoSeekTroughGoal.
 */
public class UnderwaterFeederBlockEntity extends BlockEntity {
    public static final int MAX_PER_TYPE = 128;

    private int meatFood = 0;
    private int plantFood = 0;
    private int feedTick = 0;

    public UnderwaterFeederBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.UNDERWATER_FEEDER.get(), pos, state);
    }

    public int getMeatFood() {
        return meatFood;
    }

    public int getPlantFood() {
        return plantFood;
    }

    public UnderwaterFeederBlock.FeederContent computeContentState() {
        if (meatFood <= 0 && plantFood <= 0) {
            return UnderwaterFeederBlock.FeederContent.EMPTY;
        }
        if (meatFood > 0 && plantFood > 0) {
            return (meatFood + plantFood > 48)
                    ? UnderwaterFeederBlock.FeederContent.MIXED_FULL
                    : UnderwaterFeederBlock.FeederContent.MIXED_LOW;
        }
        if (plantFood > 0) {
            return (plantFood > 32)
                    ? UnderwaterFeederBlock.FeederContent.PLANTS_FULL
                    : UnderwaterFeederBlock.FeederContent.PLANTS_LOW;
        }
        return (meatFood > 32)
                ? UnderwaterFeederBlock.FeederContent.MEAT_FULL
                : UnderwaterFeederBlock.FeederContent.MEAT_LOW;
    }

    public int getComparatorSignal() {
        int total = meatFood + plantFood;
        if (total <= 0) {
            return 0;
        }
        return Math.clamp(1 + (total * 14) / (MAX_PER_TYPE * 2), 1, 15);
    }

    public void syncContentBlockState() {
        if (this.level == null || this.level.isClientSide()) {
            return;
        }
        BlockState state = this.getBlockState();
        if (state.hasProperty(UnderwaterFeederBlock.CONTENT)) {
            UnderwaterFeederBlock.FeederContent desired = computeContentState();
            if (state.getValue(UnderwaterFeederBlock.CONTENT) != desired) {
                state = state.setValue(UnderwaterFeederBlock.CONTENT, desired);
                this.level.setBlock(this.worldPosition, state, Block.UPDATE_ALL);
            }
        }
        this.level.updateNeighbourForOutputSignal(this.worldPosition, state.getBlock());
    }

    public int addMeat(int amount) {
        int added = Math.min(MAX_PER_TYPE - meatFood, Math.max(0, amount));
        if (added > 0) {
            meatFood += added;
            setChanged();
            syncContentBlockState();
        }
        return added;
    }

    public int addPlants(int amount) {
        int added = Math.min(MAX_PER_TYPE - plantFood, Math.max(0, amount));
        if (added > 0) {
            plantFood += added;
            setChanged();
            syncContentBlockState();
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
        return meatFood > 0 || plantFood > 0;
    }

    public boolean consumeFor(Diet diet) {
        if (diet == Diet.PLANTS) {
            if (plantFood > 0) {
                plantFood--;
                setChanged();
                syncContentBlockState();
                return true;
            }
            return false;
        }
        if (diet == Diet.MEAT || diet == Diet.FISH) {
            if (meatFood > 0) {
                meatFood--;
                setChanged();
                syncContentBlockState();
                return true;
            }
            return false;
        }
        if (meatFood >= plantFood && meatFood > 0) {
            meatFood--;
            setChanged();
            syncContentBlockState();
            return true;
        }
        if (plantFood > 0) {
            plantFood--;
            setChanged();
            syncContentBlockState();
            return true;
        }
        return false;
    }

    public boolean tryFeed(DinoEntity dino) {
        if (dino == null || !dino.isAlive() || dino.species() == null) {
            return false;
        }
        if (!consumeFor(dino.species().diet())) {
            return false;
        }
        dino.restoreHunger(35);
        dino.heal(4.0f);
        if (this.level instanceof ServerLevel sl) {
            sl.playSound(null, this.worldPosition, SoundEvents.GENERIC_EAT.value(), SoundSource.NEUTRAL, 0.8f, 1.0f);
            sl.sendParticles(ParticleTypes.BUBBLE,
                    this.worldPosition.getX() + 0.5, this.worldPosition.getY() + 0.9, this.worldPosition.getZ() + 0.5,
                    6, 0.35, 0.25, 0.35, 0.04);
            sl.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    dino.getX(), dino.getY() + dino.getBbHeight() * 0.6, dino.getZ(),
                    4, 0.3, 0.3, 0.3, 0.02);
        }
        return true;
    }

    public Component statusMessage() {
        return Component.translatable("message.prehistorica.underwater_feeder.status",
                meatFood, MAX_PER_TYPE, plantFood, MAX_PER_TYPE);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, UnderwaterFeederBlockEntity feeder) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (state.hasProperty(UnderwaterFeederBlock.CONTENT)
                && state.getValue(UnderwaterFeederBlock.CONTENT) != feeder.computeContentState()) {
            feeder.syncContentBlockState();
        }
        feeder.feedTick++;
        if (feeder.feedTick < 40) {
            return;
        }
        feeder.feedTick = 0;
        if (feeder.meatFood <= 0 && feeder.plantFood <= 0) {
            return;
        }
        if (!state.getValue(UnderwaterFeederBlock.WATERLOGGED)) {
            return;
        }
        AABB box = new AABB(pos).inflate(10.0);
        List<DinoEntity> dinos = serverLevel.getEntitiesOfClass(DinoEntity.class, box,
                d -> d.isAlive() && d.species().locomotion().isAquaticLike()
                        && (d.getHunger() < 85 || d.getHealth() < d.getMaxHealth()));
        for (DinoEntity dino : dinos) {
            if (feeder.tryFeed(dino)) {
                break;
            }
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("MeatFood", meatFood);
        output.putInt("PlantFood", plantFood);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        meatFood = Math.clamp(input.getIntOr("MeatFood", 0), 0, MAX_PER_TYPE);
        plantFood = Math.clamp(input.getIntOr("PlantFood", 0), 0, MAX_PER_TYPE);
    }
}
