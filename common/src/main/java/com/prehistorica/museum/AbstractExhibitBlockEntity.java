package com.prehistorica.museum;

import com.prehistorica.registry.ModBlockEntities;
import com.prehistorica.registry.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

/**
 * Shared persistent & client-synced block entity base for museum exhibit blocks
 * storing {@code EXHIBIT_SPECIES} and {@code EXHIBIT_POSE} via MC 26.4 implicit components.
 */
public class AbstractExhibitBlockEntity extends BlockEntity {
    public static final int POSE_COUNT = 4;

    private String speciesId = "";
    private int poseIndex = 0;

    public AbstractExhibitBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public String getSpeciesId() {
        return speciesId;
    }

    public int getPoseIndex() {
        return poseIndex;
    }

    public boolean hasSpecies() {
        return speciesId != null && !speciesId.isEmpty();
    }

    public void setSpeciesId(@Nullable String speciesId) {
        this.speciesId = speciesId == null ? "" : speciesId;
        syncToClients();
    }

    protected void setSpeciesIdQuiet(@Nullable String speciesId) {
        this.speciesId = speciesId == null ? "" : speciesId;
    }

    public void cyclePose() {
        this.poseIndex = (this.poseIndex + 1) % POSE_COUNT;
        syncToClients();
    }

    public void setPoseIndex(int poseIndex) {
        this.poseIndex = Math.floorMod(poseIndex, POSE_COUNT);
        syncToClients();
    }

    protected void syncToClients() {
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            BlockState state = this.getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, Block.UPDATE_ALL);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (hasSpecies()) {
            output.putString("Species", this.speciesId);
        }
        output.putInt("Pose", this.poseIndex);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.speciesId = input.getStringOr("Species", "");
        this.poseIndex = Math.floorMod(input.getIntOr("Pose", 0), POSE_COUNT);
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        this.speciesId = components.getOrDefault(ModDataComponents.EXHIBIT_SPECIES.get(), "");
        this.poseIndex = Math.floorMod(components.getOrDefault(ModDataComponents.EXHIBIT_POSE.get(), 0), POSE_COUNT);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (hasSpecies()) {
            components.set(ModDataComponents.EXHIBIT_SPECIES.get(), this.speciesId);
        }
        if (this.poseIndex != 0) {
            components.set(ModDataComponents.EXHIBIT_POSE.get(), this.poseIndex);
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public void removeComponentsFromTag(ValueOutput output) {
        super.removeComponentsFromTag(output);
        output.discard("Species");
        output.discard("Pose");
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }
}
