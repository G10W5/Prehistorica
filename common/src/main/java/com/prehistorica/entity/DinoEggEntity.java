package com.prehistorica.entity;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.util.GeckoLibUtil;
import com.prehistorica.item.IncubatedEggItem;
import com.prehistorica.registry.ModEntities;
import com.prehistorica.registry.ModSounds;
import com.prehistorica.species.GrowthStage;
import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;
import java.util.function.Supplier;

/**
 * 3D in-world dinosaur egg placed by the player after incubation.
 * Shakes, wobbles, and cracks through 4 visual stages over 10 seconds (200 ticks), then hatches into a baby dinosaur!
 */
public class DinoEggEntity extends Entity implements GeoEntity {
    public static final int HATCH_DURATION_TICKS = 200; // 10 seconds

    private static final EntityDataAccessor<String> DATA_SPECIES_ID =
            SynchedEntityData.defineId(DinoEggEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> DATA_DNA_QUALITY =
            SynchedEntityData.defineId(DinoEggEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_HATCH_TICKS =
            SynchedEntityData.defineId(DinoEggEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_CRACK_STAGE =
            SynchedEntityData.defineId(DinoEggEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> DATA_PLACER_UUID =
            SynchedEntityData.defineId(DinoEggEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> DATA_MORPH_VARIANT =
            SynchedEntityData.defineId(DinoEggEntity.class, EntityDataSerializers.INT);

    private static final RawAnimation ANIM_STAGE_0 = RawAnimation.begin().thenLoop("animation.dino_egg.stage0");
    private static final RawAnimation ANIM_STAGE_1 = RawAnimation.begin().thenLoop("animation.dino_egg.stage1");
    private static final RawAnimation ANIM_STAGE_2 = RawAnimation.begin().thenLoop("animation.dino_egg.stage2");
    private static final RawAnimation ANIM_STAGE_3 = RawAnimation.begin().thenLoop("animation.dino_egg.stage3");

    private final AnimatableInstanceCache animCache = GeckoLibUtil.createInstanceCache(this);

    public DinoEggEntity(EntityType<? extends DinoEggEntity> type, Level level) {
        super(type, level);
        this.blocksBuilding = true;
    }

    public void configureEgg(String speciesId, int dnaQuality, String placerUuid) {
        configureEgg(speciesId, dnaQuality, -1, placerUuid);
    }

    public void configureEgg(String speciesId, int dnaQuality, int morphVariant, String placerUuid) {
        this.entityData.set(DATA_SPECIES_ID, speciesId == null ? "gallimimus" : speciesId);
        this.entityData.set(DATA_DNA_QUALITY, Math.clamp(dnaQuality, 1, 100));
        this.entityData.set(DATA_MORPH_VARIANT, morphVariant >= 0 && morphVariant <= 3 ? morphVariant : -1);
        this.entityData.set(DATA_HATCH_TICKS, 0);
        this.entityData.set(DATA_CRACK_STAGE, 0);
        this.entityData.set(DATA_PLACER_UUID, placerUuid == null ? "" : placerUuid);
    }

    public int getMorphVariant() {
        return this.entityData.get(DATA_MORPH_VARIANT);
    }

    public String getSpeciesId() {
        return this.entityData.get(DATA_SPECIES_ID);
    }

    public int getDnaQuality() {
        return this.entityData.get(DATA_DNA_QUALITY);
    }

    public int getHatchTicks() {
        return this.entityData.get(DATA_HATCH_TICKS);
    }

    public int getCrackStage() {
        return Math.clamp((int) this.entityData.get(DATA_CRACK_STAGE), 0, 3);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_SPECIES_ID, "gallimimus");
        builder.define(DATA_DNA_QUALITY, 100);
        builder.define(DATA_HATCH_TICKS, 0);
        builder.define(DATA_CRACK_STAGE, 0);
        builder.define(DATA_PLACER_UUID, "");
        builder.define(DATA_MORPH_VARIANT, -1);
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();

        // Gravity so egg rests cleanly on ground or settles gently onto the seabed underwater
        if (!this.isNoGravity()) {
            double grav = this.isInWater() ? -0.025 : -0.06;
            this.setDeltaMovement(this.getDeltaMovement().add(0.0, grav, 0.0));
        }
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setDeltaMovement(this.getDeltaMovement().multiply(0.7, this.isInWater() ? 0.8 : 0.92, 0.7));

        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        if (this.isInWater() && this.tickCount % 12 == 0) {
            serverLevel.sendParticles(ParticleTypes.BUBBLE,
                    this.getX() + (this.random.nextDouble() - 0.5) * 0.35,
                    this.getY() + 0.35,
                    this.getZ() + (this.random.nextDouble() - 0.5) * 0.35,
                    2, 0.08, 0.1, 0.08, 0.02);
        }

        boolean inNest = serverLevel.getBlockState(this.blockPosition()).getBlock() instanceof com.prehistorica.park.StrawNestBlock
                || serverLevel.getBlockState(this.blockPosition().below()).getBlock() instanceof com.prehistorica.park.StrawNestBlock;
        int ticks = getHatchTicks() + (inNest ? 2 : 1);
        this.entityData.set(DATA_HATCH_TICKS, ticks);

        if (inNest && !this.isInWater() && this.tickCount % 10 == 0) {
            serverLevel.sendParticles(ParticleTypes.SMALL_FLAME,
                    this.getX() + (this.random.nextDouble() - 0.5) * 0.45,
                    this.getY() + 0.25,
                    this.getZ() + (this.random.nextDouble() - 0.5) * 0.45,
                    1, 0.02, 0.04, 0.02, 0.005);
        }

        int prevStage = getCrackStage();
        int newStage = ticks >= 165 ? 3 : ticks >= 115 ? 2 : ticks >= 55 ? 1 : 0;
        if (newStage != prevStage) {
            this.entityData.set(DATA_CRACK_STAGE, newStage);
            serverLevel.playSound(null, this.blockPosition(), SoundEvents.TURTLE_EGG_CRACK,
                    SoundSource.BLOCKS, 1.0f, 0.9f + newStage * 0.12f);
            spawnShellParticles(serverLevel, 8 + newStage * 4);
        } else if (ticks % 28 == 0) {
            // Periodic subtle shell rattle & micro-chip particles
            serverLevel.playSound(null, this.blockPosition(), SoundEvents.SNIFFER_EGG_CRACK,
                    SoundSource.BLOCKS, 0.55f, 1.05f + this.random.nextFloat() * 0.25f);
            spawnShellParticles(serverLevel, 3);
        }

        if (ticks >= HATCH_DURATION_TICKS) {
            hatchNow(serverLevel);
        }
    }

    private void spawnShellParticles(ServerLevel serverLevel, int count) {
        serverLevel.sendParticles(
                new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState()),
                this.getX(), this.getY() + 0.35, this.getZ(),
                count, 0.18, 0.22, 0.18, 0.08
        );
    }

    private void hatchNow(ServerLevel serverLevel) {
        String sid = getSpeciesId();
        Supplier<EntityType<DinoEntity>> typeSupplier = ModEntities.bySpecies(sid);
        if (typeSupplier != null) {
            DinoEntity hatchling = typeSupplier.get().create(serverLevel, EntitySpawnReason.BREEDING);
            if (hatchling != null) {
                hatchling.setPos(this.getX(), this.getY() + 0.05, this.getZ());
                hatchling.setYRot(this.getYRot());
                hatchling.initializeSpawnedDino(GrowthStage.HATCHLING, getDnaQuality());
                int morph = getMorphVariant();
                if (morph >= 0 && morph <= 3) {
                    hatchling.setColorVariant(morph);
                }
                serverLevel.addFreshEntity(hatchling);

                // Notify placer & award species advancements!
                String uuidStr = this.entityData.get(DATA_PLACER_UUID);
                if (!uuidStr.isEmpty()) {
                    try {
                        Player placer = serverLevel.getPlayerByUUID(UUID.fromString(uuidStr));
                        if (placer instanceof net.minecraft.server.level.ServerPlayer sp) {
                            com.prehistorica.advancement.PrehistoricaAdvancements.grantSpecies(sp, sid);
                        }
                        if (placer != null && placer.distanceToSqr(this) <= 100.0) {
                            SpeciesDefinition def = SpeciesRegistry.byId(sid);
                            String name = def != null ? def.displayName() : sid;
                            placer.sendOverlayMessage(Component.translatable("message.prehistorica.egg.hatched", name)
                                    .withStyle(ChatFormatting.GREEN));
                        }
                    } catch (IllegalArgumentException ignored) {
                    }
                }
            }
        }

        serverLevel.playSound(null, this.blockPosition(), SoundEvents.TURTLE_EGG_HATCH, SoundSource.BLOCKS, 1.1f, 1.0f);
        serverLevel.playSound(null, this.blockPosition(), ModSounds.INCUBATOR_HATCH.get(), SoundSource.BLOCKS, 0.9f, 1.1f);
        spawnShellParticles(serverLevel, 24);
        serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                this.getX(), this.getY() + 0.45, this.getZ(), 14, 0.35, 0.35, 0.35, 0.05);
        this.discard();
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        // Shift+Right-click picks up the egg safely before it hatches!
        if (player.isShiftKeyDown() && hand == InteractionHand.MAIN_HAND) {
            if (!this.level().isClientSide()) {
                ItemStack eggItem = IncubatedEggItem.createStack(new com.prehistorica.genetic.DnaData(getSpeciesId(), getDnaQuality(), getMorphVariant()));
                if (!player.getInventory().add(eggItem)) {
                    player.drop(eggItem, false, net.minecraft.util.Prediction.SERVER_ONLY);
                }
                this.level().playSound(null, this.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.8f, 1.1f);
                this.discard();
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource source, float amount) {
        // Players punching the egg gently pick it up instead of destroying their hard-earned 100% DNA egg!
        if (source.getEntity() instanceof Player player) {
            ItemStack eggItem = IncubatedEggItem.createStack(new com.prehistorica.genetic.DnaData(getSpeciesId(), getDnaQuality(), getMorphVariant()));
            if (!player.getAbilities().instabuild && !player.getInventory().add(eggItem)) {
                player.drop(eggItem, false, net.minecraft.util.Prediction.SERVER_ONLY);
            }
            serverLevel.playSound(null, this.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.8f, 1.0f);
            this.discard();
            return true;
        }
        return false;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.putString("SpeciesId", getSpeciesId());
        output.putInt("DnaQuality", getDnaQuality());
        output.putInt("HatchTicks", getHatchTicks());
        output.putInt("CrackStage", getCrackStage());
        output.putString("PlacerUuid", this.entityData.get(DATA_PLACER_UUID));
        output.putInt("MorphVariant", getMorphVariant());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        this.entityData.set(DATA_SPECIES_ID, input.getString("SpeciesId").orElse("gallimimus"));
        this.entityData.set(DATA_DNA_QUALITY, Math.clamp(input.getIntOr("DnaQuality", 100), 1, 100));
        this.entityData.set(DATA_HATCH_TICKS, Math.max(0, input.getIntOr("HatchTicks", 0)));
        this.entityData.set(DATA_CRACK_STAGE, Math.clamp(input.getIntOr("CrackStage", 0), 0, 3));
        this.entityData.set(DATA_PLACER_UUID, input.getString("PlacerUuid").orElse(""));
        this.entityData.set(DATA_MORPH_VARIANT, input.getIntOr("MorphVariant", -1));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>("egg_shake", 2, state -> switch (getCrackStage()) {
            case 1 -> state.setAndContinue(ANIM_STAGE_1);
            case 2 -> state.setAndContinue(ANIM_STAGE_2);
            case 3 -> state.setAndContinue(ANIM_STAGE_3);
            default -> state.setAndContinue(ANIM_STAGE_0);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animCache;
    }
}
