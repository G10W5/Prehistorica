package com.prehistorica.entity;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.util.GeckoLibUtil;
import com.prehistorica.genetic.DnaData;
import com.prehistorica.item.FertilizedEggItem;
import com.prehistorica.species.Diet;
import com.prehistorica.species.GrowthStage;
import com.prehistorica.species.Locomotion;
import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import com.prehistorica.species.Temperament;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

public class DinoEntity extends Animal implements GeoEntity {
    private static final EntityDataAccessor<Integer> DATA_GROWTH_STAGE =
            SynchedEntityData.defineId(DinoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_GROWTH_TICKS =
            SynchedEntityData.defineId(DinoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_FEMALE =
            SynchedEntityData.defineId(DinoEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_HUNGER =
            SynchedEntityData.defineId(DinoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_DNA_QUALITY =
            SynchedEntityData.defineId(DinoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_IMPRINT_COUNT =
            SynchedEntityData.defineId(DinoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> DATA_OWNER_UUID =
            SynchedEntityData.defineId(DinoEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Boolean> DATA_SITTING =
            SynchedEntityData.defineId(DinoEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_ATTACK_TICKS =
            SynchedEntityData.defineId(DinoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_COLOR_VARIANT =
            SynchedEntityData.defineId(DinoEntity.class, EntityDataSerializers.INT);

    /** Number of natural color morphs every species ships with (textures: id.png, id_v1.png .. id_v3.png). */
    public static final int COLOR_VARIANT_COUNT = 4;

    private static final Set<Item> PLANT_FOODS = Set.of(
            Items.WHEAT, Items.CARROT, Items.APPLE, Items.SWEET_BERRIES,
            Items.MELON_SLICE, Items.HAY_BLOCK, Items.SHORT_GRASS, Items.FERN,
            Items.OAK_LEAVES, Items.JUNGLE_LEAVES, Items.KELP, Items.BEETROOT
    );

    private static final Set<Item> MEAT_FOODS = Set.of(
            Items.BEEF, Items.COOKED_BEEF, Items.PORKCHOP, Items.COOKED_PORKCHOP,
            Items.MUTTON, Items.COOKED_MUTTON, Items.CHICKEN, Items.COOKED_CHICKEN,
            Items.RABBIT, Items.COOKED_RABBIT, Items.COD, Items.COOKED_COD,
            Items.SALMON, Items.COOKED_SALMON, Items.TROPICAL_FISH, Items.ROTTEN_FLESH
    );

    private final AnimatableInstanceCache animCache = GeckoLibUtil.createInstanceCache(this);
    private final String speciesId;
    private final SpeciesDefinition species;
    private final RawAnimation idleAnim;
    private final RawAnimation walkAnim;
    private final RawAnimation attackAnim;
    private int hungerTickCounter = 0;

    public DinoEntity(EntityType<? extends Animal> type, Level level, String speciesId) {
        super(type, level);
        this.speciesId = speciesId;
        SpeciesDefinition found = SpeciesRegistry.byId(speciesId);
        if (found == null) {
            throw new IllegalStateException("Unknown dinosaur species: " + speciesId);
        }
        this.species = found;
        this.idleAnim = RawAnimation.begin().thenLoop("animation." + speciesId + ".idle");
        this.walkAnim = RawAnimation.begin().thenLoop("animation." + speciesId + ".walk");
        this.attackAnim = RawAnimation.begin().thenPlay("animation." + speciesId + ".attack");
        this.setPersistenceRequired();
        if (this.species.locomotion() == Locomotion.FLYING) {
            this.moveControl = new FlyingMoveControl(this, 20, true);
            this.navigation = new FlyingPathNavigation(this, level);
            this.setPathfindingMalus(PathType.WATER, -1.0f);
        } else if (this.species.locomotion() == Locomotion.AQUATIC) {
            // applyGravity=false prevents SmoothSwimmingMoveControl from adding constant +0.005 upward float!
            this.moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.02f, 0.1f, false);
            WaterBoundPathNavigation waterNav = new WaterBoundPathNavigation(this, level);
            waterNav.setCanFloat(false);
            this.navigation = waterNav;
            this.setPathfindingMalus(PathType.WATER, 0.0f);
        }
        this.registerSpeciesGoals();
        if (!level.isClientSide()) {
            this.entityData.set(DATA_COLOR_VARIANT, this.random.nextInt(COLOR_VARIANT_COUNT));
        }
    }

    public static AttributeSupplier.Builder createAttributes(SpeciesDefinition def) {
        return Animal.createAnimalAttributes()
                .add(Attributes.MAX_HEALTH, def.maxHealth())
                .add(Attributes.MOVEMENT_SPEED, def.speed())
                .add(Attributes.FLYING_SPEED, Math.max(0.48, def.speed() * 1.9))
                .add(Attributes.ATTACK_DAMAGE, def.damage())
                .add(Attributes.FOLLOW_RANGE, 28.0);
    }

    public String speciesId() {
        return speciesId;
    }

    public SpeciesDefinition species() {
        return species;
    }

    public void initializeSpawnedDino(GrowthStage stage, int dnaQuality) {
        setGrowthStage(stage);
        setGrowthTicks(0);
        setFemale(this.random.nextBoolean());
        setColorVariant(this.random.nextInt(COLOR_VARIANT_COUNT));
        setHunger(100);
        setDnaQuality(Mth.clamp(dnaQuality, 1, 100));
        setHealth(getMaxHealth());
        refreshDimensions();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_GROWTH_STAGE, GrowthStage.HATCHLING.ordinal());
        builder.define(DATA_GROWTH_TICKS, 0);
        builder.define(DATA_FEMALE, false);
        builder.define(DATA_HUNGER, 100);
        builder.define(DATA_DNA_QUALITY, 75);
        builder.define(DATA_IMPRINT_COUNT, 0);
        builder.define(DATA_OWNER_UUID, "");
        builder.define(DATA_SITTING, false);
        builder.define(DATA_ATTACK_TICKS, 0);
        builder.define(DATA_COLOR_VARIANT, 0);
    }

    @Override
    protected void registerGoals() {
        // Basic goals registered before species field is set; locomotion & species-specific goals added in registerSpeciesGoals()
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(4, new FollowOwnerDinoGoal(this, 1.15, 10.0f, 3.0f));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0f));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    private void registerSpeciesGoals() {
        Locomotion loco = species.locomotion();
        if (loco == Locomotion.LAND) {
            this.goalSelector.addGoal(0, new FloatGoal(this));
            this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.85));
        } else if (loco == Locomotion.FLYING) {
            this.goalSelector.addGoal(0, new FloatGoal(this));
            this.goalSelector.addGoal(5, new DinoSoarGoal(this, 1.1));
        } else if (loco == Locomotion.AQUATIC) {
            this.goalSelector.addGoal(5, new DinoSeekWaterGoal(this, 1.0));
            this.goalSelector.addGoal(6, new DinoDeepSwimGoal(this, 1.0));
        }

        this.goalSelector.addGoal(3, new TemptGoal(this, 1.1, this::isFood, false));

        if (species.temperament() == Temperament.SKITTISH) {
            this.goalSelector.addGoal(1, new PanicGoal(this, 1.45));
            this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, DinoEntity.class, 12.0f, 1.2, 1.45,
                    other -> other instanceof DinoEntity d && d.species().diet().eatsMeat()));
            this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 8.0f, 1.15, 1.4,
                    e -> e instanceof Player p && p.isSprinting() && !isOwnedBy(p)));
        } else {
            this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.25, true));
            HurtByTargetGoal hurtGoal = new HurtByTargetGoal(this);
            if (species.temperament() == Temperament.AGGRESSIVE) {
                hurtGoal.setAlertOthers(DinoEntity.class);
            }
            this.targetSelector.addGoal(1, hurtGoal);

            if (species.diet().eatsMeat()) {
                this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                        (target, level) -> target instanceof Player p
                                && !p.isCreative()
                                && !p.isSpectator()
                                && !isImprinted()
                                && getGrowthStage() != GrowthStage.HATCHLING
                                && !isOwnedBy(p)
                                && (loco != Locomotion.AQUATIC || p.isInWater())));
                this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Animal.class, 20, true, false,
                        (target, level) -> shouldHuntPrey(target) && (loco != Locomotion.AQUATIC || target.isInWater())));
            }
        }
    }

    @Override
    protected int decreaseAirSupply(int currentAir) {
        if (this.species != null && this.species.locomotion() == Locomotion.AQUATIC) {
            return currentAir;
        }
        return super.decreaseAirSupply(currentAir);
    }

    @Override
    public boolean isPushedByFluid() {
        if (this.species != null && this.species.locomotion() == Locomotion.AQUATIC) {
            return false;
        }
        return super.isPushedByFluid();
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
        if (this.species != null && this.species.locomotion() == Locomotion.FLYING) {
            return false;
        }
        return super.causeFallDamage(fallDistance, multiplier, source);
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
        if (this.species != null && this.species.locomotion() == Locomotion.FLYING) {
            return;
        }
        super.checkFallDamage(y, onGround, state, pos);
    }

    @Override
    protected void travelInWater(Vec3 travelVector, double gravity, boolean isFalling, double oldY) {
        if (this.species != null && this.species.locomotion() == Locomotion.AQUATIC && this.isEffectiveAi()) {
            // Exact vanilla fish-like submerged 3D swimming with zero unwanted surface floating
            this.moveRelative(0.02f + this.getSpeed() * 0.08f, travelVector);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
            if (this.getTarget() == null) {
                this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.002, 0.0));
            }
            this.calculateEntityAnimation(false);
            return;
        }
        super.travelInWater(travelVector, gravity, isFalling, oldY);
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.species != null && this.species.locomotion() == Locomotion.FLYING && this.isEffectiveAi() && !this.isInWater() && this.isNoGravity()) {
            this.moveRelative(this.getSpeed() * 0.22f, travelVector);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.91));
            this.calculateEntityAnimation(false);
            return;
        }
        super.travel(travelVector);
    }

    private boolean shouldHuntPrey(LivingEntity target) {
        if (target == this || getGrowthStage() == GrowthStage.HATCHLING || getHunger() > 75) {
            return false;
        }
        if (target instanceof DinoEntity other) {
            if (other.speciesId().equals(this.speciesId)) {
                return false;
            }
            if (this.isImprinted() && other.isImprinted() && this.getOwnerUuidString().equals(other.getOwnerUuidString())) {
                return false;
            }
            return other.species().scale() <= this.species().scale();
        }
        return true;
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (!this.level().isClientSide()) {
            // Attack animation countdown
            int attackTicks = this.entityData.get(DATA_ATTACK_TICKS);
            if (attackTicks > 0) {
                this.entityData.set(DATA_ATTACK_TICKS, attackTicks - 1);
            }

            // Growth progression: HATCHLING -> JUVENILE -> ADULT
            GrowthStage stage = getGrowthStage();
            if (stage != GrowthStage.ADULT) {
                int ticks = getGrowthTicks() + 1;
                int threshold = stage == GrowthStage.HATCHLING ? species.hatchlingTicks() : species.juvenileTicks();
                if (ticks >= threshold) {
                    GrowthStage next = stage.next();
                    setGrowthStage(next);
                    setGrowthTicks(0);
                    refreshDimensions();
                    if (this.level() instanceof ServerLevel serverLevel) {
                        serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + getBbHeight() * 0.6, getZ(), 10, 0.5, 0.4, 0.5, 0.05);
                    }
                } else {
                    setGrowthTicks(ticks);
                    if (ticks % 100 == 0) {
                        refreshDimensions();
                    }
                }
            }

            // Gradual hunger depletion (every 200 ticks = 10s)
            hungerTickCounter++;
            if (hungerTickCounter >= 200) {
                hungerTickCounter = 0;
                int h = getHunger();
                if (h > 0) {
                    setHunger(h - 1);
                }
            }

            // Imprinted dinos defend their owner if owner is hurt
            if (isImprinted() && species.temperament() != Temperament.SKITTISH && getTarget() == null) {
                Player owner = getOwnerPlayer();
                if (owner != null && owner.getLastHurtByMob() != null && owner.getLastHurtByMob() != this && owner.distanceTo(this) < 20.0f) {
                    setTarget(owner.getLastHurtByMob());
                }
            }
        }
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, net.minecraft.world.entity.Entity target) {
        this.entityData.set(DATA_ATTACK_TICKS, 12);
        var attackSound = com.prehistorica.registry.ModSounds.attack(this.speciesId);
        if (attackSound != null) {
            this.playSound(attackSound, 1.0f, this.isBaby() ? 1.45f : 1.0f);
        }
        boolean hit = super.doHurtTarget(level, target);
        if (hit && species.diet().eatsMeat()) {
            restoreHunger(12);
        }
        return hit;
    }

    @Nullable
    @Override
    protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        return com.prehistorica.registry.ModSounds.ambient(this.speciesId);
    }

    @Nullable
    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
        return com.prehistorica.registry.ModSounds.hurt(this.speciesId);
    }

    @Nullable
    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return com.prehistorica.registry.ModSounds.death(this.speciesId);
    }

    @Override
    public boolean isFood(ItemStack stack) {
        if (species == null) {
            return false;
        }
        Diet diet = species.diet();
        if (diet.eatsPlants() && PLANT_FOODS.contains(stack.getItem())) {
            return true;
        }
        return diet.eatsMeat() && MEAT_FOODS.contains(stack.getItem());
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (stack.getItem() instanceof com.prehistorica.item.FieldJournalItem) {
            if (this.level().isClientSide()) {
                com.prehistorica.item.FieldJournalItem.setOpenVisual(stack, true);
                player.playSound(SoundEvents.BOOK_PAGE_TURN, 1.0f, 1.0f);
                com.prehistorica.Prehistorica.openFieldJournalForDinoClient(hand, this);
            }
            return InteractionResult.SUCCESS;
        }

        if (isFood(stack)) {
            if (!this.level().isClientSide()) {
                restoreHunger(25);
                heal(4.0f);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                playSound(SoundEvents.GENERIC_EAT.value(), 1.0f, 1.0f);
                if (this.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + getBbHeight() * 0.7, getZ(), 5, 0.3, 0.3, 0.3, 0.02);
                }

                GrowthStage stage = getGrowthStage();
                if (stage != GrowthStage.ADULT) {
                    // Feeding speeds up growth
                    setGrowthTicks(getGrowthTicks() + 1500);
                    // Imprinting for hatchlings (3 feeds -> imprinted!)
                    if (stage == GrowthStage.HATCHLING && !isImprinted()) {
                        int count = this.entityData.get(DATA_IMPRINT_COUNT) + 1;
                        this.entityData.set(DATA_IMPRINT_COUNT, count);
                        if (count >= 3) {
                            this.entityData.set(DATA_OWNER_UUID, player.getUUID().toString());
                            if (this.level() instanceof ServerLevel serverLevel) {
                                serverLevel.sendParticles(ParticleTypes.HEART, getX(), getY() + getBbHeight(), getZ(), 10, 0.4, 0.4, 0.4, 0.05);
                            }
                            player.sendOverlayMessage(Component.literal(species.displayName() + " imprinted on you!").withStyle(ChatFormatting.GREEN));
                        } else {
                            player.sendOverlayMessage(Component.literal("Imprinting progress: " + count + "/3").withStyle(ChatFormatting.AQUA));
                        }
                    }
                } else if (getHunger() >= 60 && canFallInLove()) {
                    setInLove(player);
                }
            }
            return InteractionResult.SUCCESS;
        }

        if (stack.isEmpty() && hand == InteractionHand.MAIN_HAND && player.isShiftKeyDown() && isOwnedBy(player)) {
            if (!this.level().isClientSide()) {
                boolean nextSit = !isDinoSitting();
                setDinoSitting(nextSit);
                player.sendOverlayMessage(Component.literal(species.displayName() + (nextSit ? " is now staying." : " is now following you.")).withStyle(ChatFormatting.YELLOW));
            }
            return InteractionResult.SUCCESS;
        }

        return super.mobInteract(player, hand);
    }

    @Override
    public boolean canMate(Animal other) {
        if (other == this || !(other instanceof DinoEntity partner)) {
            return false;
        }
        if (!partner.speciesId().equals(this.speciesId)) {
            return false;
        }
        if (this.getGrowthStage() != GrowthStage.ADULT || partner.getGrowthStage() != GrowthStage.ADULT) {
            return false;
        }
        if (this.isFemale() == partner.isFemale()) {
            return false;
        }
        return this.isInLove() && partner.isInLove();
    }

    @Override
    public void spawnChildFromBreeding(ServerLevel level, Animal partner) {
        int inheritedQuality = partner instanceof DinoEntity other
                ? DnaData.inheritQuality(this.getDnaQuality(), other.getDnaQuality(), this.random)
                : this.getDnaQuality();
        ItemStack egg = FertilizedEggItem.createStack(this.speciesId, inheritedQuality);
        this.spawnAtLocation(level, egg);

        this.setAge(6000);
        partner.setAge(6000);
        this.resetLove();
        partner.resetLove();
        level.sendParticles(ParticleTypes.HEART, getX(), getY() + getBbHeight(), getZ(), 8, 0.5, 0.5, 0.5, 0.05);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        // Breeding produces a FertilizedEggItem in spawnChildFromBreeding()
        return null;
    }

    @Override
    public boolean isBaby() {
        return getGrowthStage() == GrowthStage.HATCHLING;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_GROWTH_STAGE.equals(key) || DATA_GROWTH_TICKS.equals(key)) {
            this.refreshDimensions();
        }
    }

    public float getGrowthScaleFraction() {
        GrowthStage stage = getGrowthStage();
        if (stage == GrowthStage.ADULT) {
            return 1.0f;
        }
        if (stage == GrowthStage.HATCHLING) {
            float t = Mth.clamp((float) getGrowthTicks() / Math.max(1, species.hatchlingTicks()), 0.0f, 1.0f);
            return Mth.lerp(t, GrowthStage.HATCHLING.scaleMultiplier(), GrowthStage.JUVENILE.scaleMultiplier());
        }
        float t = Mth.clamp((float) getGrowthTicks() / Math.max(1, species.juvenileTicks()), 0.0f, 1.0f);
        return Mth.lerp(t, GrowthStage.JUVENILE.scaleMultiplier(), GrowthStage.ADULT.scaleMultiplier());
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        float mult = getGrowthScaleFraction();
        return EntityDimensions.scalable(species.hitboxWidth() * mult, species.hitboxHeight() * mult);
    }

    public float getVisualScale() {
        return species.scale() * getGrowthScaleFraction();
    }

    // --- Accessors ---

    public GrowthStage getGrowthStage() {
        int ord = this.entityData.get(DATA_GROWTH_STAGE);
        GrowthStage[] values = GrowthStage.values();
        return (ord >= 0 && ord < values.length) ? values[ord] : GrowthStage.HATCHLING;
    }

    public void setGrowthStage(GrowthStage stage) {
        this.entityData.set(DATA_GROWTH_STAGE, stage.ordinal());
    }

    public int getGrowthTicks() {
        return this.entityData.get(DATA_GROWTH_TICKS);
    }

    public void setGrowthTicks(int ticks) {
        this.entityData.set(DATA_GROWTH_TICKS, Math.max(0, ticks));
    }

    public boolean isFemale() {
        return this.entityData.get(DATA_FEMALE);
    }

    public void setFemale(boolean female) {
        this.entityData.set(DATA_FEMALE, female);
    }

    public int getHunger() {
        return this.entityData.get(DATA_HUNGER);
    }

    public void setHunger(int hunger) {
        this.entityData.set(DATA_HUNGER, Mth.clamp(hunger, 0, 100));
    }

    public void restoreHunger(int amount) {
        setHunger(getHunger() + amount);
    }

    public int getDnaQuality() {
        return this.entityData.get(DATA_DNA_QUALITY);
    }

    public void setDnaQuality(int quality) {
        this.entityData.set(DATA_DNA_QUALITY, Mth.clamp(quality, 1, 100));
    }

    public int getImprintCount() {
        return this.entityData.get(DATA_IMPRINT_COUNT);
    }

    public int getGrowthProgressPercent() {
        GrowthStage stage = getGrowthStage();
        if (stage == GrowthStage.ADULT) {
            return 100;
        }
        int total = Math.max(1, species.hatchlingTicks() + species.juvenileTicks());
        int elapsed = stage == GrowthStage.HATCHLING
                ? getGrowthTicks()
                : species.hatchlingTicks() + getGrowthTicks();
        return Mth.clamp(Math.round((elapsed * 100.0f) / total), 0, 99);
    }

    public String getOwnerUuidString() {
        return this.entityData.get(DATA_OWNER_UUID);
    }

    public boolean isImprinted() {
        return !getOwnerUuidString().isEmpty();
    }

    public boolean isOwnedBy(Player player) {
        return player != null && isImprinted() && getOwnerUuidString().equals(player.getUUID().toString());
    }

    @Nullable
    public Player getOwnerPlayer() {
        String raw = getOwnerUuidString();
        if (raw.isEmpty()) {
            return null;
        }
        try {
            return this.level().getPlayerByUUID(UUID.fromString(raw));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public boolean isDinoSitting() {
        return this.entityData.get(DATA_SITTING);
    }

    public void setDinoSitting(boolean sitting) {
        this.entityData.set(DATA_SITTING, sitting);
    }

    // --- Color morphs (4 natural skins per species) ---

    private static final java.util.Map<String, String[]> MORPH_NAMES = java.util.Map.ofEntries(
            java.util.Map.entry("tyrannosaurus", new String[]{"Bronze", "Ashen", "Umber", "Rust Tiger"}),
            java.util.Map.entry("triceratops", new String[]{"Crimson Crest", "Olive", "Sandstone", "Slate"}),
            java.util.Map.entry("velociraptor", new String[]{"Steel Blue", "Desert Tan", "Russet", "Midnight"}),
            java.util.Map.entry("gallimimus", new String[]{"Ochre", "Dune", "Plains Striped", "Dusky"}),
            java.util.Map.entry("stegosaurus", new String[]{"Moss", "Ember Plate", "Slate", "Sandstone"}),
            java.util.Map.entry("brachiosaurus", new String[]{"Elephant Grey", "Teal", "Sandstone", "Dusk Brown"}),
            java.util.Map.entry("spinosaurus", new String[]{"Sunset", "River Olive", "Nile Grey", "Crimson Sail"}),
            java.util.Map.entry("ankylosaurus", new String[]{"Olive", "Basalt", "Sandstone", "Rust"}),
            java.util.Map.entry("parasaurolophus", new String[]{"Teal Stripe", "Russet", "Forest", "Ivory"}),
            java.util.Map.entry("dilophosaurus", new String[]{"Jungle", "Sunburst", "Ash", "Crimson"}),
            java.util.Map.entry("carnotaurus", new String[]{"Blood Red", "Charcoal", "Desert", "Swamp"}),
            java.util.Map.entry("dryosaurus", new String[]{"Fern", "Sand", "Spotted", "Dusk"}),
            java.util.Map.entry("pteranodon", new String[]{"Red Crest", "Gull Grey", "Sunset", "Midnight"}),
            java.util.Map.entry("quetzalcoatlus", new String[]{"Ivory", "Stork Black", "Azure", "Earth"}),
            java.util.Map.entry("plesiosaurus", new String[]{"Deep Blue", "Kelp", "Pearl", "Abyss"}),
            java.util.Map.entry("mosasaurus", new String[]{"Ocean", "Tiger Shark", "Reef", "Orca"})
    );

    public int getColorVariant() {
        return Mth.clamp(this.entityData.get(DATA_COLOR_VARIANT), 0, COLOR_VARIANT_COUNT - 1);
    }

    public void setColorVariant(int variant) {
        this.entityData.set(DATA_COLOR_VARIANT, Mth.clamp(variant, 0, COLOR_VARIANT_COUNT - 1));
    }

    public String getColorVariantName() {
        String[] names = MORPH_NAMES.get(speciesId);
        int v = getColorVariant();
        return names != null && v < names.length ? names[v] : "Morph " + (v + 1);
    }

    // --- Persistence (MC 26.1.2 ValueInput / ValueOutput) ---

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("GrowthStage", getGrowthStage().ordinal());
        output.putInt("GrowthTicks", getGrowthTicks());
        output.putBoolean("Female", isFemale());
        output.putInt("Hunger", getHunger());
        output.putInt("DnaQuality", getDnaQuality());
        output.putInt("ImprintCount", this.entityData.get(DATA_IMPRINT_COUNT));
        output.putString("OwnerUuid", getOwnerUuidString());
        output.putBoolean("DinoSitting", isDinoSitting());
        output.putInt("ColorVariant", getColorVariant());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        int stageOrd = input.getIntOr("GrowthStage", 0);
        GrowthStage[] stages = GrowthStage.values();
        setGrowthStage((stageOrd >= 0 && stageOrd < stages.length) ? stages[stageOrd] : GrowthStage.HATCHLING);
        setGrowthTicks(input.getIntOr("GrowthTicks", 0));
        setFemale(input.getBooleanOr("Female", false));
        setHunger(input.getIntOr("Hunger", 100));
        setDnaQuality(input.getIntOr("DnaQuality", 75));
        this.entityData.set(DATA_IMPRINT_COUNT, input.getIntOr("ImprintCount", 0));
        this.entityData.set(DATA_OWNER_UUID, input.getString("OwnerUuid").orElse(""));
        setDinoSitting(input.getBooleanOr("DinoSitting", false));
        setColorVariant(input.getIntOr("ColorVariant", getColorVariant()));
        refreshDimensions();
    }

    // --- GeckoLib 5.5.3 Animation ---

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>("main", 4, state -> {
            if (this.entityData.get(DATA_ATTACK_TICKS) > 0) {
                return state.setAndContinue(this.attackAnim);
            }
            Locomotion loco = this.species.locomotion();
            if (loco == Locomotion.FLYING) {
                if (state.isMoving() || !this.onGround()) {
                    return state.setAndContinue(this.walkAnim);
                }
                return state.setAndContinue(this.idleAnim);
            }
            if (loco == Locomotion.AQUATIC) {
                if (state.isMoving() || this.isInWater()) {
                    return state.setAndContinue(this.walkAnim);
                }
                return state.setAndContinue(this.idleAnim);
            }
            if (state.isMoving()) {
                return state.setAndContinue(this.walkAnim);
            }
            return state.setAndContinue(this.idleAnim);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return animCache;
    }

    // --- Aerial Soaring Goal (Pteranodon, Quetzalcoatlus) ---

    private static final class DinoSoarGoal extends Goal {
        private final DinoEntity dino;
        private final double speedModifier;
        private int cooldown;

        DinoSoarGoal(DinoEntity dino, double speedModifier) {
            this.dino = dino;
            this.speedModifier = speedModifier;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (dino.isDinoSitting() || dino.getTarget() != null) {
                return false;
            }
            if (!dino.getNavigation().isDone()) {
                return false;
            }
            if (cooldown > 0) {
                cooldown--;
                return false;
            }
            return dino.getRandom().nextInt(14) == 0;
        }

        @Override
        public boolean canContinueToUse() {
            return !dino.getNavigation().isDone() && !dino.isDinoSitting() && dino.getTarget() == null;
        }

        @Override
        public void start() {
            Vec3 target = pickAerialTarget();
            if (target != null) {
                dino.getNavigation().moveTo(target.x, target.y, target.z, speedModifier);
            }
            cooldown = 18 + dino.getRandom().nextInt(30);
        }

        @Nullable
        private Vec3 pickAerialTarget() {
            var rand = dino.getRandom();
            for (int attempt = 0; attempt < 10; attempt++) {
                double dx = (rand.nextDouble() - 0.5) * 32.0;
                double dz = (rand.nextDouble() - 0.5) * 32.0;
                int tx = Mth.floor(dino.getX() + dx);
                int tz = Mth.floor(dino.getZ() + dz);
                int surfaceY = dino.level().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, tx, tz);
                // Mostly soar 4-14 blocks above terrain, occasionally swoop down to perch
                int extraY = rand.nextInt(5) == 0 ? 1 : (4 + rand.nextInt(11));
                int ty = Math.max(dino.level().getMinY() + 2, surfaceY + extraY);
                BlockPos pos = new BlockPos(tx, ty, tz);
                if (dino.level().isEmptyBlock(pos)) {
                    return Vec3.atCenterOf(pos);
                }
            }
            return null;
        }
    }

    // --- Seek Water Goal (if an Aquatic Dino is stranded on shore) ---

    private static final class DinoSeekWaterGoal extends Goal {
        private final DinoEntity dino;
        private final double speedModifier;
        @Nullable
        private BlockPos waterTarget;

        DinoSeekWaterGoal(DinoEntity dino, double speedModifier) {
            this.dino = dino;
            this.speedModifier = speedModifier;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (dino.isInWater() || dino.isDinoSitting()) {
                return false;
            }
            BlockPos origin = dino.blockPosition();
            for (int r = 1; r <= 12; r += 2) {
                for (int tries = 0; tries < 10; tries++) {
                    int dx = dino.getRandom().nextInt(r * 2 + 1) - r;
                    int dz = dino.getRandom().nextInt(r * 2 + 1) - r;
                    for (int dy = -2; dy <= 2; dy++) {
                        BlockPos check = origin.offset(dx, dy, dz);
                        if (dino.level().getFluidState(check).is(net.minecraft.tags.FluidTags.WATER)) {
                            this.waterTarget = check;
                            return true;
                        }
                    }
                }
            }
            return false;
        }

        @Override
        public boolean canContinueToUse() {
            return !dino.isInWater() && waterTarget != null && !dino.getNavigation().isDone();
        }

        @Override
        public void start() {
            if (waterTarget != null) {
                dino.getNavigation().moveTo(waterTarget.getX() + 0.5, waterTarget.getY() + 0.5, waterTarget.getZ() + 0.5, speedModifier);
            }
        }
    }

    // --- Submerged 3D Fish-Like Swimming Goal (Plesiosaurus, Mosasaurus) ---

    private static final class DinoDeepSwimGoal extends Goal {
        private final DinoEntity dino;
        private final double speedModifier;
        private int cooldown;

        DinoDeepSwimGoal(DinoEntity dino, double speedModifier) {
            this.dino = dino;
            this.speedModifier = speedModifier;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!dino.isInWater() || dino.isDinoSitting() || dino.getTarget() != null) {
                return false;
            }
            if (!dino.getNavigation().isDone()) {
                return false;
            }
            if (cooldown > 0) {
                cooldown--;
                return false;
            }
            return dino.getRandom().nextInt(10) == 0;
        }

        @Override
        public boolean canContinueToUse() {
            return dino.isInWater() && !dino.getNavigation().isDone() && !dino.isDinoSitting() && dino.getTarget() == null;
        }

        @Override
        public void start() {
            Vec3 target = pickSubmergedWaterTarget();
            if (target != null) {
                dino.getNavigation().moveTo(target.x, target.y, target.z, speedModifier);
            }
            cooldown = 15 + dino.getRandom().nextInt(25);
        }

        @Nullable
        private Vec3 pickSubmergedWaterTarget() {
            var rand = dino.getRandom();
            BlockPos origin = dino.blockPosition();
            BlockPos fallback = null;
            for (int attempt = 0; attempt < 18; attempt++) {
                int dx = rand.nextInt(29) - 14;
                int dz = rand.nextInt(29) - 14;
                int dy = rand.nextInt(11) - 6; // Bias gently downward (-6..+4) so they dive deep!
                BlockPos pos = origin.offset(dx, dy, dz);
                if (dino.level().getFluidState(pos).is(net.minecraft.tags.FluidTags.WATER)) {
                    // Prefer fully submerged spots with water directly overhead so they stay underwater like fish
                    if (dino.level().getFluidState(pos.above()).is(net.minecraft.tags.FluidTags.WATER)) {
                        return Vec3.atCenterOf(pos);
                    }
                    fallback = pos;
                }
            }
            return fallback != null ? Vec3.atCenterOf(fallback) : null;
        }
    }

    // --- Imprinted Follow Goal ---

    private static final class FollowOwnerDinoGoal extends Goal {
        private final DinoEntity dino;
        private final double speedModifier;
        private final float startDistance;
        private final float stopDistance;
        @Nullable
        private Player owner;
        private int recalcTicks;

        FollowOwnerDinoGoal(DinoEntity dino, double speedModifier, float startDistance, float stopDistance) {
            this.dino = dino;
            this.speedModifier = speedModifier;
            this.startDistance = startDistance;
            this.stopDistance = stopDistance;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (!dino.isImprinted() || dino.isDinoSitting()) {
                return false;
            }
            Player player = dino.getOwnerPlayer();
            if (player == null || player.isSpectator()) {
                return false;
            }
            if (dino.distanceToSqr(player) < (double) (startDistance * startDistance)) {
                return false;
            }
            this.owner = player;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            if (owner == null || dino.isDinoSitting() || dino.getNavigation().isDone()) {
                return false;
            }
            return dino.distanceToSqr(owner) > (double) (stopDistance * stopDistance);
        }

        @Override
        public void start() {
            recalcTicks = 0;
        }

        @Override
        public void stop() {
            owner = null;
            dino.getNavigation().stop();
        }

        @Override
        public void tick() {
            if (owner == null) {
                return;
            }
            dino.getLookControl().setLookAt(owner, 10.0f, dino.getMaxHeadXRot());
            if (--recalcTicks <= 0) {
                recalcTicks = 10;
                dino.getNavigation().moveTo(owner, speedModifier);
            }
        }
    }
}
