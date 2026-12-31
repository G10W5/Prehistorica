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
import com.prehistorica.machine.FeedingTroughBlockEntity;
import com.prehistorica.park.FenceWireRegistry;
import com.prehistorica.species.Diet;
import com.prehistorica.species.GrowthStage;
import com.prehistorica.species.Locomotion;
import com.prehistorica.species.SpeciesDefinition;
import com.prehistorica.species.SpeciesRegistry;
import com.prehistorica.species.Temperament;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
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
import net.minecraft.world.entity.ai.control.MoveControl;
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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

public class DinoEntity extends Animal implements GeoEntity, net.minecraft.world.entity.PlayerRideableJumping {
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
    private static final EntityDataAccessor<Boolean> DATA_SLEEPING =
            SynchedEntityData.defineId(DinoEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_LANDED =
            SynchedEntityData.defineId(DinoEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_SEDATED_TICKS =
            SynchedEntityData.defineId(DinoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_SADDLED =
            SynchedEntityData.defineId(DinoEntity.class, EntityDataSerializers.BOOLEAN);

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

    public static boolean isPlantFood(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        if (PLANT_FOODS.contains(item)) {
            return true;
        }
        return item == com.prehistorica.registry.ModItems.PREHISTORIC_FERN.get()
                || item == com.prehistorica.registry.ModItems.HORSETAIL.get()
                || item == com.prehistorica.registry.ModItems.CLUBMOSS.get()
                || item == com.prehistorica.registry.ModItems.TALL_TREE_FERN.get()
                || item == com.prehistorica.registry.ModItems.WILLIAMSONIA.get()
                || item == com.prehistorica.registry.ModItems.ARCHAEFRUCTUS.get()
                || item == com.prehistorica.registry.ModItems.ZAMITES.get()
                || item == com.prehistorica.registry.ModItems.COOKSONIA_CARPET.get()
                || item == com.prehistorica.registry.ModItems.GINKGO_LEAVES.get()
                || item == com.prehistorica.registry.ModItems.ARAUCARIA_LEAVES.get()
                || item == com.prehistorica.registry.ModItems.CYCAD_LEAVES.get();
    }

    public static boolean isMeatFood(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        return MEAT_FOODS.contains(item)
                || item == com.prehistorica.registry.ModItems.RAW_PREHISTORIC_MEAT.get()
                || item == com.prehistorica.registry.ModItems.COOKED_PREHISTORIC_MEAT.get();
    }

    private final AnimatableInstanceCache animCache = GeckoLibUtil.createInstanceCache(this);
    private final String speciesId;
    private final SpeciesDefinition species;
    private final RawAnimation idleAnim;
    private final RawAnimation walkAnim;
    private final RawAnimation attackAnim;
    private final RawAnimation sleepAnim;
    @Nullable
    private final RawAnimation sitAnim;
    private int hungerTickCounter = 0;
    private int starvationTickCounter = 0;
    private int sleepCheckCounter = 0;
    private int floraGrazeCounter = 0;
    private int flightStateTicks = 320;
    private int flopCooldown = 0;
    private int tranqBuildup = 0;
    private boolean wildSpawned = false;
    private int fenceRepelTicks = 0;
    private double fenceRepelX = 0.0;
    private double fenceRepelZ = 0.0;
    private int syringeCooldownTicks = 0;
    private int mountChargeTicks = 0;
    private int mountBoostTicks = 0;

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
        this.sleepAnim = RawAnimation.begin().thenLoop("animation." + speciesId + ".sleep");
        this.sitAnim = this.species.locomotion() == Locomotion.FLYING
                ? RawAnimation.begin().thenLoop("animation." + speciesId + ".sit")
                : null;
        if (this.species.locomotion() == Locomotion.FLYING) {
            this.moveControl = new FlyingMoveControl(this, 20, true);
            this.navigation = new FlyingPathNavigation(this, level);
            this.setPathfindingMalus(PathType.WATER, -1.0f);
        } else if (this.species.locomotion() == Locomotion.AQUATIC) {
            // Custom anti-spin aquatic control: smooth gentle turning arc, holds heading near waypoints, zero 360 spinning!
            this.moveControl = new DinoAquaticMoveControl(this);
            WaterBoundPathNavigation waterNav = new WaterBoundPathNavigation(this, level);
            waterNav.setCanFloat(false);
            this.navigation = waterNav;
            this.setPathfindingMalus(PathType.WATER, 0.0f);
            this.setAirSupply(getAquaticMaxAir());
        }
        this.registerSpeciesGoals();
        if (!level.isClientSide()) {
            this.entityData.set(DATA_COLOR_VARIANT, this.random.nextInt(COLOR_VARIANT_COUNT));
        }
    }

    public void markWildSpawned() {
        this.wildSpawned = true;
    }

    public boolean isPrehistoricFish() {
        return com.prehistorica.species.SpeciesTraits.isPrehistoricFish(this.speciesId);
    }

    public boolean isSmallAquaticSpecies() {
        return com.prehistorica.species.SpeciesTraits.isSmallAquatic(this.speciesId);
    }

    public boolean isSaddled() {
        return this.entityData.get(DATA_SADDLED);
    }

    public void setSaddled(boolean saddled) {
        this.entityData.set(DATA_SADDLED, saddled);
    }

    public boolean canBeSampledBySyringe() {
        return this.syringeCooldownTicks <= 0;
    }

    public int getSyringeCooldownTicks() {
        return this.syringeCooldownTicks;
    }

    public void markSyringeSampled(int ticks) {
        this.syringeCooldownTicks = Math.max(0, ticks);
    }

    private int getAquaticMaxAir() {
        return isSmallAquaticSpecies() ? 300 : 600;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return this.wildSpawned && !this.isImprinted() && !this.hasCustomName() && !this.isLeashed()
                && distanceToClosestPlayer > 128.0 * 128.0;
    }

    @Override
    protected net.minecraft.world.phys.AABB getAttackBoundingBox(double reach) {
        net.minecraft.world.phys.AABB base = super.getAttackBoundingBox(reach);
        double extraHoriz = species != null ? Math.max(0.0, (species.scale() - 1.2) * 0.45) : 0.0;
        double extraDown = species != null && species.scale() >= 1.3 ? 1.35 : 0.5;
        return new net.minecraft.world.phys.AABB(
                base.minX - extraHoriz,
                base.minY - extraDown,
                base.minZ - extraHoriz,
                base.maxX + extraHoriz,
                base.maxY + 0.4,
                base.maxZ + extraHoriz
        );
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
        setDnaQuality(Math.clamp(dnaQuality, 1, 100));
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
        builder.define(DATA_SLEEPING, false);
        builder.define(DATA_LANDED, false);
        builder.define(DATA_SEDATED_TICKS, 0);
        builder.define(DATA_SADDLED, false);
    }

    @Override
    protected void registerGoals() {
        // Basic goals registered before species field is set; locomotion & look goals added in registerSpeciesGoals()
        this.goalSelector.addGoal(1, new DinoSleepGoal(this));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(4, new FollowOwnerDinoGoal(this, 1.15, 10.0f, 3.0f));
    }

    private void registerSpeciesGoals() {
        Locomotion loco = species.locomotion();
        if (loco == Locomotion.LAND || loco == Locomotion.SEMI_AQUATIC) {
            this.goalSelector.addGoal(0, new FloatGoal(this));
            this.goalSelector.addGoal(1, new DinoAvoidElectricFenceGoal(this, 1.15));
            this.goalSelector.addGoal(4, new DinoSeekTroughGoal(this, 1.0));
            if (species.diet().eatsPlants()) {
                this.goalSelector.addGoal(5, new DinoHerbivoreForageGoal(this, 1.0));
            }
            this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.85));
            this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0f));
            this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        } else if (loco == Locomotion.FLYING) {
            this.goalSelector.addGoal(0, new FloatGoal(this));
            this.goalSelector.addGoal(1, new DinoAvoidElectricFenceGoal(this, 1.15));
            this.goalSelector.addGoal(3, new DinoLandAndPerchGoal(this, 1.05));
            this.goalSelector.addGoal(4, new DinoSeekTroughGoal(this, 1.05));
            this.goalSelector.addGoal(5, new DinoSoarGoal(this, 1.1));
            this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0f));
            this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        } else if (loco == Locomotion.AQUATIC) {
            this.goalSelector.addGoal(5, new DinoSeekWaterGoal(this, 1.0));
            this.goalSelector.addGoal(6, new DinoDeepSwimGoal(this, 1.0));
            // Deliberately omit RandomLookAroundGoal / LookAtPlayerGoal for giant aquatic dinos so they never spin in place!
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
            if (species.diet().eatsMeat() && species.scale() <= 0.70f) {
                this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, DinoEntity.class, 10.0f, 1.15, 1.4,
                        other -> other instanceof DinoEntity d && d.getVisualScale() >= 1.5f));
            }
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
                // Universal hungry predation: any hungry carnivore/piscivore hunts other dino species & vanilla animals!
                this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Animal.class, 8, true, false,
                        (target, level) -> shouldHuntPrey(target) && (loco != Locomotion.AQUATIC || target.isInWater())));
                // Piscivores & aquatic hunters also actively hunt vanilla fish & squid when hungry!
                if (species.diet() == Diet.FISH || loco == Locomotion.AQUATIC || "spinosaurus".equals(speciesId)) {
                    this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, WaterAnimal.class, 8, true, false,
                            (target, level) -> shouldHuntPrey(target)));
                }
                // Aggressive & territorial carnivores actively engage hostile mobs and park/wild intruders!
                if (species.temperament() == Temperament.AGGRESSIVE || species.temperament() == Temperament.TERRITORIAL) {
                    this.targetSelector.addGoal(5, new NearestAttackableTargetGoal<>(this, Mob.class, 8, true, false,
                            (target, level) -> shouldAggroMob(target) && (loco != Locomotion.AQUATIC || target.isInWater())));
                }
            } else if (species.temperament() == Temperament.TERRITORIAL) {
                // Territorial herbivores defend themselves against hostile mobs and encroaching carnivores (players only via HurtByTargetGoal).
                this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Mob.class, 10, true, false,
                        (target, level) -> shouldTerritorialHerbivoreAggro(target)));
            }
        }
    }

    @Override
    public void baseTick() {
        int airBefore = this.getAirSupply();
        super.baseTick();
        if (this.species != null && this.species.locomotion() == Locomotion.AQUATIC) {
            if (this.level() instanceof ServerLevel serverLevel) {
                handleAquaticAirSupply(serverLevel, airBefore);
            }
        }
    }

    private void handleAquaticAirSupply(ServerLevel serverLevel, int airBefore) {
        if (this.isAlive() && !this.isInWater()) {
            int nextAir = airBefore - 1;
            this.setAirSupply(nextAir);
            if (nextAir <= -20) {
                this.setAirSupply(0);
                this.hurtServer(serverLevel, this.damageSources().drown(), 2.0f);
                serverLevel.sendParticles(ParticleTypes.SPLASH,
                        this.getX(), this.getY() + this.getBbHeight() * 0.45, this.getZ(),
                        5, 0.25, 0.15, 0.25, 0.04);
            }
        } else {
            this.setAirSupply(getAquaticMaxAir());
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
    protected void checkFallDamage(boolean onGround, BlockState state, BlockPos pos) {
        if (this.species != null && this.species.locomotion() == Locomotion.FLYING) {
            return;
        }
        super.checkFallDamage(onGround, state, pos);
    }

    @Override
    public boolean dismountsUnderwater() {
        return this.species == null || !this.species.locomotion().isAquaticLike();
    }

    @Override
    public boolean isFlyingVehicle() {
        return this.hasControllingPassenger() && this.species != null
                && "glide".equals(this.species.mountType()) && !this.onGround();
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        if (this.isSaddled() && this.getFirstPassenger() instanceof Player player) {
            return player;
        }
        return null;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(net.minecraft.world.entity.Entity passenger, EntityDimensions dims, float scale) {
        return new Vec3(0.0, dims.height() * 0.78, 0.0);
    }

    @Override
    public boolean canJump() {
        return this.isSaddled() && this.species != null && this.species.isRideable();
    }

    @Override
    public void onPlayerJump(int power) {
        if (!this.isSaddled() || this.species == null) {
            return;
        }
        float frac = Math.clamp(power / 100.0f, 0.1f, 1.0f);
        String mt = this.species.mountType();
        if ("glide".equals(mt)) {
            this.setDinoLanded(false);
            this.setNoGravity(false);
            this.setDeltaMovement(this.getDeltaMovement().x, 0.55 + frac * 0.45, this.getDeltaMovement().z);
            this.setOnGround(false);
        } else if ("charge".equals(mt)) {
            this.mountChargeTicks = 28 + Math.round(frac * 20);
            Vec3 look = this.getLookAngle().multiply(1.0, 0.0, 1.0).normalize();
            this.setDeltaMovement(look.scale(0.8 + frac * 0.45).add(0.0, 0.12, 0.0));
        } else if ("sprint".equals(mt)) {
            this.mountBoostTicks = 40 + Math.round(frac * 35);
            if (this.onGround()) {
                this.jumpFromGround();
            }
        } else if ("swim".equals(mt) && this.isInWater()) {
            Vec3 look = this.getLookAngle();
            this.setDeltaMovement(this.getDeltaMovement().add(look.scale(0.35 + frac * 0.3)));
        }
    }

    @Override
    public void handleStartJump(int power) {
    }

    @Override
    public void handleStopJump() {
    }

    @Override
    protected void tickRidden(Player player, Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        this.setRot(player.getYRot(), player.getXRot() * 0.5f);
        this.yRotO = this.yBodyRot = this.yHeadRot = this.getYRot();

        if (!this.level().isClientSide() && this.species != null) {
            if ("swim".equals(this.species.mountType()) && player.isInWater()) {
                player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.WATER_BREATHING, 40, 0, true, false, false));
            }
            if (this.mountChargeTicks > 0 && this.level() instanceof ServerLevel sl) {
                for (LivingEntity hit : sl.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(1.1),
                        e -> e != this && e != player && e.isAlive())) {
                    hit.hurtServer(sl, this.damageSources().mobAttack(this), (float) (this.species.damage() * 1.35));
                    Vec3 push = hit.position().subtract(this.position()).normalize().scale(1.15);
                    hit.push(push.x, 0.32, push.z);
                }
            }
        }
    }

    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travelVector) {
        float xxa = player.xxa * 0.5f;
        float zza = player.zza;
        if (zza <= 0.0f) {
            zza *= 0.25f;
        }
        return new Vec3(xxa, 0.0, zza);
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        float base = (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED);
        String mt = this.species != null ? this.species.mountType() : "none";
        if ("sprint".equals(mt)) {
            return base * (this.mountBoostTicks > 0 ? 1.75f : 1.35f);
        }
        if ("charge".equals(mt)) {
            return base * (this.mountChargeTicks > 0 ? 1.55f : 1.05f);
        }
        if ("swim".equals(mt)) {
            return base * (this.isInWater() ? 1.6f : 0.7f);
        }
        return base * 1.15f;
    }

    @Override
    protected void dropEquipment(ServerLevel level) {
        super.dropEquipment(level);
        if (this.isSaddled()) {
            this.spawnAtLocation(level, new ItemStack(com.prehistorica.registry.ModItems.PREHISTORIC_SADDLE.get()));
            this.setSaddled(false);
        }
    }

    @Override
    protected void travelInWater(Vec3 travelVector, double gravity, boolean isFalling, double oldY) {
        if (this.getControllingPassenger() instanceof Player player && this.species != null && this.species.locomotion().isAquaticLike()) {
            float thrust = Math.max(0.06f, this.getRiddenSpeed(player) * 0.55f);
            this.moveRelative(thrust, travelVector);
            double dy = travelVector.z > 0.05 ? -Math.sin(Math.toRadians(player.getXRot())) * 0.14 : 0.0;
            Vec3 vel = this.getDeltaMovement();
            this.setDeltaMovement(vel.x, vel.y * 0.75 + dy, vel.z);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.86));
            this.calculateEntityAnimation(false);
            return;
        }
        if (this.species != null && this.species.locomotion().isAquaticLike() && this.isEffectiveAi()) {
            // Smooth, steady 3D underwater propulsion driven by DinoAquaticMoveControl (no bobbing, no spinning!)
            float thrust = Math.max(0.03f, this.getSpeed());
            this.moveRelative(thrust, travelVector);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.88));
            this.calculateEntityAnimation(false);
            return;
        }
        super.travelInWater(travelVector, gravity, isFalling, oldY);
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.getControllingPassenger() instanceof Player player && this.species != null && "glide".equals(this.species.mountType()) && !this.onGround()) {
            float speed = Math.max(0.05f, this.getRiddenSpeed(player) * 0.35f);
            this.moveRelative(speed, travelVector);
            Vec3 vel = this.getDeltaMovement();
            double vy = Math.max(-0.14, vel.y - 0.035);
            if (travelVector.z > 0.05 && player.getXRot() < -12.0f) {
                vy = Math.min(0.18, vy + 0.045);
            }
            this.setDeltaMovement(vel.x * 0.94, vy, vel.z * 0.94);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.calculateEntityAnimation(false);
            return;
        }
        if (this.species != null && this.species.locomotion() == Locomotion.FLYING && this.isEffectiveAi() && !this.isInWater() && this.isNoGravity()) {
            this.moveRelative(this.getSpeed() * 0.22f, travelVector);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.91));
            this.calculateEntityAnimation(false);
            return;
        }
        super.travel(travelVector);
    }

    private boolean canTargetDinoBySize(DinoEntity other, float maxScaleRatio) {
        float myScale = Math.max(0.25f, this.getVisualScale());
        float otherScale = Math.max(0.25f, other.getVisualScale());
        // Tiny predators (e.g. Compsognathus) only hunt tiny critters / hatchlings, never medium or giant dinos!
        if (this.species.scale() <= 0.70f) {
            return otherScale <= 0.90f;
        }
        return otherScale <= myScale * maxScaleRatio;
    }

    private boolean shouldHuntPrey(LivingEntity target) {
        int hunger = getHunger();
        if (target == this || !target.isAlive() || getGrowthStage() == GrowthStage.HATCHLING || hunger >= 75) {
            return false;
        }
        if (target instanceof DinoEntity other) {
            // Never cannibalize your own species
            if (other.speciesId().equals(this.speciesId)) {
                return false;
            }
            // Imprinted packmates stay peaceful while moderately hungry, but starvation (< 45) overrides domestication!
            if (hunger >= 45 && this.isImprinted() && other.isImprinted()
                    && this.getOwnerUuidString().equals(other.getOwnerUuidString())) {
                return false;
            }
            return canTargetDinoBySize(other, hunger < 40 ? 1.35f : 1.25f);
        }
        if (this.species.scale() <= 0.70f && (target.getBbWidth() > 0.9f || target.getBbHeight() > 1.2f)) {
            return false;
        }
        return true;
    }

    public void onElectricFenceShock(double nx, double nz) {
        this.fenceRepelTicks = 60;
        this.fenceRepelX = nx;
        this.fenceRepelZ = nz;
        this.setTarget(null);
        this.getNavigation().stop();
    }

    @Override
    public void aiStep() {
        // Aquatic creatures stranded out of water flop and thrash helplessly like vanilla fish!
        if (this.species != null && this.species.locomotion() == Locomotion.AQUATIC) {
            if (!this.isInWater() && this.onGround()) {
                if (isPrehistoricFish()) {
                    if (this.verticalCollision) {
                        this.setDeltaMovement(this.getDeltaMovement().add(
                                (this.random.nextFloat() * 2.0f - 1.0f) * 0.08,
                                0.38,
                                (this.random.nextFloat() * 2.0f - 1.0f) * 0.08
                        ));
                        this.setYRot(this.getYRot() + (this.random.nextFloat() * 2.0f - 1.0f) * 28.0f);
                        this.setOnGround(false);
                        this.needsSync = true;
                        this.playSound("dunkleosteus".equals(this.speciesId) ? SoundEvents.SALMON_FLOP : SoundEvents.COD_FLOP,
                                0.9f, "dunkleosteus".equals(this.speciesId) ? 0.72f : 1.0f);
                    }
                } else {
                    if (flopCooldown > 0) {
                        flopCooldown--;
                    } else {
                        boolean trilobite = "trilobite".equals(this.speciesId);
                        double hopY = trilobite ? 0.24 : 0.22;
                        double jostle = trilobite ? 0.09 : 0.07;
                        this.setDeltaMovement(this.getDeltaMovement().add(
                                (this.random.nextFloat() * 2.0f - 1.0f) * jostle,
                                hopY,
                                (this.random.nextFloat() * 2.0f - 1.0f) * jostle
                        ));
                        this.setYRot(this.getYRot() + (this.random.nextFloat() * 2.0f - 1.0f) * (trilobite ? 22.0f : 14.0f));
                        this.setOnGround(false);
                        this.needsSync = true;
                        this.playSound(trilobite ? SoundEvents.COD_FLOP : SoundEvents.SALMON_FLOP,
                                trilobite ? 0.65f : 1.0f,
                                trilobite ? 1.35f : 0.52f);
                        flopCooldown = trilobite ? (10 + this.random.nextInt(9)) : (18 + this.random.nextInt(12));
                    }
                }
            } else {
                flopCooldown = 0;
            }
        }

        super.aiStep();

        if (!this.level().isClientSide()) {
            if (syringeCooldownTicks > 0) {
                syringeCooldownTicks--;
            }
            if (mountChargeTicks > 0) {
                mountChargeTicks--;
            }
            if (mountBoostTicks > 0) {
                mountBoostTicks--;
            }
            if (fenceRepelTicks > 0) {
                fenceRepelTicks--;
            }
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

            // Gradual hunger depletion (every 200 ticks = 10s) & slow starvation damage (1 HP every 600 ticks = 30s)
            if (this.level() instanceof ServerLevel serverLevel && com.prehistorica.registry.ModGameRules.isDinoHungerEnabled(serverLevel)) {
                hungerTickCounter++;
                if (hungerTickCounter >= 200) {
                    hungerTickCounter = 0;
                    int h = getHunger();
                    if (h > 0) {
                        setHunger(h - 1);
                    }
                }
                if (getHunger() <= 0) {
                    starvationTickCounter++;
                    if (starvationTickCounter >= 600) {
                        starvationTickCounter = 0;
                        this.hurtServer(serverLevel, serverLevel.damageSources().starve(), 1.0f);
                        serverLevel.sendParticles(ParticleTypes.SMOKE,
                                getX(), getY() + getBbHeight() * 0.65, getZ(),
                                4, 0.25, 0.2, 0.25, 0.01);
                    }
                } else {
                    starvationTickCounter = 0;
                }
            } else {
                starvationTickCounter = 0;
            }

            // Imprinted dinos defend their owner if owner is hurt
            if (isImprinted() && species.temperament() != Temperament.SKITTISH && getTarget() == null) {
                Player owner = getOwnerPlayer();
                if (owner != null && owner.getLastHurtByMob() != null && owner.getLastHurtByMob() != this && owner.distanceTo(this) < 20.0f) {
                    setTarget(owner.getLastHurtByMob());
                }
            }

            // Flying dinosaur soar <-> land/perch cycle (lands periodically to rest, and ALWAYS lands at night to sleep!)
            if (species.locomotion() == Locomotion.FLYING) {
                boolean sleepTime = isSleepTime();
                if (getTarget() != null || getLastHurtByMob() != null) {
                    if (isDinoLanded()) {
                        takeOffFlying();
                    }
                } else if (isDinoLanded()) {
                    this.setNoGravity(false);
                    if (!sleepTime && !isDinoSitting()) {
                        flightStateTicks--;
                        if (flightStateTicks <= 0) {
                            takeOffFlying();
                        }
                    }
                } else {
                    if (!sleepTime) {
                        flightStateTicks--;
                    }
                }
            }

            // Sedation countdown & tranquilizer buildup decay
            int sedated = getSedatedTicks();
            if (sedated > 0) {
                sedated--;
                this.entityData.set(DATA_SEDATED_TICKS, sedated);
                this.setTarget(null);
                this.setLastHurtByMob(null);
                if (!isDinoSleeping()) {
                    setDinoSleeping(true);
                }
                if (species.locomotion() == Locomotion.FLYING) {
                    setDinoLanded(true);
                    this.setNoGravity(false);
                }
                if (sedated == 0) {
                    setDinoSleeping(false);
                }
            } else if (tranqBuildup > 0 && this.tickCount % 100 == 0) {
                tranqBuildup = Math.max(0, tranqBuildup - 2);
            }

            // Natural circadian sleeping & tranquilizer sedation (diurnal at night, nocturnal ambush hunters midday!)
            if (isDinoSleeping()) {
                if (!isSedated() && (getTarget() != null || getLastHurtByMob() != null || getHunger() < 20 || isInLove())) {
                    setDinoSleeping(false);
                } else {
                    this.getNavigation().stop();
                    if (species.locomotion() == Locomotion.FLYING) {
                        this.setNoGravity(false);
                    }
                    if (this.tickCount % 22 == 0 && this.level() instanceof ServerLevel serverLevel) {
                        if (!isSedated() && this.tickCount % 66 == 0 && getHealth() < getMaxHealth()) {
                            heal(0.5f);
                        }
                        double yawRad = Math.toRadians(this.yBodyRot + 90.0);
                        double fwd = Math.min(1.6, this.getBbWidth() * 0.45);
                        double zx = getX() + Math.cos(yawRad) * fwd;
                        double zz = getZ() + Math.sin(yawRad) * fwd;
                        double zy = getY() + Math.max(0.55, getBbHeight() * 0.65);
                        serverLevel.sendParticles(com.prehistorica.registry.ModParticles.SLEEP_ZZZ.get(),
                                zx, zy, zz, 1, 0.14, 0.06, 0.14, 0.01);
                        if (isSedated()) {
                            serverLevel.sendParticles(ParticleTypes.GLOW,
                                    zx, zy - 0.1, zz, 2, 0.25, 0.12, 0.25, 0.02);
                        }
                    }
                }
            }
            sleepCheckCounter++;
            if (sleepCheckCounter >= 40) {
                sleepCheckCounter = 0;
                if (!isSedated()) {
                    boolean wantsSleep = shouldSleepNow();
                    if (wantsSleep && !isDinoSleeping() && this.random.nextInt(3) == 0) {
                        setDinoSleeping(true);
                        this.getNavigation().stop();
                    } else if (!wantsSleep && isDinoSleeping()) {
                        setDinoSleeping(false);
                    }
                }
            }

            // Prehistoric Flora bonus: herbivores near ferns/horsetails/clubmoss/prehistoric leaves graze peacefully!
            if (species.diet().eatsPlants() && !isDinoSleeping() && (getHunger() < 95 || getHealth() < getMaxHealth())) {
                floraGrazeCounter++;
                if (floraGrazeCounter >= 160) {
                    floraGrazeCounter = 0;
                    if (isNearPrehistoricFlora()) {
                        restoreHunger(4);
                        heal(1.0f);
                        if (this.level() instanceof ServerLevel serverLevel) {
                            serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                                    getX(), getY() + getBbHeight() * 0.5, getZ(), 2, 0.25, 0.2, 0.25, 0.01);
                        }
                    }
                }
            }
        }
    }

    public int getSedatedTicks() {
        return this.entityData.get(DATA_SEDATED_TICKS);
    }

    public boolean isSedated() {
        return getSedatedTicks() > 0;
    }

    public int getSedatedSecondsRemaining() {
        return (getSedatedTicks() + 19) / 20;
    }

    public void clearSedation() {
        this.tranqBuildup = 0;
        if (isSedated()) {
            this.entityData.set(DATA_SEDATED_TICKS, 0);
            setDinoSleeping(false);
        }
    }

    public void applyTranquilizer(@Nullable Player shooter) {
        if (this.level().isClientSide()) {
            return;
        }
        if (isSedated()) {
            this.entityData.set(DATA_SEDATED_TICKS, 1200);
            if (shooter != null) {
                shooter.sendOverlayMessage(Component.literal(species.displayName() + " sedation refreshed (60s)")
                        .withStyle(ChatFormatting.AQUA));
            }
            return;
        }
        int dartsNeeded;
        if (getGrowthStage() == GrowthStage.HATCHLING) {
            dartsNeeded = 1;
        } else if (getMaxHealth() <= 24.0f) {
            dartsNeeded = 2;
        } else if (getMaxHealth() <= 45.0f) {
            dartsNeeded = 3;
        } else {
            dartsNeeded = 4;
        }
        int step = (100 + dartsNeeded - 1) / dartsNeeded;
        tranqBuildup = Math.min(100, tranqBuildup + step);
        if (tranqBuildup >= 100) {
            tranqBuildup = 0;
            this.entityData.set(DATA_SEDATED_TICKS, 1200); // 60 seconds safely asleep!
            this.setTarget(null);
            this.setLastHurtByMob(null);
            this.getNavigation().stop();
            setDinoSleeping(true);
            if (species.locomotion() == Locomotion.FLYING) {
                setDinoLanded(true);
                this.setNoGravity(false);
            }
            if (shooter != null) {
                shooter.sendOverlayMessage(Component.literal(species.displayName() + " tranquilized! (60s)")
                        .withStyle(ChatFormatting.AQUA));
            }
        } else if (shooter != null) {
            shooter.sendOverlayMessage(Component.literal(species.displayName() + " sedation: " + tranqBuildup + "%")
                    .withStyle(ChatFormatting.AQUA));
        }
    }

    public boolean isNocturnal() {
        return "velociraptor".equals(speciesId)
                || "dilophosaurus".equals(speciesId)
                || "carnotaurus".equals(speciesId);
    }

    public boolean isSleepTime() {
        long timeOfDay = this.level().getOverworldClockTime() % 24000L;
        if (isNocturnal()) {
            return timeOfDay >= 3000L && timeOfDay <= 10500L;
        }
        return timeOfDay >= 13000L && timeOfDay <= 23000L;
    }

    public boolean shouldSeekLanding() {
        return species.locomotion() == Locomotion.FLYING
                && !isDinoLanded()
                && getTarget() == null
                && (isSleepTime() || isDinoSitting() || flightStateTicks <= 0);
    }

    public void landOnGround() {
        setDinoLanded(true);
        this.setNoGravity(false);
        this.getNavigation().stop();
        this.flightStateTicks = 320 + this.random.nextInt(260); // Perch 16-29s (or all night!)
    }

    public void takeOffFlying() {
        setDinoLanded(false);
        setDinoSleeping(false);
        this.setNoGravity(true);
        this.flightStateTicks = 440 + this.random.nextInt(320); // Soar 22-38s
        this.setDeltaMovement(this.getDeltaMovement().x, 0.34, this.getDeltaMovement().z);
    }

    private boolean shouldSleepNow() {
        if (getTarget() != null || getLastHurtByMob() != null || getHunger() < 25 || isInLove()) {
            return false;
        }
        Locomotion loco = species.locomotion();
        if (loco == Locomotion.LAND && (!this.onGround() || this.isInWater())) {
            return false;
        }
        if (loco == Locomotion.FLYING && (!this.onGround() || this.isInWater())) {
            return false;
        }
        if (loco == Locomotion.AQUATIC && !this.isInWater()) {
            return false;
        }
        return isSleepTime();
    }

    private boolean isNearPrehistoricFlora() {
        BlockPos origin = this.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-3, -1, -3), origin.offset(3, 2, 3))) {
            var block = this.level().getBlockState(pos).getBlock();
            if (block == com.prehistorica.registry.ModBlocks.PREHISTORIC_FERN.get()
                    || block == com.prehistorica.registry.ModBlocks.HORSETAIL.get()
                    || block == com.prehistorica.registry.ModBlocks.CLUBMOSS.get()
                    || block == com.prehistorica.registry.ModBlocks.TALL_TREE_FERN.get()
                    || block == com.prehistorica.registry.ModBlocks.WILLIAMSONIA.get()
                    || block == com.prehistorica.registry.ModBlocks.ARCHAEFRUCTUS.get()
                    || block == com.prehistorica.registry.ModBlocks.ZAMITES.get()
                    || block == com.prehistorica.registry.ModBlocks.COOKSONIA_CARPET.get()
                    || block == com.prehistorica.registry.ModBlocks.GINKGO_LEAVES.get()
                    || block == com.prehistorica.registry.ModBlocks.ARAUCARIA_LEAVES.get()
                    || block == com.prehistorica.registry.ModBlocks.CYCAD_LEAVES.get()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean isTranq = source.getDirectEntity() instanceof TranqArrowEntity;
        if (!isTranq) {
            if (isDinoSleeping() && !isSedated()) {
                setDinoSleeping(false);
            }
            if (species.locomotion() == Locomotion.FLYING && isDinoLanded() && !isSedated()) {
                takeOffFlying();
            }
        }
        return super.hurtServer(level, source, amount);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, net.minecraft.world.entity.Entity target) {
        this.entityData.set(DATA_ATTACK_TICKS, 12);
        var attackSound = com.prehistorica.registry.ModSounds.attack(this.speciesId);
        if (attackSound != null) {
            this.playSound(attackSound, 1.0f, this.isBaby() ? 1.45f : 1.0f);
        }
        boolean hit = super.doHurtTarget(level, target);
        if (hit && species != null && species.diet().eatsMeat()) {
            // Small bite nibble on hit; full feast reward is awarded in killedEntity when prey drops.
            restoreHunger(10);
        }
        return hit;
    }

    @Override
    public boolean killedEntity(ServerLevel level, LivingEntity victim, net.minecraft.world.damagesource.DamageSource source) {
        boolean result = super.killedEntity(level, victim, source);
        if (species != null && species.diet().eatsMeat()) {
            // Successful hunt/kill on any creature or mob: feast, heal, and celebrate!
            setDinoSleeping(false);
            restoreHunger(45);
            heal(6.0f);
            playSound(SoundEvents.GENERIC_EAT.value(), 1.0f, 0.9f);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    getX(), getY() + getBbHeight() * 0.65, getZ(), 6, 0.4, 0.3, 0.4, 0.02);
        }
        return result;
    }

    private boolean shouldAggroMob(LivingEntity target) {
        if (target == null || target == this || !target.isAlive() || isSedated() || isDinoSleeping() || isDinoSitting()) {
            return false;
        }
        if (this.getGrowthStage() == GrowthStage.HATCHLING || species == null) {
            return false;
        }
        if (target instanceof Creeper) {
            return false;
        }
        if (target instanceof DinoEntity other) {
            if (this.speciesId.equals(other.speciesId())) {
                return false;
            }
            if (this.isImprinted() && other.isImprinted()
                    && this.getOwnerUuidString().equals(other.getOwnerUuidString())) {
                return false;
            }
            if (species.locomotion() == Locomotion.AQUATIC && !other.isInWater()) {
                return false;
            }
            if (!canTargetDinoBySize(other, 1.25f)) {
                return false;
            }
        }
        if (target instanceof Enemy) {
            return true;
        }
        if (this.isImprinted()) {
            return false;
        }
        if (!(target instanceof DinoEntity) && this.species.scale() <= 0.70f
                && (target.getBbWidth() > 0.9f || target.getBbHeight() > 1.2f)) {
            return false;
        }
        if (species.temperament() == Temperament.TERRITORIAL) {
            return this.distanceToSqr(target) <= 14.0 * 14.0;
        }
        return species.temperament() == Temperament.AGGRESSIVE;
    }

    private boolean shouldTerritorialHerbivoreAggro(LivingEntity target) {
        if (target == null || target == this || !target.isAlive() || isSedated() || isDinoSleeping() || isDinoSitting()) {
            return false;
        }
        if (this.getGrowthStage() == GrowthStage.HATCHLING || species == null) {
            return false;
        }
        if (target instanceof Creeper || target instanceof Player) {
            return false;
        }
        if (target instanceof DinoEntity other) {
            if (this.speciesId.equals(other.speciesId())) {
                return false;
            }
            if (this.isImprinted() && other.isImprinted()
                    && this.getOwnerUuidString().equals(other.getOwnerUuidString())) {
                return false;
            }
            if (other.species == null || !other.species.diet().eatsMeat()) {
                return false;
            }
            return !isImprinted() && this.distanceToSqr(other) <= 8.0 * 8.0;
        }
        if (target instanceof Enemy) {
            return this.distanceToSqr(target) <= 12.0 * 12.0;
        }
        return false;
    }

    @Override
    public int getAmbientSoundInterval() {
        // Rarer, more atmospheric dinosaur calls (~20-35s between calls instead of vanilla's 4s!)
        return 340;
    }

    @Nullable
    @Override
    protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        if (isDinoSleeping()) {
            return null;
        }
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
        if (diet.eatsPlants() && isPlantFood(stack)) {
            return true;
        }
        return diet.eatsMeat() && isMeatFood(stack);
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

        if (stack.getItem() instanceof com.prehistorica.item.PrehistoricSaddleItem) {
            if (!this.level().isClientSide()) {
                if (this.species == null || !this.species.isRideable()) {
                    player.sendOverlayMessage(Component.translatable("message.prehistorica.mount.not_rideable")
                            .withStyle(ChatFormatting.YELLOW));
                    return InteractionResult.FAIL;
                }
                if (getGrowthStage() != GrowthStage.ADULT) {
                    player.sendOverlayMessage(Component.translatable("message.prehistorica.mount.not_adult")
                            .withStyle(ChatFormatting.YELLOW));
                    return InteractionResult.FAIL;
                }
                if (!isImprinted()) {
                    player.sendOverlayMessage(Component.translatable("message.prehistorica.mount.not_imprinted")
                            .withStyle(ChatFormatting.YELLOW));
                    return InteractionResult.FAIL;
                }
                if (!isSaddled()) {
                    setSaddled(true);
                    if (!player.getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                    playSound(SoundEvents.HORSE_SADDLE.value(), 1.0f, 1.0f);
                    player.sendOverlayMessage(Component.translatable("message.prehistorica.mount.saddled", species.displayName())
                            .withStyle(ChatFormatting.GREEN));
                    return InteractionResult.SUCCESS;
                }
            }
            return InteractionResult.SUCCESS;
        }

        if (isFood(stack)) {
            if (!this.level().isClientSide()) {
                this.wildSpawned = false;
                setDinoSleeping(false);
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
                            if (player instanceof net.minecraft.server.level.ServerPlayer sp) {
                                com.prehistorica.advancement.PrehistoricaAdvancements.grantSpecies(sp, this.speciesId);
                            }
                            player.sendOverlayMessage(Component.translatable("message.prehistorica.dino.imprinted", species.displayName()).withStyle(ChatFormatting.GREEN));
                        } else {
                            player.sendOverlayMessage(Component.translatable("message.prehistorica.dino.imprint_progress", count).withStyle(ChatFormatting.AQUA));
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
                player.sendOverlayMessage(Component.translatable(
                        nextSit ? "message.prehistorica.dino.staying" : "message.prehistorica.dino.following",
                        species.displayName()).withStyle(ChatFormatting.YELLOW));
            }
            return InteractionResult.SUCCESS;
        }

        if (stack.isEmpty() && hand == InteractionHand.MAIN_HAND && !player.isShiftKeyDown()
                && isSaddled() && getGrowthStage() == GrowthStage.ADULT
                && !isDinoSleeping() && getSedatedTicks() == 0 && !this.isVehicle()) {
            if (!this.level().isClientSide()) {
                player.startRiding(this);
                if (player instanceof net.minecraft.server.level.ServerPlayer sp) {
                    com.prehistorica.advancement.PrehistoricaAdvancements.grant(sp, "dino_rider", "rode_dino");
                }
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
    public boolean canAgeUp() {
        return false;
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
            float t = Math.clamp((float) getGrowthTicks() / Math.max(1, species.hatchlingTicks()), 0.0f, 1.0f);
            return Mth.lerp(t, GrowthStage.HATCHLING.scaleMultiplier(), GrowthStage.JUVENILE.scaleMultiplier());
        }
        float t = Math.clamp((float) getGrowthTicks() / Math.max(1, species.juvenileTicks()), 0.0f, 1.0f);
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
        if (!this.level().isClientSide()) {
            if (stage == GrowthStage.HATCHLING) {
                if (this.getAge() >= 0) {
                    this.setAge(-24000);
                }
            } else if (this.getAge() < 0) {
                this.setAge(0);
            }
        }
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
        this.entityData.set(DATA_HUNGER, Math.clamp(hunger, 0, 100));
    }

    public void restoreHunger(int amount) {
        setHunger(getHunger() + amount);
    }

    public int getDnaQuality() {
        return this.entityData.get(DATA_DNA_QUALITY);
    }

    public void setDnaQuality(int quality) {
        this.entityData.set(DATA_DNA_QUALITY, Math.clamp(quality, 1, 100));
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
        return Math.clamp(Math.round((elapsed * 100.0f) / total), 0, 99);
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
        if (sitting && this.species != null && this.species.locomotion() == Locomotion.FLYING && this.onGround() && !this.isInWater()) {
            setDinoLanded(true);
            this.setNoGravity(false);
            this.getNavigation().stop();
        }
    }

    public boolean isDinoSleeping() {
        return this.entityData.get(DATA_SLEEPING);
    }

    public void setDinoSleeping(boolean sleeping) {
        this.entityData.set(DATA_SLEEPING, sleeping);
    }

    public boolean isDinoLanded() {
        return this.entityData.get(DATA_LANDED);
    }

    public void setDinoLanded(boolean landed) {
        this.entityData.set(DATA_LANDED, landed);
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
            java.util.Map.entry("mosasaurus", new String[]{"Ocean", "Tiger Shark", "Reef", "Orca"}),
            java.util.Map.entry("coelacanth", new String[]{"Cobalt Speckled", "Abyssal Indigo", "Emerald Reef", "Golden Fossil"}),
            java.util.Map.entry("trilobite", new String[]{"Cambrian Slate", "Amber Chitin", "Jade Reef", "Obsidian Gold"}),
            java.util.Map.entry("dunkleosteus", new String[]{"Devonian Iron", "Abyssal Crimson", "Bronze Armor", "Storm Shark"}),
            java.util.Map.entry("dodo", new String[]{"Mauritius Ash", "Island Chestnut", "Ivory Plumage", "Slate Blue"}),
            java.util.Map.entry("dimetrodon", new String[]{"Permian Rust", "Swamp Jade", "Redrock Canyon", "Ash & Ember"}),
            java.util.Map.entry("pachycephalosaurus", new String[]{"Ivory Crown", "Badlands Ochre", "Forest Olive", "Charcoal Bone"}),
            java.util.Map.entry("therizinosaurus", new String[]{"Autumn Plumage", "Shadow Crimson", "Forest Moss", "Golden Savannah"}),
            java.util.Map.entry("allosaurus", new String[]{"Morrison Crimson", "Slate Hunter", "Savannah Ochre", "Midnight Ridge"}),
            java.util.Map.entry("compsognathus", new String[]{"Jungle Green", "Amber Sand", "Moss Speckled", "Coral Reef"})
    );

    public int getColorVariant() {
        return Math.clamp((int) this.entityData.get(DATA_COLOR_VARIANT), 0, COLOR_VARIANT_COUNT - 1);
    }

    public void setColorVariant(int variant) {
        this.entityData.set(DATA_COLOR_VARIANT, Math.clamp(variant, 0, COLOR_VARIANT_COUNT - 1));
    }

    public String getColorVariantName() {
        return com.prehistorica.species.SpeciesTraits.morphName(speciesId, getColorVariant());
    }

    // --- Persistence (MC 26.4 ValueInput / ValueOutput) ---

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
        output.putBoolean("DinoSleeping", isDinoSleeping());
        output.putBoolean("DinoLanded", isDinoLanded());
        output.putInt("ColorVariant", getColorVariant());
        output.putBoolean("WildSpawned", this.wildSpawned);
        output.putInt("StarvationTicks", this.starvationTickCounter);
        output.putInt("SedatedTicks", getSedatedTicks());
        output.putInt("TranqBuildup", this.tranqBuildup);
        output.putBoolean("Saddled", isSaddled());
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
        setDinoSleeping(input.getBooleanOr("DinoSleeping", false));
        setDinoLanded(input.getBooleanOr("DinoLanded", false));
        if (isDinoLanded()) {
            this.setNoGravity(false);
        }
        setColorVariant(input.getIntOr("ColorVariant", getColorVariant()));
        this.wildSpawned = input.getBooleanOr("WildSpawned", false);
        this.starvationTickCounter = Math.max(0, input.getIntOr("StarvationTicks", 0));
        this.entityData.set(DATA_SEDATED_TICKS, Math.max(0, input.getIntOr("SedatedTicks", 0)));
        this.tranqBuildup = Math.clamp(input.getIntOr("TranqBuildup", 0), 0, 99);
        setSaddled(input.getBooleanOr("Saddled", false));
        refreshDimensions();
    }

    // --- GeckoLib 5.5.3 Animation ---

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>("main", 6, state -> {
            if (this.entityData.get(DATA_ATTACK_TICKS) > 0) {
                return state.setAndContinue(this.attackAnim);
            }
            if (this.isDinoSleeping()) {
                return state.setAndContinue(this.sleepAnim);
            }
            Locomotion loco = this.species.locomotion();
            if (loco == Locomotion.FLYING) {
                if (this.isDinoSitting() && this.onGround() && this.sitAnim != null) {
                    return state.setAndContinue(this.sitAnim);
                }
                if (this.isDinoLanded() && this.onGround()) {
                    return state.setAndContinue(this.idleAnim);
                }
                if (state.isMoving() || !this.onGround()) {
                    return state.setAndContinue(this.walkAnim);
                }
                return state.setAndContinue(this.idleAnim);
            }
            if (loco == Locomotion.AQUATIC) {
                // Swim gracefully in water AND thrash tail when flopping stranded on land!
                return state.setAndContinue(this.walkAnim);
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

    // --- Circadian Sleep Goal (halts wandering & look-around while peacefully asleep) ---

    private static final class DinoSleepGoal extends Goal {
        private final DinoEntity dino;

        DinoSleepGoal(DinoEntity dino) {
            this.dino = dino;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return dino.isDinoSleeping();
        }

        @Override
        public boolean canContinueToUse() {
            return dino.isDinoSleeping();
        }

        @Override
        public void start() {
            dino.getNavigation().stop();
            dino.setZza(0.0f);
            dino.setXxa(0.0f);
            dino.setYya(0.0f);
        }

        @Override
        public void tick() {
            dino.getNavigation().stop();
            dino.setZza(0.0f);
            dino.setXxa(0.0f);
            dino.setYya(0.0f);
        }
    }

    // --- Flying Dinosaur Land & Ground Perch Goal (descends to ground to rest & sleep!) ---

    private static final class DinoLandAndPerchGoal extends Goal {
        private final DinoEntity dino;
        private final double speedModifier;
        @Nullable
        private BlockPos perchPos;
        private int descendTicks;

        DinoLandAndPerchGoal(DinoEntity dino, double speedModifier) {
            this.dino = dino;
            this.speedModifier = speedModifier;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (dino.isDinoSleeping() || dino.getTarget() != null) {
                return false;
            }
            if (dino.isDinoLanded()) {
                return true; // Hold ground perch calmly until takeoff timer expires!
            }
            if (!dino.shouldSeekLanding()) {
                return false;
            }
            this.perchPos = findLandingSpot();
            return this.perchPos != null;
        }

        @Override
        public boolean canContinueToUse() {
            if (dino.isDinoSleeping() || dino.getTarget() != null) {
                return false;
            }
            if (dino.isDinoLanded()) {
                return dino.isSleepTime() || dino.isDinoSitting() || dino.flightStateTicks > 0;
            }
            return perchPos != null && descendTicks < 180;
        }

        @Override
        public void start() {
            descendTicks = 0;
            if (!dino.isDinoLanded() && perchPos != null) {
                dino.getNavigation().moveTo(perchPos.getX() + 0.5, perchPos.getY() + 0.2, perchPos.getZ() + 0.5, speedModifier);
            }
        }

        @Override
        public void tick() {
            if (dino.isDinoLanded()) {
                dino.getNavigation().stop();
                dino.setNoGravity(false);
                return;
            }
            descendTicks++;
            if (dino.onGround() && !dino.isInWater()) {
                dino.landOnGround();
                return;
            }
            if (perchPos != null) {
                double dx = (perchPos.getX() + 0.5) - dino.getX();
                double dz = (perchPos.getZ() + 0.5) - dino.getZ();
                double dy = perchPos.getY() - dino.getY();
                double horizDistSq = dx * dx + dz * dz;
                if (horizDistSq < 9.0) {
                    // Directly over landing spot: gently drop with gravity onto the ground!
                    dino.getNavigation().stop();
                    dino.setNoGravity(false);
                    Vec3 vel = dino.getDeltaMovement();
                    dino.setDeltaMovement(vel.x * 0.75 + dx * 0.04, Math.max(-0.18, Math.min(-0.08, dy * 0.12)), vel.z * 0.75 + dz * 0.04);
                } else if (descendTicks % 15 == 0) {
                    dino.getNavigation().moveTo(perchPos.getX() + 0.5, perchPos.getY() + 0.2, perchPos.getZ() + 0.5, speedModifier);
                }
            }
        }

        @Override
        public void stop() {
            perchPos = null;
        }

        @Nullable
        private BlockPos findLandingSpot() {
            var rand = dino.getRandom();
            BlockPos origin = dino.blockPosition();
            for (int attempt = 0; attempt < 16; attempt++) {
                int dx = attempt == 0 ? 0 : rand.nextInt(19) - 9;
                int dz = attempt == 0 ? 0 : rand.nextInt(19) - 9;
                int tx = origin.getX() + dx;
                int tz = origin.getZ() + dz;
                int surfaceY = dino.level().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, tx, tz);
                BlockPos ground = new BlockPos(tx, surfaceY - 1, tz);
                BlockPos above = new BlockPos(tx, surfaceY, tz);
                if (dino.level().getBlockState(ground).isSolid()
                        && dino.level().getFluidState(ground).isEmpty()
                        && dino.level().getFluidState(above).isEmpty()
                        && dino.level().isEmptyBlock(above)) {
                    return above;
                }
            }
            return null;
        }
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
            if (dino.isDinoSitting() || dino.isDinoLanded() || dino.shouldSeekLanding() || dino.getTarget() != null) {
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
            return !dino.getNavigation().isDone() && !dino.isDinoSitting() && !dino.isDinoLanded() && !dino.shouldSeekLanding() && dino.getTarget() == null;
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

    // --- Anti-Spin Smooth Aquatic Move Control (Mosasaurus, Plesiosaurus) ---

    private static final class DinoAquaticMoveControl extends MoveControl {
        private final DinoEntity dino;

        DinoAquaticMoveControl(DinoEntity dino) {
            super(dino);
            this.dino = dino;
        }

        @Override
        public void tick() {
            if (this.operation != Operation.MOVE_TO || dino.isDinoSitting() || dino.isDinoSleeping()) {
                this.dino.setSpeed(0.0f);
                this.dino.setZza(0.0f);
                this.dino.setYya(0.0f);
                this.dino.setXxa(0.0f);
                return;
            }

            double dx = this.wantedX - this.dino.getX();
            double dy = this.wantedY - this.dino.getY(0.5);
            double dz = this.wantedZ - this.dino.getZ();
            double horizDistSqr = dx * dx + dz * dz;
            double horizDist = Math.sqrt(horizDistSqr);

            // Stop cleanly once arrived instead of circling or spinning around the point!
            if (horizDistSqr < 1.0 && Math.abs(dy) < 1.0) {
                this.operation = Operation.WAIT;
                this.dino.setSpeed(0.0f);
                this.dino.setZza(0.0f);
                this.dino.setYya(0.0f);
                return;
            }

            float yawDiff = 0.0f;
            // Only turn yaw when clearly horizontally separated so vertical alignment NEVER causes 180/360 flipping!
            if (horizDist > 0.85) {
                float targetYaw = (float) (Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0f;
                float currentYaw = this.dino.getYRot();
                yawDiff = Math.abs(Mth.wrapDegrees(targetYaw - currentYaw));
                // Smooth, stately turning speed (4.5 deg/tick) — realistic for giant marine reptiles!
                float newYaw = this.rotlerp(currentYaw, targetYaw, 4.5f);
                this.dino.setYRot(newYaw);
                this.dino.yBodyRot = newYaw;
                this.dino.yHeadRot = newYaw;
            } else {
                this.dino.yBodyRot = this.dino.getYRot();
                this.dino.yHeadRot = this.dino.getYRot();
            }

            if (this.dino.isInWater()) {
                float baseSpeed = (float) (this.speedModifier * this.dino.getAttributeValue(Attributes.MOVEMENT_SPEED));
                // Slow forward glide slightly during sharper turns so it pivots smoothly without orbiting!
                float turnFactor = Math.clamp(1.0f - (yawDiff - 18.0f) / 110.0f, 0.25f, 1.0f);
                float swimSpeed = Math.clamp(baseSpeed * 0.22f * turnFactor, 0.025f, 0.14f);
                this.dino.setSpeed(swimSpeed);
                this.dino.setZza(horizDist > 0.65 ? 1.0f : 0.2f);
                this.dino.setYya(Math.clamp((float) (dy * 0.35), -0.45f, 0.45f));
                this.dino.setXxa(0.0f);
                // Keep pitch subtle and graceful (never ±85° vertical nose-dives!)
                float targetPitch = horizDist > 0.5
                        ? Math.clamp((float) (-(Mth.atan2(dy, horizDist) * (180.0 / Math.PI))), -18.0f, 18.0f)
                        : 0.0f;
                this.dino.setXRot(this.rotlerp(this.dino.getXRot(), targetPitch, 2.5f));
            } else {
                // Stranded on land: slow flop back toward water
                float landSpeed = (float) (this.speedModifier * this.dino.getAttributeValue(Attributes.MOVEMENT_SPEED) * 0.25);
                this.dino.setSpeed(landSpeed);
                this.dino.setZza(1.0f);
                this.dino.setYya(0.0f);
            }
        }
    }

    // --- Open-Water Submerged Cruising Goal (Plesiosaurus, Mosasaurus — zero 360 spinning!) ---

    private static final class DinoDeepSwimGoal extends Goal {
        private final DinoEntity dino;
        private final double speedModifier;
        @Nullable
        private Vec3 target;
        private int ticksOnLeg;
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
            if (cooldown > 0) {
                cooldown--;
                return false;
            }
            this.target = pickOpenWaterTarget();
            return this.target != null;
        }

        @Override
        public boolean canContinueToUse() {
            if (!dino.isInWater() || dino.isDinoSitting() || dino.getTarget() != null || target == null) {
                return false;
            }
            if (ticksOnLeg >= 110 || dino.horizontalCollision) {
                return false;
            }
            double arriveDist = Math.max(2.6, dino.getBbWidth() * 0.85);
            return dino.position().distanceToSqr(target) > arriveDist * arriveDist;
        }

        @Override
        public void start() {
            ticksOnLeg = 0;
            dino.getNavigation().stop();
            if (target != null) {
                dino.getMoveControl().setWantedPosition(target.x, target.y, target.z, speedModifier);
            }
        }

        @Override
        public void tick() {
            ticksOnLeg++;
            if (target != null) {
                dino.getMoveControl().setWantedPosition(target.x, target.y, target.z, speedModifier);
            }
        }

        @Override
        public void stop() {
            target = null;
            cooldown = 8 + dino.getRandom().nextInt(16);
        }

        @Nullable
        private Vec3 pickOpenWaterTarget() {
            var rand = dino.getRandom();
            double headingRad = Math.toRadians(dino.getYRot() + 90.0);
            Vec3 best = null;
            int bestScore = -1;

            for (int attempt = 0; attempt < 24; attempt++) {
                // First 14 attempts glide forward within +-70 deg (majestic natural ocean cruising!);
                // Remaining attempts explore full 360 deg if facing a cliff/coastline!
                double angle = attempt < 14
                        ? headingRad + (rand.nextDouble() - 0.5) * Math.toRadians(140.0)
                        : rand.nextDouble() * Math.PI * 2.0;
                double dist = 8.0 + rand.nextDouble() * 12.0;
                double tx = dino.getX() + Math.cos(angle) * dist;
                double tz = dino.getZ() + Math.sin(angle) * dist;
                double ty = dino.getY(0.5) + (rand.nextDouble() * 5.0 - 2.8);

                BlockPos pos = BlockPos.containing(tx, ty, tz);
                if (!isWater(pos)) {
                    continue;
                }
                // Check midpoint is also open water so we don't steer straight into an underwater cliff
                BlockPos mid = BlockPos.containing((dino.getX() + tx) * 0.5, (dino.getY(0.5) + ty) * 0.5, (dino.getZ() + tz) * 0.5);
                if (!isWater(mid)) {
                    continue;
                }

                int score = 1;
                boolean bottomDweller = "trilobite".equals(dino.speciesId());
                if (isWater(pos.above())) score += 3;     // Stay nicely submerged beneath surface!
                if (bottomDweller) {
                    // Trilobites love hugging the sandy/rocky seabed!
                    if (!isWater(pos.below()) && dino.level().getBlockState(pos.below()).isSolid()) score += 4;
                } else {
                    if (isWater(pos.below())) score += 2; // Keep clear of the seabed so hitbox doesn't drag!
                }
                if (isWater(pos.north()) && isWater(pos.south()) && isWater(pos.east()) && isWater(pos.west())) {
                    score += 3;                           // Wide open water room for giant marine creatures!
                }
                if (score > bestScore) {
                    bestScore = score;
                    best = new Vec3(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
                    if (score >= 9) {
                        return best;
                    }
                }
            }
            return best;
        }

        private boolean isWater(BlockPos pos) {
            return dino.level().getFluidState(pos).is(net.minecraft.tags.FluidTags.WATER)
                    && dino.level().getBlockState(pos).getCollisionShape(dino.level(), pos).isEmpty();
        }
    }

    // --- Seek Nearby Stocked Feeding Trough Goal ---

    private static final class DinoSeekTroughGoal extends Goal {
        private final DinoEntity dino;
        private final double speedModifier;
        @Nullable
        private BlockPos troughPos;
        private int scanCooldown;

        DinoSeekTroughGoal(DinoEntity dino, double speedModifier) {
            this.dino = dino;
            this.speedModifier = speedModifier;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (dino.isDinoSitting() || dino.getTarget() != null || dino.getHunger() >= 85) {
                return false;
            }
            if (scanCooldown > 0) {
                scanCooldown--;
                return false;
            }
            scanCooldown = 50;
            this.troughPos = findNearestStockedTrough();
            return this.troughPos != null;
        }

        @Override
        public boolean canContinueToUse() {
            if (dino.isDinoSitting() || dino.getTarget() != null || dino.getHunger() >= 95 || troughPos == null) {
                return false;
            }
            var be = dino.level().getBlockEntity(troughPos);
            boolean stocked = (be instanceof FeedingTroughBlockEntity trough && trough.hasFoodFor(dino.species().diet()))
                    || (be instanceof com.prehistorica.museum.UnderwaterFeederBlockEntity uf && uf.hasFoodFor(dino.species().diet()));
            if (!stocked) {
                return false;
            }
            double distSq = dino.distanceToSqr(troughPos.getX() + 0.5, troughPos.getY() + 0.5, troughPos.getZ() + 0.5);
            if (distSq <= 9.0 && be instanceof com.prehistorica.museum.UnderwaterFeederBlockEntity uf) {
                uf.tryFeed(dino);
                return false;
            }
            return distSq > 9.0 && !dino.getNavigation().isDone();
        }

        @Override
        public void start() {
            if (troughPos != null) {
                dino.getNavigation().moveTo(troughPos.getX() + 0.5, troughPos.getY() + 0.5, troughPos.getZ() + 0.5, speedModifier);
            }
        }

        @Nullable
        private BlockPos findNearestStockedTrough() {
            BlockPos origin = dino.blockPosition();
            BlockPos nearest = null;
            double bestDistSq = Double.MAX_VALUE;
            int radius = 12;
            boolean aquaticLike = dino.species().locomotion().isAquaticLike();
            for (BlockPos check : BlockPos.betweenClosed(origin.offset(-radius, -3, -radius), origin.offset(radius, 3, radius))) {
                var be = dino.level().getBlockEntity(check);
                boolean match = (!aquaticLike && be instanceof FeedingTroughBlockEntity trough && trough.hasFoodFor(dino.species().diet()))
                        || (aquaticLike && be instanceof com.prehistorica.museum.UnderwaterFeederBlockEntity uf && uf.hasFoodFor(dino.species().diet()))
                        || (dino.species().locomotion() == Locomotion.SEMI_AQUATIC && be instanceof FeedingTroughBlockEntity t2 && t2.hasFoodFor(dino.species().diet()));
                if (match) {
                    double d2 = check.distSqr(origin);
                    if (d2 < bestDistSq) {
                        bestDistSq = d2;
                        nearest = check.immutable();
                    }
                }
            }
            return nearest;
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

    // --- Herbivore Natural Foraging Goal (Berry Bushes, Mature Crops w/ Auto-Replant, Grass/Ferns & Grazing!) ---

    private static final class DinoHerbivoreForageGoal extends Goal {
        private final DinoEntity dino;
        private final double speedModifier;
        @Nullable
        private BlockPos foragePos;
        private int scanCooldown;
        private int moveTicks;

        DinoHerbivoreForageGoal(DinoEntity dino, double speedModifier) {
            this.dino = dino;
            this.speedModifier = speedModifier;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (dino.isDinoSitting() || dino.isDinoSleeping() || dino.getTarget() != null || dino.getHunger() >= 82) {
                return false;
            }
            if (scanCooldown > 0) {
                scanCooldown--;
                return false;
            }
            scanCooldown = 45 + dino.getRandom().nextInt(35);
            this.foragePos = findBestForageBlock();
            return this.foragePos != null;
        }

        @Override
        public boolean canContinueToUse() {
            if (foragePos == null || dino.isDinoSitting() || dino.isDinoSleeping() || dino.getTarget() != null || dino.getHunger() >= 95) {
                return false;
            }
            if (moveTicks > 160) {
                return false;
            }
            return scoreForageBlock(foragePos, dino.level().getBlockState(foragePos)) > 0;
        }

        @Override
        public void start() {
            moveTicks = 0;
            if (foragePos != null) {
                dino.getNavigation().moveTo(foragePos.getX() + 0.5, foragePos.getY(), foragePos.getZ() + 0.5, speedModifier);
            }
        }

        @Override
        public void stop() {
            foragePos = null;
            dino.getNavigation().stop();
        }

        @Override
        public void tick() {
            if (foragePos == null) {
                return;
            }
            moveTicks++;
            double tx = foragePos.getX() + 0.5;
            double ty = foragePos.getY() + 0.35;
            double tz = foragePos.getZ() + 0.5;
            dino.getLookControl().setLookAt(tx, ty, tz, 15.0f, dino.getMaxHeadXRot());

            double reach = Math.max(2.4, dino.getBbWidth() * 0.85 + 1.4);
            if (dino.distanceToSqr(tx, ty, tz) <= reach * reach) {
                eatBlock(foragePos);
                foragePos = null;
                dino.getNavigation().stop();
            } else if (moveTicks % 20 == 0) {
                dino.getNavigation().moveTo(tx, foragePos.getY(), tz, speedModifier);
            }
        }

        private void eatBlock(BlockPos pos) {
            Level level = dino.level();
            BlockState state = level.getBlockState(pos);
            Block block = state.getBlock();
            boolean ate = false;

            if (block instanceof SweetBerryBushBlock && state.getValue(SweetBerryBushBlock.AGE) >= 2) {
                // Harvest berries cleanly while keeping the bush alive to regrow!
                level.setBlock(pos, state.setValue(SweetBerryBushBlock.AGE, 1), 3);
                dino.restoreHunger(18);
                dino.heal(2.0f);
                dino.playSound(SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, 1.0f, 1.0f);
                dino.playSound(SoundEvents.GENERIC_EAT.value(), 0.9f, 1.0f);
                ate = true;
            } else if (block instanceof CropBlock crop && crop.isMaxAge(state)) {
                // Harvest mature crop AND auto-replant at age 0!
                level.setBlock(pos, crop.getStateForAge(0), 3);
                dino.restoreHunger(22);
                dino.heal(2.0f);
                dino.playSound(SoundEvents.CROP_BREAK.value(), 0.9f, 1.0f);
                dino.playSound(SoundEvents.GENERIC_EAT.value(), 0.9f, 1.0f);
                ate = true;
            } else if (block == Blocks.SHORT_GRASS || block == Blocks.TALL_GRASS
                    || block == Blocks.FERN || block == Blocks.LARGE_FERN) {
                // Graze vanilla wild grass & ferns (never destroys revived Prehistoric Flora!)
                level.destroyBlock(pos, false);
                dino.restoreHunger(12);
                dino.heal(1.0f);
                dino.playSound(SoundEvents.CROP_BREAK.value(), 0.8f, 1.0f);
                dino.playSound(SoundEvents.GENERIC_EAT.value(), 0.9f, 1.0f);
                ate = true;
            } else if (block == Blocks.GRASS_BLOCK && level.isEmptyBlock(pos.above())) {
                // Direct sheep-style turf grazing fallback when no tall grass/berries/crops are nearby
                level.setBlock(pos, Blocks.DIRT.defaultBlockState(), 3);
                dino.restoreHunger(10);
                dino.heal(1.0f);
                dino.playSound(SoundEvents.CROP_BREAK.value(), 0.8f, 0.95f);
                dino.playSound(SoundEvents.GENERIC_EAT.value(), 0.9f, 1.0f);
                ate = true;
            }

            if (ate && level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state),
                        pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                        10, 0.25, 0.2, 0.25, 0.05);
                serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                        dino.getX(), dino.getY() + dino.getBbHeight() * 0.65, dino.getZ(),
                        3, 0.3, 0.2, 0.3, 0.02);
            }
        }

        @Nullable
        private BlockPos findBestForageBlock() {
            BlockPos origin = dino.blockPosition();
            Level level = dino.level();
            BlockPos bestPos = null;
            double bestScore = 0.0;
            int radius = 10;

            for (BlockPos check : BlockPos.betweenClosed(origin.offset(-radius, -2, -radius), origin.offset(radius, 2, radius))) {
                BlockState st = level.getBlockState(check);
                int basePriority = scoreForageBlock(check, st);
                if (basePriority <= 0) {
                    continue;
                }
                double distSq = check.distSqr(origin);
                double score = basePriority * 100.0 - distSq;
                if (score > bestScore) {
                    bestScore = score;
                    bestPos = check.immutable();
                }
            }
            return bestPos;
        }

        private int scoreForageBlock(BlockPos pos, BlockState state) {
            Block block = state.getBlock();
            if (block instanceof SweetBerryBushBlock && state.getValue(SweetBerryBushBlock.AGE) >= 2) {
                return 4; // Favorite: ripe berry bushes
            }
            if (block instanceof CropBlock crop && crop.isMaxAge(state)) {
                return 4; // Favorite: mature crops (auto-replanted!)
            }
            if (block == Blocks.SHORT_GRASS || block == Blocks.TALL_GRASS
                    || block == Blocks.FERN || block == Blocks.LARGE_FERN) {
                return 2; // Wild grass & ferns
            }
            if (block == Blocks.GRASS_BLOCK && dino.getHunger() < 65 && dino.level().isEmptyBlock(pos.above())) {
                return 1; // Turf grazing fallback when hungrier
            }
            return 0;
        }
    }

    /**
     * Smart Dino Fence-Avoiding AI:
     * Actively scans nearby Electric Fence wire spans via FenceWireRegistry and steers
     * dinosaurs safely back inside their enclosure before/after brushing against live wires.
     */
    private static final class DinoAvoidElectricFenceGoal extends Goal {
        private final DinoEntity dino;
        private final double speedModifier;
        private int scanCooldown = 0;
        private double fleeX = 0.0;
        private double fleeZ = 0.0;

        DinoAvoidElectricFenceGoal(DinoEntity dino, double speedModifier) {
            this.dino = dino;
            this.speedModifier = speedModifier;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!dino.isAlive() || dino.isDinoSleeping() || dino.isDinoSitting() || dino.isSedated()) {
                return false;
            }
            if (!(dino.level() instanceof ServerLevel serverLevel)) {
                return false;
            }
            if (dino.fenceRepelTicks > 0) {
                fleeX = dino.getX() + dino.fenceRepelX * 5.0;
                fleeZ = dino.getZ() + dino.fenceRepelZ * 5.0;
                return true;
            }
            if (scanCooldown > 0) {
                scanCooldown--;
                return false;
            }
            scanCooldown = 8;

            java.util.List<FenceWireRegistry.WireSegment> segments = FenceWireRegistry.getNearbySegments(
                    serverLevel, dino.getBoundingBox().inflate(3.5, 2.0, 3.5));
            if (segments.isEmpty()) {
                return false;
            }

            double maxAvoidDist = dino.getBbWidth() * 0.5 + 2.2;
            FenceWireRegistry.SegmentHit nearestHit = null;
            double bestDist = Double.MAX_VALUE;
            double dinoMinY = dino.getY();
            double dinoMaxY = dinoMinY + dino.getBbHeight() + 0.5;

            for (FenceWireRegistry.WireSegment seg : segments) {
                if (seg.maxWireY() < dinoMinY - 0.5 || seg.minWireY() > dinoMaxY + 0.5) {
                    continue;
                }
                double threshold = seg.powered() ? maxAvoidDist : (dino.getBbWidth() * 0.5 + 0.9);
                FenceWireRegistry.SegmentHit hit = FenceWireRegistry.closestPointXZ(
                        dino.getX(), dino.getZ(), dino.xo, dino.zo, seg);
                if (hit.distXZ() < threshold && hit.distXZ() < bestDist) {
                    bestDist = hit.distXZ();
                    nearestHit = hit;
                }
            }

            if (nearestHit == null) {
                return false;
            }
            fleeX = dino.getX() + nearestHit.normalX() * 4.5;
            fleeZ = dino.getZ() + nearestHit.normalZ() * 4.5;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            if (!dino.isAlive() || dino.isDinoSleeping() || dino.isDinoSitting() || dino.isSedated()) {
                return false;
            }
            if (dino.fenceRepelTicks > 20) {
                return true;
            }
            return !dino.getNavigation().isDone();
        }

        @Override
        public void start() {
            moveAway();
        }

        @Override
        public void tick() {
            if (dino.fenceRepelTicks > 0 && dino.tickCount % 6 == 0) {
                fleeX = dino.getX() + dino.fenceRepelX * 5.0;
                fleeZ = dino.getZ() + dino.fenceRepelZ * 5.0;
                moveAway();
            }
        }

        private void moveAway() {
            double speed = dino.fenceRepelTicks > 0 ? speedModifier * 1.25 : speedModifier;
            if (dino.species().locomotion() == Locomotion.FLYING && dino.isNoGravity()) {
                double dx = fleeX - dino.getX();
                double dz = fleeZ - dino.getZ();
                double len = Math.max(0.1, Math.hypot(dx, dz));
                dino.getMoveControl().setWantedPosition(
                        dino.getX() + (dx / len) * 5.0,
                        dino.getY() + 1.0,
                        dino.getZ() + (dz / len) * 5.0,
                        speed);
            } else {
                dino.getNavigation().moveTo(fleeX, dino.getY(), fleeZ, speed);
            }
        }
    }
}
